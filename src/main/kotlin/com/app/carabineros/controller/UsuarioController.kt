package com.app.carabineros.controller

import com.app.carabineros.model.Usuario
import com.app.carabineros.repository.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// Solo se aceptan estos dos roles; cualquier otro valor queda como "Docente"
fun normalizarRol(rol: String?): String =
    if (rol.equals("Instructor", ignoreCase = true)) "Instructor" else "Docente"

// Vista pública de un usuario: NO incluye la contraseña (hash)
data class UsuarioPublico(
    val id: Long,
    val nombreUsuario: String,
    val correo: String,
    val rol: String,
    val fechaRegistro: Long
)

fun Usuario.aPublico() = UsuarioPublico(id, nombreUsuario, correo, rol, fechaRegistro)

// Datos que envía la app para iniciar sesión
data class LoginRequest(
    val correo: String = "",
    val contrasenaHash: String = ""
)

@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(private val repository: UsuarioRepository) {

    // Registrar: devuelve 409 si el correo ya existe
    @PostMapping
    fun registrar(@RequestBody usuario: Usuario): ResponseEntity<Usuario> {
        val correo = usuario.correo.trim().lowercase()
        if (repository.findByCorreo(correo) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }
        usuario.id = 0
        usuario.correo = correo
        usuario.rol = normalizarRol(usuario.rol)
        val guardado = repository.save(usuario)
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado)
    }

    // Listar usuarios (docentes e instructores) sin exponer contraseñas
    @GetMapping
    fun listar(): List<UsuarioPublico> =
        repository.findAll().sortedBy { it.nombreUsuario.lowercase() }.map { it.aPublico() }

    // Iniciar sesión: devuelve 401 si el correo o la contraseña no coinciden
    @PostMapping("/login")
    fun iniciarSesion(@RequestBody datos: LoginRequest): ResponseEntity<Usuario> {
        val usuario = repository.findByCorreo(datos.correo.trim().lowercase())
        if (usuario == null || usuario.contrasenaHash != datos.contrasenaHash) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
        }
        return ResponseEntity.ok(usuario)
    }

    // Buscar por id: devuelve 404 si no existe
    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Long): ResponseEntity<Usuario> {
        val usuario = repository.findById(id).orElse(null)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(usuario)
    }

    // Editar datos: 404 si no existe, 409 si el correo ya lo usa otra cuenta.
    // Si contrasenaHash viene vacío, se mantiene la contraseña anterior.
    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @RequestBody datos: Usuario): ResponseEntity<Usuario> {
        val existente = repository.findById(id).orElse(null)
            ?: return ResponseEntity.notFound().build()

        val correo = datos.correo.trim().lowercase()
        val otro = repository.findByCorreo(correo)
        if (otro != null && otro.id != id) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }

        existente.nombreUsuario = datos.nombreUsuario.trim()
        existente.correo = correo
        if (datos.rol.isNotBlank()) {
            existente.rol = normalizarRol(datos.rol)
        }
                if (datos.contrasenaHash.isNotBlank()) {
            existente.contrasenaHash = datos.contrasenaHash
        }
        return ResponseEntity.ok(repository.save(existente))
    }
}