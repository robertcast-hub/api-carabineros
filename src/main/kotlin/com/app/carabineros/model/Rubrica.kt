package com.app.carabineros.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

/**
 * Tabla "rubricas": el instrumento de evaluación (ej. "Formación física - Unidad 1").
 * Sus criterios están en la tabla "criterios" (cada criterio tiene rubricaId).
 * Todas las rúbricas son compartidas: cualquier docente o instructor las puede usar.
 */
@Entity
@Table(name = "rubricas")
class Rubrica(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var nombre: String = "",

    @Column(nullable = false, length = 500)
    var descripcion: String = "",

    // Usuario que la creó (y su nombre, para mostrarlo sin otra consulta)
    @Column(nullable = false)
    var creadorId: Long = 0,

    @Column(nullable = false)
    var creadorNombre: String = "",

    var fechaCreacion: Long = System.currentTimeMillis()
)

/** Tabla "criterios": cada fila de la rúbrica, con su puntaje máximo (ej. "Presentación personal", 10 pts). */
@Entity
@Table(name = "criterios")
class Criterio(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var rubricaId: Long = 0,

    @Column(nullable = false)
    var nombre: String = "",

    @Column(nullable = false)
    var puntajeMaximo: Int = 0,

    // Posición del criterio dentro de la rúbrica (1, 2, 3...)
    var orden: Int = 0
)
