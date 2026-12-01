package com.app.carabineros.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "documentos")
class Documento(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var usuarioId: Long = 0,

    @Column(nullable = false)
    var titulo: String = "",

    @Column(nullable = false)
    var nombreOriginal: String = "",

    // "PDF" o "WORD"
    @Column(nullable = false)
    var tipo: String = "",

    @Column(nullable = false)
    var mimeType: String = "",

    var tamanoBytes: Long = 0,

    var fechaCarga: Long = System.currentTimeMillis(),

    // El archivo completo, guardado en Neon como bytea
    @Column(nullable = false, columnDefinition = "bytea")
    var contenido: ByteArray = ByteArray(0)
)