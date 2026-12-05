package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AuthenticationSuccessHandler successHandler = (request, response, authentication) -> {
            boolean admin = authentication.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
            response.sendRedirect(admin ? "/admin/painel" : "/agendamento");
        };
        AuthenticationFailureHandler failureHandler = (request, response, exception) -> {
            boolean adminLogin = "admin".equals(request.getParameter("tipo"));
            response.sendRedirect(adminLogin ? "/admin/login?erro" : "/cliente/login?erro");
        };

        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/agendar", "/cadastro", "/cliente/login", "/admin/login",
                                "/servicos", "/equipe", "/trabalhe-conosco",
                                "/css/**", "/js/**", "/images/**", "/webjars/**", "/error")
                        .permitAll()
                        .requestMatchers("/empresas/**", "/vagas/**", "/pessoas/**", "/candidaturas/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/cadastro", "/candidaturas").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/barbeiros", "/api/barbeiros/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/barbeiros", "/api/barbeiros/**").hasRole("ADMIN")
                        .requestMatchers("/cliente/**", "/agendamento").hasRole("CLIENTE")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/cliente/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler(successHandler)
                        .failureHandler(failureHandler)
                        .permitAll())
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/empresas/**", "/vagas/**", "/pessoas/**", "/candidaturas/**"))
                .logout(logout -> logout
                        .logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) -> {
                            if (request.getRequestURI().startsWith("/admin/")) {
                                response.sendRedirect("/admin/login");
                            } else {
                                response.sendRedirect("/cliente/login");
                            }
                        }));
        return http.build();
    }
}
