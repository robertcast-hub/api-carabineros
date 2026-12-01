package com.app.carabineros.repository

import com.app.carabineros.model.Alumno
import org.springframework.data.jpa.repository.JpaRepository

interface AlumnoRepository : JpaRepository<Alumno, Long> {
    fun findByRut(rut: String): Alumno?
    fun findAllByOrderByNombreCompletoAsc(): List<Alumno>
    fun findByGrupoIdIsNullOrderByNombreCompletoAsc(): List<Alumno>
}