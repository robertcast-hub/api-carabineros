package com.app.carabineros.model

// Resumen de un documento: todo menos el contenido del archivo.
// Es lo que devuelven las listas y la subida.
data class DocumentoInfo(
    val id: Long,
    val usuarioId: Long,
    val titulo: String,
    val nombreOriginal: String,
    val tipo: String,
    val mimeType: String,
    val tamanoBytes: Long,
    val fechaCarga: Long
)