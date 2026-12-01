package com.app.carabineros.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "alumnos")
class Alumno(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var nombreCompleto: String = "",

    @Column(nullable = false, unique = true)
    var rut: String = "",

    @Column(nullable = false)
    var telefono: String = "",

    @Column(nullable = false)
    var correo: String = "",

    // Id del grupo al que pertenece (null = sin grupo)
    var grupoId: Long? = null
)