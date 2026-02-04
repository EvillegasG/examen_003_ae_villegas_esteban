# Inventory Config Service

**Estudiante:** Esteban Villegas  
**Examen:** 003 - Arquitectura Empresarial  
**Repositorio:** examen_003_ae_villegas_esteban

Este proyecto es un microservicio REST desarrollado en **Kotlin** con **Spring Boot 3.2**. Implementa una arquitectura por capas (Controller, Service, Repository) para la gestión de reglas de inventario (`InventoryRule`), integrando seguridad con **AWS Cognito** y auditoría automática de cambios.

---

## 🚀 1. Cómo ejecutar el servicio

### Prerrequisitos
* **Java 17** (JDK) instalado.
* Conexión a internet estable (necesaria para descargar dependencias y validar tokens contra AWS).

### Pasos de ejecución
1. Abre una terminal en la carpeta raíz del proyecto.
2. Ejecuta el comando de Gradle Wrapper:

**En Windows (CMD/PowerShell):**
./gradlew bootRun


2. Configuración de Variables de Entorno
El microservicio actúa como un OAuth2 Resource Server. Para validar la firma de los JWT entrantes, es obligatorio configurar la URI del emisor (Issuer) de Cognito.

Edita el archivo: src/main/resources/application.yml

YAML
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          # IMPORTANTE: Reemplaza {REGION} y {USER_POOL_ID} con tus valores de AWS.
          # Formato esperado: [https://cognito-idp.us-east-2.amazonaws.com/us-east-2_AbCdEfG](https://cognito-idp.us-east-2.amazonaws.com/us-east-2_AbCdEfG)
          # NOTA: No incluir una barra "/" al final de la URL.
issuer-uri: https://cognito-idp.{REGION}[.amazonaws.com/](https://.amazonaws.com/){USER_POOL_ID}


3.Cómo probar cada Endpoint
Se han definido tres niveles de seguridad. Para los niveles 2 y 3, se requiere obtener un Access Token válido desde Postman usando el flujo Authorization Code.

Nivel 1: Endpoint Público
Accesible para cualquier cliente sin credenciales. Útil para verificar el estado del servicio.

Método: GET

URL: http://localhost:8080/public/health

Resultado: 200 OK con JSON { "status": "OK", ... }.

Nivel 2: Endpoint Autenticado (Cualquier Rol)
Accesible para cualquier usuario logueado en Cognito, sin importar sus permisos o grupos.

Método: GET

URL: http://localhost:8080/api/rules

Header: Authorization: Bearer <TU_TOKEN_JWT>

Resultado: 200 OK (Lista de reglas).

Error: 401 Unauthorized si el token es inválido o expiró.

Nivel 3: Endpoint Administrador (Solo Rol ADMIN)
Accesible únicamente para usuarios que pertenezcan al grupo ADMIN en AWS Cognito. Permite escritura.

Método: POST

URL: http://localhost:8080/api/rules

Header: Authorization: Bearer <TOKEN_DE_USUARIO_ADMIN>

Body:

JSON
{
    "name": "Regla de Stock Mínimo",
    "description": "Alerta cuando stock < 10",
    "isActive": true
}
Resultado: 201 Created.

Error: 403 Forbidden si el usuario tiene token válido pero no pertenece al grupo ADMIN.


4.Claims utilizados (Auditoría y Roles)
Documentación técnica sobre los claims del JWT utilizados para cumplir los requisitos de negocio.

A. Auditoría (updatedBy)
Para cumplir con la regla de "persistir quién realizó el cambio", se utiliza el claim sub.

Claim: sub (Subject).

Descripción: Es el UUID único e inmutable del usuario en AWS Cognito.

Por qué se usa: A diferencia del email o username, el sub nunca cambia, lo que garantiza la integridad histórica de la auditoría incluso si el usuario modifica sus datos personales.

B. Rol Administrador (ADMIN)
Para la autorización de endpoints protegidos (POST, PUT, PATCH):

Claim: cognito:groups.

Valor esperado: ADMIN.

Implementación en Spring Security: Se utiliza un JwtAuthenticationConverter personalizado en SecurityConfig.kt que:

Lee el array cognito:groups.

Busca el valor ADMIN.

Lo transforma en una autoridad de Spring: ROLE_ADMIN.