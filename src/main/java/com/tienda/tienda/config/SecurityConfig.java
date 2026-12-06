package com.tienda.tienda.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth

                // Rutas públicas
                .requestMatchers(
                    "/", "/login", "/registro",
                    "/acceso-denegado", "/css/**"
                ).permitAll()

                // API pública
                .requestMatchers("/api/**").permitAll()

                // Listados públicos
                .requestMatchers(
                    HttpMethod.GET,
                    "/products", "/categories", "/brands", "/tags"
                ).permitAll()

                // Crear y editar: GESTOR y ADMIN
                .requestMatchers(
                    "/products/nuevo", "/products/editar/**", "/products/guardar",
                    "/categories/nuevo", "/categories/editar/**", "/categories/guardar",
                    "/brands/nuevo", "/brands/editar/**", "/brands/guardar",
                    "/tags/nuevo", "/tags/editar/**", "/tags/guardar"
                ).hasAnyRole("GESTOR", "ADMIN")

                // Eliminar: solo ADMIN
                .requestMatchers(
                    "/products/eliminar/**",
                    "/categories/eliminar/**",
                    "/brands/eliminar/**",
                    "/tags/eliminar/**"
                ).hasRole("ADMIN")

                // Pedidos: solo CLIENTE
                .requestMatchers(
                    "/pedidos/nuevo",
                    "/pedidos/guardar",
                    "/pedidos/mis"
                ).hasRole("CLIENTE")

                // Listado general y cambio de estado: GESTOR y ADMIN
                .requestMatchers(HttpMethod.GET, "/pedidos")
                    .hasAnyRole("GESTOR", "ADMIN")
                .requestMatchers("/pedidos/*/estado")
                    .hasAnyRole("GESTOR", "ADMIN")

                // Cancelación y detalle: autenticados.
                // La propiedad del pedido se comprueba en OrderService.
                .requestMatchers("/pedidos/*/cancelar").authenticated()
                .requestMatchers(HttpMethod.GET, "/pedidos/*").authenticated()

                // Administración: solo ADMIN
                .requestMatchers("/admin/**").hasRole("ADMIN")

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**")
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado")
            );

        return http.build();
    }
}
