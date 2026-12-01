package com.app.carabineros

import com.app.carabineros.model.Calificaciones
import com.app.carabineros.model.NivelLogro
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Pruebas del cálculo de nota (escala chilena 1,0 a 7,0 con 60% de exigencia). No necesitan base de datos. */
class CalificacionesTest {

    @Test fun ceroPuntosEsUno() = assertEquals(1.0, Calificaciones.nota(0.0, 50))

    @Test fun sesentaPorCientoEsCuatro() = assertEquals(4.0, Calificaciones.nota(30.0, 50))

    @Test fun puntajeCompletoEsSiete() = assertEquals(7.0, Calificaciones.nota(50.0, 50))

    @Test fun treintaPorCientoEsDosComaCinco() = assertEquals(2.5, Calificaciones.nota(15.0, 50))

    @Test fun ochentaPorCientoEsCincoComaCinco() = assertEquals(5.5, Calificaciones.nota(40.0, 50))

    @Test fun puntajeMayorAlMaximoNoPasaDeSiete() = assertEquals(7.0, Calificaciones.nota(80.0, 50))

    @Test fun nivelDesconocidoEsNull() = assertNull(NivelLogro.desde("EXCELENTE"))

    @Test fun medianamenteLogradoValeSesentaPorCiento() =
        assertEquals(0.6, NivelLogro.MEDIANAMENTE_LOGRADO.porcentaje)
}
