package com.example.inventory.service


import com.example.inventory.dto.InventoryRuleRequest
import com.example.inventory.dto.InventoryRuleResponse
import com.example.inventory.exception.AuditException
import com.example.inventory.exception.ResourceNotFoundException
import com.example.inventory.mapper.toEntity
import com.example.inventory.mapper.toResponse
import com.example.inventory.repository.InventoryRuleRepository
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class InventoryRuleService(
    private val repository: InventoryRuleRepository
) {

    // Helper para extraer userId (sub) del token
    private fun getAuthenticatedUserId(): String {
        val authentication = SecurityContextHolder.getContext().authentication
        if (authentication != null && authentication.principal is Jwt) {
            val jwt = authentication.principal as Jwt
            // Usamos el claim "sub" (Subject) estándar de OIDC/Cognito
            return jwt.claims["sub"]?.toString()
                ?: throw AuditException("El token no contiene el claim 'sub'")
        }
        throw AuditException("No se encontró contexto de seguridad válido para auditar")
    }

    fun getAllRules(): List<InventoryRuleResponse> {
        return repository.findAll().map { it.toResponse() }
    }

    fun getRuleById(id: Long): InventoryRuleResponse {
        val rule = repository.findById(id)
            .orElseThrow { ResourceNotFoundException("Regla con ID $id no encontrada") }
        return rule.toResponse()
    }

    @Transactional
    fun createRule(request: InventoryRuleRequest): InventoryRuleResponse {
        val userId = getAuthenticatedUserId() // Auditoría obligatoria
        val entity = request.toEntity(userId)
        return repository.save(entity).toResponse()
    }

    @Transactional
    fun updateRule(id: Long, request: InventoryRuleRequest): InventoryRuleResponse {
        val userId = getAuthenticatedUserId() // Auditoría obligatoria

        val rule = repository.findById(id)
            .orElseThrow { ResourceNotFoundException("Regla no encontrada") }

        // Actualizamos campos
        rule.name = request.name
        rule.description = request.description
        // Logica para isActive si viene en el request, sino mantenemos
        if (request.isActive != null) rule.isActive = request.isActive

        // Audit update
        rule.updatedBy = userId

        return repository.save(rule).toResponse()
    }

    @Transactional
    fun toggleStatus(id: Long): InventoryRuleResponse {
        val userId = getAuthenticatedUserId() // Auditoría obligatoria

        val rule = repository.findById(id)
            .orElseThrow { ResourceNotFoundException("Regla no encontrada") }

        rule.isActive = !rule.isActive
        rule.updatedBy = userId

        return repository.save(rule).toResponse()
    }
}