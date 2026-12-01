package com.app.carabineros.controller

import com.app.carabineros.model.Calificaciones
import com.app.carabineros.model.DetalleEvaluacion
import com.app.carabineros.model.Evaluacion
import com.app.carabineros.model.NivelLogro
import com.app.carabineros.repository.AlumnoRepository
import com.app.carabineros.repository.CriterioRepository
import com.app.carabineros.repository.DetalleEvaluacionRepository
import com.app.carabineros.repository.EvaluacionRepository
import com.app.carabineros.repository.GrupoRepository
import com.app.carabineros.repository.RubricaRepository
import com.app.carabineros.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// ---- Lo que envía la app para evaluar ----
// nivel: LOGRADO, MEDIANAMENTE_LOGRADO, POR_LOGRAR o NO_LOGRADO
data class RespuestaCriterio(
    val criterioId: Long = 0,
    val nivel: String = ""
)

// Se envía alumnoId (evaluación individual) O grupoId (evaluación grupal), no ambos
data class CrearEvaluacionRequest(
    val rubricaId: Long = 0,
    val alumnoId: Long? = null,
    val grupoId: Long? = null,
    val evaluadorId: Long = 0,
    val comentario: String = "",
    val respuestas: List<RespuestaCriterio> = emptyList()
)

// ---- Lo que responde la API: la evaluación con el detalle por criterio ----
data class EvaluacionConDetalle(
    val evaluacion: Evaluacion,
    val detalles: List<DetalleEvaluacion>
)

@RestController
@RequestMapping("/api/evaluaciones")
class EvaluacionController(
    private val evaluacionRepository: EvaluacionRepository,
    private val detalleRepository: DetalleEvaluacionRepository,
    private val rubricaRepository: RubricaRepository,
    private val criterioRepository: CriterioRepository,
    private val alumnoRepository: AlumnoRepository,
    private val grupoRepository: GrupoRepository,
    private val usuarioRepository: UsuarioRepository
) {

    // EVALUAR: calcula puntaje y nota en el servidor y guarda todo (o nada, @Transactional).
    // Si es grupal, cada integrante recibe su propia evaluación con la misma nota.
    // 400 = datos inválidos o faltan criterios, 404 = rúbrica, evaluador, alumno o grupo no existe.
    @PostMapping
    @Transactional
    fun evaluar(@RequestBody datos: CrearEvaluacionRequest): ResponseEntity<List<EvaluacionConDetalle>> {
        // Debe venir exactamente uno: alumno o grupo
        if ((datos.alumnoId == null) == (datos.grupoId == null)) {
            return ResponseEntity.badRequest().build()
        }
        val rubrica = rubricaRepository.findById(datos.rubricaId).orElse(null)
            ?: return ResponseEntity.notFound().build()
        val evaluador = usuarioRepository.findById(datos.evaluadorId).orElse(null)
            ?: return ResponseEntity.notFound().build()

        // Cada criterio de la rúbrica debe tener un nivel válido
        val criterios = criterioRepository.findByRubricaIdOrderByOrdenAsc(rubrica.id)
        val nivelPorCriterio = datos.respuestas.associate { it.criterioId to NivelLogro.desde(it.nivel) }
        if (criterios.isEmpty() || criterios.any { nivelPorCriterio[it.id] == null }) {
            return ResponseEntity.badRequest().build()
        }

        // A quién se evalúa
        val grupoNumero: Int?
        val alumnos = if (datos.grupoId != null) {
            val grupo = grupoRepository.findById(datos.grupoId).orElse(null)
                ?: return ResponseEntity.notFound().build()
            grupoNumero = grupo.numero
            alumnoRepository.findAll().filter { it.grupoId == grupo.id }.sortedBy { it.nombreCompleto }
        } else {
            grupoNumero = null
            val alumno = alumnoRepository.findById(datos.alumnoId!!).orElse(null)
                ?: return ResponseEntity.notFound().build()
            listOf(alumno)
        }
        if (alumnos.isEmpty()) {
            return ResponseEntity.badRequest().build() // grupo sin integrantes
        }

        // Puntaje de cada criterio = puntaje máximo * porcentaje del nivel
        val puntajes = criterios.map { c -> c to c.puntajeMaximo * nivelPorCriterio.getValue(c.id)!!.porcentaje }
        val obtenido = puntajes.sumOf { it.second }
        val maximo = criterios.sumOf { it.puntajeMaximo }
        val nota = Calificaciones.nota(obtenido, maximo)

        val resultado = alumnos.map { alumno ->
            val evaluacion = evaluacionRepository.save(
                Evaluacion(
                    rubricaId = rubrica.id,
                    alumnoId = alumno.id,
                    alumnoNombre = alumno.nombreCompleto,
                    grupoNumero = grupoNumero,
                    evaluadorId = evaluador.id,
                    evaluadorNombre = evaluador.nombreUsuario,
                    evaluadorRol = evaluador.rol,
                    puntajeObtenido = obtenido,
                    puntajeMaximo = maximo,
                    nota = nota,
                    comentario = datos.comentario.trim().take(500)
                )
            )
            val detalles = detalleRepository.saveAll(
                puntajes.map { (criterio, puntaje) ->
                    DetalleEvaluacion(
                        evaluacionId = evaluacion.id,
                        criterioId = criterio.id,
                        criterioNombre = criterio.nombre,
                        nivel = nivelPorCriterio.getValue(criterio.id)!!.name,
                        puntaje = puntaje,
                        puntajeMaximo = criterio.puntajeMaximo
                    )
                }
            )
            EvaluacionConDetalle(evaluacion, detalles)
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado)
    }

    // RESULTADOS de una rúbrica (todas las notas puestas con ella)
    @GetMapping("/rubrica/{rubricaId}")
    fun listarPorRubrica(@PathVariable("rubricaId") rubricaId: Long): List<EvaluacionConDetalle> =
        conDetalles(evaluacionRepository.findByRubricaIdOrderByFechaDesc(rubricaId))

    // EVALUACIONES de un alumno (su historial de notas)
    @GetMapping("/alumno/{alumnoId}")
    fun listarPorAlumno(@PathVariable("alumnoId") alumnoId: Long): List<EvaluacionConDetalle> =
        conDetalles(evaluacionRepository.findByAlumnoIdOrderByFechaDesc(alumnoId))

    // Junta cada evaluación con sus detalles usando una sola consulta
    private fun conDetalles(evaluaciones: List<Evaluacion>): List<EvaluacionConDetalle> {
        if (evaluaciones.isEmpty()) return emptyList()
        val detallesPorEvaluacion = detalleRepository.findByEvaluacionIdIn(evaluaciones.map { it.id })
            .groupBy { it.evaluacionId }
        return evaluaciones.map { EvaluacionConDetalle(it, detallesPorEvaluacion[it.id].orEmpty()) }
    }
}
