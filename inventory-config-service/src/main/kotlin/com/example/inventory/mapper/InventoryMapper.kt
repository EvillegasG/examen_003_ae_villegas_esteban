package com.example.inventory.mapper

import com.example.inventory.dto.InventoryRuleRequest
import com.example.inventory.dto.InventoryRuleResponse
import com.example.inventory.model.InventoryRule
import java.time.format.DateTimeFormatter

fun InventoryRule.toResponse(): InventoryRuleResponse {
    return InventoryRuleResponse(
        id = this.id ?: 0,
        name = this.name,
        description = this.description,
        isActive = this.isActive,
        updatedBy = this.updatedBy,
        updatedAt = this.updatedAt.format(DateTimeFormatter.ISO_DATE_TIME)
    )
}

fun InventoryRuleRequest.toEntity(userId: String): InventoryRule {
    return InventoryRule(
        name = this.name,
        description = this.description,
        isActive = this.isActive ?: true,
        updatedBy = userId
    )
}