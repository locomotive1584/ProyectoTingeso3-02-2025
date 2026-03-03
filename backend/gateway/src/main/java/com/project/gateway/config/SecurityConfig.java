package com.project.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .authorizeExchange(exchanges -> exchanges
                        // Permitir todas las peticiones OPTIONS (preflight CORS)
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // El resto de rutas requieren autenticación
                        .anyExchange().authenticated()
                )
                // Configuración del resource server JWT (sintaxis actual)
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                // Deshabilitar CSRF porque es API stateless
                .csrf(csrf -> csrf.disable())
                .build();
    }
}