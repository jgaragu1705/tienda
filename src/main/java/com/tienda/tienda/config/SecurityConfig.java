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
                .requestMatchers("/", "/login", "/registro", "/acceso-denegado", "/error", "/css/**").permitAll()
                .requestMatchers("/api/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/products", "/categories", "/brands", "/tags").permitAll()
                .requestMatchers(
                    "/products/nuevo", "/products/editar/**", "/products/guardar",
                    "/categories/nuevo", "/categories/editar/**", "/categories/guardar",
                    "/brands/nuevo", "/brands/editar/**", "/brands/guardar",
                    "/tags/nuevo", "/tags/editar/**", "/tags/guardar"
                ).hasAnyRole("GESTOR", "ADMIN")
                .requestMatchers(
                    "/products/eliminar/**",
                    "/categories/eliminar/**",
                    "/brands/eliminar/**",
                    "/tags/eliminar/**"
                ).hasRole("ADMIN")
                .requestMatchers("/pedidos/nuevo", "/pedidos/guardar", "/pedidos/mis").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.GET, "/pedidos").hasAnyRole("GESTOR", "ADMIN")
                .requestMatchers("/pedidos/*/estado").hasAnyRole("GESTOR", "ADMIN")
                .requestMatchers("/pedidos/*/cancelar").authenticated()
                .requestMatchers(HttpMethod.GET, "/pedidos/*").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));

        return http.build();
    }
}
