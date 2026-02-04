package com.example.inventory.config


import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .authorizeHttpRequests { auth ->
                // 1) Endpoint público
                auth.requestMatchers("/public/**").permitAll()

                // 2) Endpoint solo lectura (Cualquier usuario autenticado)
                auth.requestMatchers(HttpMethod.GET, "/api/rules/**").authenticated()

                // 3) Endpoint ADMIN (Modificaciones)
                // Requiere rol ROLE_ADMIN mapeado desde el grupo de Cognito
                auth.requestMatchers("/api/rules/**").hasRole("ADMIN")

                auth.anyRequest().authenticated()
            }
            .oauth2ResourceServer { oauth2 ->
                oauth2.jwt { jwt ->
                    jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
                }
            }

        return http.build()
    }

    // Convertidor para transformar "cognito:groups" -> Roles de Spring
    @Bean
    fun jwtAuthenticationConverter(): JwtAuthenticationConverter {
        val grantedAuthoritiesConverter = JwtGrantedAuthoritiesConverter()
        // Spring busca roles en "scope" o "scp" por defecto. Lo cambiamos a nada para manual.
        grantedAuthoritiesConverter.setAuthoritiesClaimName("cognito:groups")
        // Prefijo para que Spring entienda ROLE_ADMIN
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_")

        val jwtAuthenticationConverter = JwtAuthenticationConverter()
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter)
        return jwtAuthenticationConverter
    }
}