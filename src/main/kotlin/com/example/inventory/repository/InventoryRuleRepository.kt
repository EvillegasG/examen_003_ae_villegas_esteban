package com.example.inventory.repository

import com.example.inventory.model.InventoryRule
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InventoryRuleRepository : JpaRepository<InventoryRule, Long> {
    // Método de búsqueda requerido
    fun findByIsActiveTrue(): List<InventoryRule>
}