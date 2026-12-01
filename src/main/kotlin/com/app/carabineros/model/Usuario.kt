package com.app.carabineros.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "usuarios")
class Usuario(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var nombreUsuario: String = "",

    @Column(nullable = false, unique = true)
    var correo: String = "",

    @Column(nullable = false)
    var contrasenaHash: String = "",

    // "Docente" o "Instructor". Es solo una etiqueta: ambos tienen los mismos permisos.
    // (Instructor = carabinero; Docente = carabinero o civil)
    @Column(nullable = false, columnDefinition = "varchar(20) default 'Docente'")
    var rol: String = "Docente",

    var fechaRegistro: Long = System.currentTimeMillis()
)