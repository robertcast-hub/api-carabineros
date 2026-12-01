package com.app.carabineros.model

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Niveles de logro de un criterio y el porcentaje del puntaje que otorga cada uno.
 * Ej.: criterio de 10 pts evaluado "Medianamente logrado" -> 10 * 0.6 = 6 pts.
 */
enum class NivelLogro(val etiqueta: String, val porcentaje: Double) {
    LOGRADO("Logrado", 1.0),
    MEDIANAMENTE_LOGRADO("Medianamente logrado", 0.6),
    POR_LOGRAR("Por lograr", 0.3),
    NO_LOGRADO("No logrado", 0.0);

    companion object {
        /** null si el texto no corresponde a ningún nivel */
        fun desde(texto: String): NivelLogro? = entries.firstOrNull { it.name == texto }
    }
}

/** Cálculo de la nota con la escala chilena (1,0 a 7,0) */
object Calificaciones {

    const val EXIGENCIA = 0.6 // con el 60% del puntaje se obtiene un 4,0

    /**
     * - Bajo el 60%: nota = 1 + 3 * (obtenido / (60% del máximo))
     * - Desde el 60%: nota = 4 + 3 * (obtenido - 60% del máximo) / (40% del máximo)
     * El resultado se redondea a un decimal (ej. 5,46 -> 5,5).
     */
    fun nota(obtenido: Double, maximo: Int): Double {
        if (maximo <= 0) return 1.0
        val puntos = obtenido.coerceIn(0.0, maximo.toDouble())
        val corte = maximo * EXIGENCIA
        val nota = if (puntos < corte) {
            1.0 + 3.0 * (puntos / corte)
        } else {
            4.0 + 3.0 * (puntos - corte) / (maximo - corte)
        }
        return BigDecimal.valueOf(nota).setScale(1, RoundingMode.HALF_UP).toDouble()
    }
}
