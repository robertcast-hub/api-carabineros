package com.app.carabineros.controller

import com.app.carabineros.model.Documento
import com.app.carabineros.model.DocumentoInfo
import com.app.carabineros.repository.DocumentoRepository
import com.app.carabineros.repository.UsuarioRepository
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.nio.charset.StandardCharsets

@RestController
@RequestMapping("/api/documentos")
class DocumentoController(
    private val documentoRepository: DocumentoRepository,
    private val usuarioRepository: UsuarioRepository
) {

    private val tamanoMaximo = 10L * 1024 * 1024 // 10 MB, igual que en la app

    // SUBIR: recibe el archivo completo (multipart) y lo guarda en Neon.
    // 404 = el usuario no existe, 400 = archivo vacío, de tipo no permitido o muy grande.
    @PostMapping
    fun subir(
        @RequestParam("usuarioId") usuarioId: Long,
        @RequestParam("titulo") titulo: String,
        @RequestParam("archivo") archivo: MultipartFile
    ): ResponseEntity<DocumentoInfo> {
        if (!usuarioRepository.existsById(usuarioId)) {
            return ResponseEntity.notFound().build()
        }
        if (archivo.isEmpty || archivo.size > tamanoMaximo || titulo.isBlank()) {
            return ResponseEntity.badRequest().build()
        }

        val nombre = archivo.originalFilename ?: "documento"
        val extension = nombre.substringAfterLast('.', "").lowercase()
        val (tipo, mime) = when (extension) {
            "pdf" -> "PDF" to "application/pdf"
            "doc" -> "WORD" to "application/msword"
            "docx" -> "WORD" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            else -> return ResponseEntity.badRequest().build() // solo PDF y Word
        }

        val guardado = documentoRepository.save(
            Documento(
                usuarioId = usuarioId,
                titulo = titulo.trim(),
                nombreOriginal = nombre,
                tipo = tipo,
                mimeType = mime,
                tamanoBytes = archivo.size,
                contenido = archivo.bytes
            )
        )

        val info = DocumentoInfo(
            id = guardado.id,
            usuarioId = guardado.usuarioId,
            titulo = guardado.titulo,
            nombreOriginal = guardado.nombreOriginal,
            tipo = guardado.tipo,
            mimeType = guardado.mimeType,
            tamanoBytes = guardado.tamanoBytes,
            fechaCarga = guardado.fechaCarga
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(info)
    }

    // LISTAR los documentos de un usuario (sin el archivo), del más nuevo al más antiguo
    @GetMapping("/usuario/{usuarioId}")
    fun listarPorUsuario(@PathVariable("usuarioId") usuarioId: Long): List<DocumentoInfo> =
        documentoRepository.listarPorUsuario(usuarioId)

    // DESCARGAR: devuelve el archivo completo. 404 si no existe.
    @GetMapping("/{id}/archivo")
    fun descargar(@PathVariable("id") id: Long): ResponseEntity<ByteArray> {
        val documento = documentoRepository.findById(id).orElse(null)
            ?: return ResponseEntity.notFound().build()

        val contentDisposition = ContentDisposition.inline()
            .filename(documento.nombreOriginal, StandardCharsets.UTF_8)
            .build()

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(documento.mimeType))
            .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
            .body(documento.contenido)
    }

    // ELIMINAR: 204 si se borró, 404 si no existe
    @DeleteMapping("/{id}")
    fun eliminar(@PathVariable("id") id: Long): ResponseEntity<Void> {
        if (!documentoRepository.existsById(id)) {
            return ResponseEntity.notFound().build()
        }
        documentoRepository.deleteById(id)
        return ResponseEntity.noContent().build()
    }
}