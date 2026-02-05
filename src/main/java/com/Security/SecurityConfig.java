package com.Security;

import com.Model.User;
import com.Repository.UserRepository;
import com.Service.UserDetailService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.AbstractUserDetailsAuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.Service.UserService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AuthManagerProvider authManagerProvider;

    public SecurityConfig(AuthManagerProvider authManagerProvider) {
        this.authManagerProvider = authManagerProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/log", "/reg", "/all", "all/**").permitAll()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authManagerProvider)
                .formLogin(form -> form
                        .loginProcessingUrl("/log")
                        .successHandler((req, res, auth) -> {
                            res.getWriter().write("""
                            {
                                "status": "ok"
                            }""");
                        })
                        .failureHandler((req, res, ex) -> {
                            res.getWriter().write("""
                            {
                                "status": "BadCredentialsException"
                            }""");
                        })
                )
                .logout(logout -> logout
                        .logoutUrl("/logt")
                        .logoutSuccessHandler((req, res, auth) -> {
                            res.getWriter().write("""
                            {
                                "status": "ok"
                            }""");
                        })
                );

        return http.build();
    }
}

