package com.app.carabineros.repository

import com.app.carabineros.model.Grupo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface GrupoRepository : JpaRepository<Grupo, Long> {
    fun findAllByOrderByNumeroAsc(): List<Grupo>

    // Número más alto usado (0 si no hay grupos), igual que en tu GrupoDAO
    @Query("select coalesce(max(g.numero), 0) from Grupo g")
    fun numeroMaximo(): Int
}