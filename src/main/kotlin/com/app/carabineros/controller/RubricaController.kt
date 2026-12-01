package com.app.carabineros.controller

import com.app.carabineros.model.Criterio
import com.app.carabineros.model.Rubrica
import com.app.carabineros.repository.CriterioRepository
import com.app.carabineros.repository.EvaluacionRepository
import com.app.carabineros.repository.RubricaRepository
import com.app.carabineros.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// ---- Lo que envía la app para crear una rúbrica ----
data class CriterioRequest(
    val nombre: String = "",
    val puntajeMaximo: Int = 0
)

data class CrearRubricaRequest(
    val nombre: String = "",
    val descripcion: String = "",
    val creadorId: Long = 0,
    val criterios: List<CriterioRequest> = emptyList()
)

// ---- Lo que responde la API: la rúbrica con sus criterios ----
data class RubricaConCriterios(
    val rubrica: Rubrica,
    val criterios: List<Criterio>
)

@RestController
@RequestMapping("/api/rubricas")
class RubricaController(
    private val rubricaRepository: RubricaRepository,
    private val criterioRepository: CriterioRepository,
    private val evaluacionRepository: EvaluacionRepository,
    private val usuarioRepository: UsuarioRepository
) {

    companion object {
        const val MAX_CRITERIOS = 20
        const val MAX_PUNTAJE_CRITERIO = 100
    }

    // CREAR: todo o nada (@Transactional): si falla un criterio, no queda la rúbrica a medias.
    // 400 = datos inválidos, 404 = el usuario creador no existe.
    @PostMapping
    @Transactional
    fun crear(@RequestBody datos: CrearRubricaRequest): ResponseEntity<RubricaConCriterios> {
        val criteriosValidos = datos.criterios.isNotEmpty() &&
            datos.criterios.size <= MAX_CRITERIOS &&
            datos.criterios.all { it.nombre.isNotBlank() && it.puntajeMaximo in 1..MAX_PUNTAJE_CRITERIO }
        if (datos.nombre.isBlank() || !criteriosValidos) {
            return ResponseEntity.badRequest().build()
        }
        val creador = usuarioRepository.findById(datos.creadorId).orElse(null)
            ?: return ResponseEntity.notFound().build()

        val rubrica = rubricaRepository.save(
            Rubrica(
                nombre = datos.nombre.trim(),
                descripcion = datos.descripcion.trim(),
                creadorId = creador.id,
                creadorNombre = creador.nombreUsuario
            )
        )
        val criterios = criterioRepository.saveAll(
            datos.criterios.mapIndexed { i, c ->
                Criterio(
                    rubricaId = rubrica.id,
                    nombre = c.nombre.trim(),
                    puntajeMaximo = c.puntajeMaximo,
                    orden = i + 1
                )
            }
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(RubricaConCriterios(rubrica, criterios))
    }

    // LISTAR todas las rúbricas (compartidas), de la más nueva a la más antigua
    @GetMapping
    fun listar(): List<RubricaConCriterios> {
        val rubricas = rubricaRepository.findAllByOrderByFechaCreacionDesc()
        if (rubricas.isEmpty()) return emptyList()
        // Una sola consulta para traer los criterios de todas las rúbricas
        val criteriosPorRubrica = criterioRepository.findByRubricaIdIn(rubricas.map { it.id })
            .groupBy { it.rubricaId }
        return rubricas.map { rubrica ->
            RubricaConCriterios(rubrica, criteriosPorRubrica[rubrica.id].orEmpty().sortedBy { it.orden })
        }
    }

    // BUSCAR una rúbrica: 404 si no existe
    @GetMapping("/{id}")
    fun buscar(@PathVariable("id") id: Long): ResponseEntity<RubricaConCriterios> {
        val rubrica = rubricaRepository.findById(id).orElse(null)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(RubricaConCriterios(rubrica, criterioRepository.findByRubricaIdOrderByOrdenAsc(id)))
    }

    // ELIMINAR: 204 si se borró, 404 si no existe,
    // 409 si ya tiene evaluaciones (para no perder notas de los alumnos)
    @DeleteMapping("/{id}")
    @Transactional
    fun eliminar(@PathVariable("id") id: Long): ResponseEntity<Void> {
        if (!rubricaRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }
        if (evaluacionRepository.existsByRubricaId(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }
        criterioRepository.deleteByRubricaId(id)
        rubricaRepository.deleteById(id)
        return ResponseEntity.noContent().build()
    }
}
