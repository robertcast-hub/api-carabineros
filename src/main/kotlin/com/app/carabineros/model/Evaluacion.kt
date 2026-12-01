package com.app.carabineros.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

/**
 * Tabla "evaluaciones": la nota de UN alumno con UNA rúbrica.
 * Si se evalúa a un grupo, se crea una evaluación por cada integrante (con el mismo grupoId),
 * así cada alumno tiene su propia nota.
 */
@Entity
@Table(name = "evaluaciones")
class Evaluacion(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var rubricaId: Long = 0,

    @Column(nullable = false)
    var alumnoId: Long = 0,

    @Column(nullable = false)
    var alumnoNombre: String = "",

    // Número del grupo si la evaluación fue grupal (null = individual)
    var grupoNumero: Int? = null,

    // Quién evaluó y con qué rol ("Docente" o "Instructor")
    @Column(nullable = false)
    var evaluadorId: Long = 0,

    @Column(nullable = false)
    var evaluadorNombre: String = "",

    @Column(nullable = false)
    var evaluadorRol: String = "",

    var puntajeObtenido: Double = 0.0,

    var puntajeMaximo: Int = 0,

    // Nota chilena de 1,0 a 7,0 con 60% de exigencia
    var nota: Double = 1.0,

    @Column(nullable = false, length = 500)
    var comentario: String = "",

    var fecha: Long = System.currentTimeMillis()
)

/** Tabla "detalles_evaluacion": el nivel que obtuvo el alumno en cada criterio. */
@Entity
@Table(name = "detalles_evaluacion")
class DetalleEvaluacion(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var evaluacionId: Long = 0,

    @Column(nullable = false)
    var criterioId: Long = 0,

    @Column(nullable = false)
    var criterioNombre: String = "",

    // LOGRADO, MEDIANAMENTE_LOGRADO, POR_LOGRAR o NO_LOGRADO
    @Column(nullable = false)
    var nivel: String = "",

    var puntaje: Double = 0.0,

    var puntajeMaximo: Int = 0
)
