package com.example.BIK_PAPAS20.security;

import com.example.BIK_PAPAS20.modelo.Usuario;
import com.example.BIK_PAPAS20.repository.UsuarioRepository;
import com.example.BIK_PAPAS20.service.LogAccesoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    private final UsuarioRepository usuarioRepository;
    private final LogAccesoService logAccesoService;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(UsuarioRepository usuarioRepository,
                          LogAccesoService logAccesoService,
                          @Lazy UserDetailsService userDetailsService) {
        this.usuarioRepository = usuarioRepository;
        this.logAccesoService = logAccesoService;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/iniciarsesion", "/").permitAll()
                        .requestMatchers("/api/empleados/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/caja/validacion", "/api/caja/*/validacion").hasRole("ADMINISTRADOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/iniciarsesion")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(authenticationSuccessHandler())
                        .failureHandler(authenticationFailureHandler())
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/iniciarsesion?logout")
                        .permitAll()
                );
        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
            try {
                String username = authentication.getName();
                Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
                logAccesoService.registrarExito(username, usuario, request.getRemoteAddr());
            } catch (Exception e) {
                log.error("Error al registrar log de acceso exitoso: {}", e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/dashboard");
        };
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) -> {
            try {
                String username = request.getParameter("username");
                logAccesoService.registrarFallo(username, exception.getMessage(), request.getRemoteAddr());
            } catch (Exception e) {
                log.error("Error al registrar log de acceso fallido: {}", e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/iniciarsesion?error");
        };
    }
}