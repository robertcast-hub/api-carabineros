package com.app.carabineros.repository

import com.app.carabineros.model.Documento
import com.app.carabineros.model.DocumentoInfo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface DocumentoRepository : JpaRepository<Documento, Long> {

    // Trae solo los datos del documento, sin cargar el archivo pesado
    @Query(
        "select new com.app.carabineros.model.DocumentoInfo(" +
            "d.id, d.usuarioId, d.titulo, d.nombreOriginal, d.tipo, d.mimeType, d.tamanoBytes, d.fechaCarga) " +
            "from Documento d where d.usuarioId = :usuarioId order by d.fechaCarga desc"
    )
    fun listarPorUsuario(@Param("usuarioId") usuarioId: Long): List<DocumentoInfo>
}