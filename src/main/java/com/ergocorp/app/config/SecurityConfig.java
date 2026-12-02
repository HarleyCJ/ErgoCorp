package com.ergocorp.app.config;

import com.ergocorp.app.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService userDetailsService,
                                                            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   DaoAuthenticationProvider authenticationProvider)
            throws Exception {
        http
                .authenticationProvider(authenticationProvider)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/error", "/favicon.ico",
                                "/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/catalogo", "/solicitar-cotizacion").permitAll()
                        .requestMatchers(HttpMethod.POST, "/solicitar-cotizacion").permitAll()
                        .requestMatchers(HttpMethod.POST, "/catalogo/guardar").hasRole("ADMIN")
                        .requestMatchers("/api/**").permitAll()
                        .requestMatchers("/admin/usuarios", "/admin/usuarios/**").hasRole("ADMIN")
                        .requestMatchers("/admin/reportes", "/admin/reportes/**").hasRole("ADMIN")
                        .requestMatchers("/clientes", "/clientes/**").hasAnyRole("VENTAS", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/cotizaciones/*/empaque").hasAnyRole("ALMACENISTA", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/cotizaciones/*/reservar").hasAnyRole("ALMACENISTA", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/cotizaciones/*/editar").hasAnyRole("VENTAS", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/cotizaciones/guardar",
                                "/cotizaciones/*/confirmar-pago").hasAnyRole("VENTAS", "ADMIN")
                        .requestMatchers("/cotizaciones", "/cotizaciones/**").hasAnyRole("VENTAS", "ALMACENISTA", "ADMIN")
                        .requestMatchers("/modulos/admin", "/modulos/admin/**").hasRole("ADMIN")
                        .requestMatchers("/modulos/ventas", "/modulos/ventas/**").hasRole("VENTAS")
                        .requestMatchers("/modulos/almacen", "/modulos/almacen/**").hasRole("ALMACENISTA")
                        .requestMatchers("/modulos/ensamble", "/modulos/ensamble/**").hasRole("ENSAMBLADOR")
                        .requestMatchers("/ensamble", "/ensamble/**").hasRole("ENSAMBLADOR")
                        .requestMatchers("/modulos/auditor", "/modulos/auditor/**").hasRole("AUDITOR")
                        .requestMatchers("/auditor", "/auditor/**").hasRole("AUDITOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
