package com.app.carabineros.repository

import com.app.carabineros.model.Criterio
import com.app.carabineros.model.DetalleEvaluacion
import com.app.carabineros.model.Evaluacion
import com.app.carabineros.model.Rubrica
import org.springframework.data.jpa.repository.JpaRepository

interface RubricaRepository : JpaRepository<Rubrica, Long> {
    fun findAllByOrderByFechaCreacionDesc(): List<Rubrica>
}

interface CriterioRepository : JpaRepository<Criterio, Long> {
    fun findByRubricaIdOrderByOrdenAsc(rubricaId: Long): List<Criterio>
    fun findByRubricaIdIn(rubricaIds: List<Long>): List<Criterio>
    fun deleteByRubricaId(rubricaId: Long)
}

interface EvaluacionRepository : JpaRepository<Evaluacion, Long> {
    fun findByRubricaIdOrderByFechaDesc(rubricaId: Long): List<Evaluacion>
    fun findByAlumnoIdOrderByFechaDesc(alumnoId: Long): List<Evaluacion>
    fun existsByRubricaId(rubricaId: Long): Boolean
}

interface DetalleEvaluacionRepository : JpaRepository<DetalleEvaluacion, Long> {
    fun findByEvaluacionIdIn(evaluacionIds: List<Long>): List<DetalleEvaluacion>
}
