package com.example.inventory.controller


import com.example.inventory.dto.InventoryRuleRequest
import com.example.inventory.dto.InventoryRuleResponse
import com.example.inventory.service.InventoryRuleService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/rules")
class InventoryRuleController(
    private val service: InventoryRuleService
) {

    // Nivel 2: Autenticado (cualquier rol)
    @GetMapping
    fun getAll(): List<InventoryRuleResponse> {
        return service.getAllRules()
    }

    // Nivel 2: Autenticado (cualquier rol)
    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): InventoryRuleResponse {
        return service.getRuleById(id)
    }

    // Nivel 3: Solo ADMIN (validado en SecurityConfig)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: InventoryRuleRequest): InventoryRuleResponse {
        return service.createRule(request)
    }

    // Nivel 3: Solo ADMIN
    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: InventoryRuleRequest): InventoryRuleResponse {
        return service.updateRule(id, request)
    }

    // Nivel 3: Solo ADMIN
    @PatchMapping("/{id}/toggle")
    fun toggleStatus(@PathVariable id: Long): InventoryRuleResponse {
        return service.toggleStatus(id)
    }
}