package com.app.carabineros.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Endpoint de SALUD: responde rápido para saber si la API está encendida.
 * Lo usa UptimeRobot el día de la defensa para que Render no "duerma" la API.
 * No consulta la base de datos a propósito: así no mantiene despierta a Neon sin necesidad.
 *
 * GET /api/salud -> {"estado":"ok","servicio":"api-carabineros","hora":1764489600000}
 */
@RestController
@RequestMapping("/api/salud")
class SaludController {

    @GetMapping
    fun salud(): Map<String, Any> = mapOf(
        "estado" to "ok",
        "servicio" to "api-carabineros",
        "hora" to System.currentTimeMillis()
    )
}
