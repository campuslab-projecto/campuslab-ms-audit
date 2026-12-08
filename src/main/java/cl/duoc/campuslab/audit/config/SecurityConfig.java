
package cl.duoc.campuslab.audit.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;

// ==========================================
// CONFIGURACION DE SEGURIDAD CAMPUSLAB
// ==========================================

@Configuration
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                // ==========================================
                // 1. DESACTIVAR CSRF PARA API REST
                // ==========================================

                .csrf(AbstractHttpConfigurer::disable)

                // ==========================================
                // 2. API SIN SESIONES DE SERVIDOR
                // ==========================================

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // ==========================================
                // 3. PROTEGER ENDPOINTS AUDITORIA
                // ==========================================

                .authorizeHttpRequests(auth -> auth

                        // GET /api/audit
                        // GET /api/audit/bookings/{id}
                        // GET /api/audit/stream

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/audit",
                                "/api/audit/**"
                        )
                        .hasAuthority("SCOPE_access_as_user")

                        // Bloquear rutas no autorizadas.
                        .anyRequest().denyAll()
                )

                // ==========================================
                // 4. VALIDAR JWT MICROSOFT ENTRA ID
                // ==========================================

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(Customizer.withDefaults())
                );

        return http.build();
    }
}
