package com.app.carabineros.controller

import com.app.carabineros.model.Alumno
import com.app.carabineros.model.Grupo
import com.app.carabineros.repository.AlumnoRepository
import com.app.carabineros.repository.GrupoRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// Lo que envía la app: los ids de los alumnos que formarán el grupo
data class CrearGrupoRequest(
    val idsAlumnos: List<Long> = emptyList()
)

// Lo que responde la API: el grupo con sus integrantes (igual que en tu app con Room)
data class GrupoConIntegrantes(
    val grupo: Grupo,
    val integrantes: List<Alumno>
)

@RestController
@RequestMapping("/api/grupos")
class GrupoController(
    private val grupoRepository: GrupoRepository,
    private val alumnoRepository: AlumnoRepository
) {

    // Crear grupo: todo o nada (@Transactional). Si algo falla, no queda un grupo a medias.
    // 400 = no se envió ningún alumno, 404 = algún alumno no existe,
    // 409 = algún alumno ya pertenece a un grupo.
    @PostMapping
    @Transactional
    fun crear(@RequestBody datos: CrearGrupoRequest): ResponseEntity<GrupoConIntegrantes> {
        val ids = datos.idsAlumnos.distinct()
        if (ids.isEmpty()) {
            return ResponseEntity.badRequest().build()
        }

        val alumnos = alumnoRepository.findAllById(ids)
        if (alumnos.size != ids.size) {
            return ResponseEntity.notFound().build()
        }
        if (alumnos.any { it.grupoId != null }) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }

        // El número nunca se repite, aunque se borren grupos
        val numero = grupoRepository.numeroMaximo() + 1
        val grupo = grupoRepository.save(Grupo(numero = numero))

        alumnos.forEach { alumno -> alumno.grupoId = grupo.id }
        alumnoRepository.saveAll(alumnos)

        val respuesta = GrupoConIntegrantes(grupo, alumnos.sortedBy { alumno -> alumno.nombreCompleto })
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta)
    }

    // Lista de grupos con sus integrantes, ordenada por número
    @GetMapping
    fun listar(): List<GrupoConIntegrantes> {
        val alumnosPorGrupo = alumnoRepository.findAll()
            .filter { alumno -> alumno.grupoId != null }
            .groupBy { alumno -> alumno.grupoId }

        return grupoRepository.findAllByOrderByNumeroAsc().map { grupo ->
            val integrantes = alumnosPorGrupo[grupo.id].orEmpty()
                .sortedBy { alumno -> alumno.nombreCompleto }
            GrupoConIntegrantes(grupo, integrantes)
        }
    }
}