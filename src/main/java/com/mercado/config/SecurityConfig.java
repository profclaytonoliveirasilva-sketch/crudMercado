package com.mercado.config;


import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Autowired
    private CustomLoginSuccessHandler successHandler;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http

            // CSRF (liberado para console e endpoints específicos)
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/h2-console/**",
                    "/usuarios/salvar"
                )
            )

            // Regras de autorização
            .authorizeHttpRequests(auth -> auth

                // Arquivos estáticos
                .requestMatchers(
                    "/css/**",
                    "/js/**",
                    "/img/**",
                    "/images/**",
                    "/webjars/**"
                ).permitAll()

                // Rotas públicas (LOGIN + CADASTRO)
                .requestMatchers(
                    "/",
                    "/login",
                    "/registrar",
                    "/esqueci-senha",
                    "/resetar-senha"
                ).permitAll()

                // Área do cliente
                .requestMatchers("/loja/**")
                .hasAuthority("CLIENTE")

                // Área administrativa
                .requestMatchers("/admin/**")
                .hasAuthority("ADMIN")

                // Qualquer outra rota exige login
                .anyRequest()
                .authenticated()
            )

            // Configuração do login
            .formLogin(form -> form

                .loginPage("/login")
                .loginProcessingUrl("/login")

                // IMPORTANTE: bater com o HTML
                .usernameParameter("email")
                .passwordParameter("senha")

                .successHandler(successHandler)
                .failureUrl("/login?error=true")
                .permitAll()
            )

            // Logout
            .logout(logout -> logout

                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .deleteCookies("JSESSIONID")
                .invalidateHttpSession(true)
                .permitAll()
            )

            // Permite H2 console (se estiver usando)
            .headers(headers ->
                headers.frameOptions(frame ->
                    frame.sameOrigin()
                )
            );

        return http.build();
    }
}