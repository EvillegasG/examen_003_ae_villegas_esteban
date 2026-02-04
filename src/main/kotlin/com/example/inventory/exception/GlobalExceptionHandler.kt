package com.example.inventory.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.time.LocalDateTime

@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(ex: ResourceNotFoundException): ResponseEntity<Map<String, Any>> {
        return buildResponse(HttpStatus.NOT_FOUND, ex.message ?: "Recurso no encontrado")
    }

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: BadRequestException): ResponseEntity<Map<String, Any>> {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.message ?: "Petición inválida")
    }

    @ExceptionHandler(AuditException::class)
    fun handleAuditError(ex: AuditException): ResponseEntity<Map<String, Any>> {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.message ?: "Error de auditoría")
    }

    private fun buildResponse(status: HttpStatus, message: String): ResponseEntity<Map<String, Any>> {
        val body = mapOf(
            "timestamp" to LocalDateTime.now(),
            "status" to status.value(),
            "error" to status.reasonPhrase,
            "message" to message
        )
        return ResponseEntity(body, status)
    }
}