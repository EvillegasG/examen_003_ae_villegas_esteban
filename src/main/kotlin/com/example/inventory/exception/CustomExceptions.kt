package com.example.inventory.exception

class ResourceNotFoundException(message: String) : RuntimeException(message)
class BadRequestException(message: String) : RuntimeException(message)
class AuditException(message: String) : RuntimeException(message) // Para fallos de userId