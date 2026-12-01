package com.app.carabineros.controller

import com.app.carabineros.model.Alumno
import com.app.carabineros.repository.AlumnoRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/alumnos")
class AlumnoController(private val repository: AlumnoRepository) {

    // Agregar: devuelve 409 si ya existe un alumno con ese RUT
    @PostMapping
    fun agregar(@RequestBody alumno: Alumno): ResponseEntity<Alumno> {
        if (repository.findByRut(alumno.rut) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }
        alumno.id = 0
        alumno.grupoId = null // un alumno nuevo siempre parte sin grupo
        alumno.nombreCompleto = alumno.nombreCompleto.trim()
        alumno.correo = alumno.correo.trim().lowercase()
        val guardado = repository.save(alumno)
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado)
    }

    // Lista de todos los alumnos, ordenados por nombre
    @GetMapping
    fun listar(): List<Alumno> = repository.findAllByOrderByNombreCompletoAsc()

    // Alumnos que todavía no están en ningún grupo
    @GetMapping("/sin-grupo")
    fun listarSinGrupo(): List<Alumno> =
        repository.findByGrupoIdIsNullOrderByNombreCompletoAsc()

    // Buscar por id: 404 si no existe
    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Long): ResponseEntity<Alumno> {
        val alumno = repository.findById(id).orElse(null)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(alumno)
    }
}