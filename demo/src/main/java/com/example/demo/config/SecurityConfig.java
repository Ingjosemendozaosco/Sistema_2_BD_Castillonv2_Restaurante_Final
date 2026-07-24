package com.example.demo.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, UsuarioRepository usuarioRepository) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/productos-publicos", "/historia", "/contacto", "/manual-usuario",
						"/login", "/registro", "/css/**", "/js/**", "/img/**",
						"/webjars/**", "/favicon.ico", "/api/**").permitAll()
				.requestMatchers("/admin/**", "/personas/**", "/productos/**").hasRole("ADMIN")
				.requestMatchers("/buscador/**", "/home").authenticated()
				.anyRequest().authenticated()
			)
			.formLogin(form -> form
				.loginPage("/login")
				.successHandler(redirigirPorRol(usuarioRepository))
				.failureHandler(authenticationFailureHandler())
				.permitAll()
			)
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout=true")
				.permitAll()
			)
			.csrf(csrf -> csrf
				.ignoringRequestMatchers("/api/**")
			);

		return http.build();
	}

	private AuthenticationSuccessHandler redirigirPorRol(UsuarioRepository usuarioRepository) {
		return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
			String logeo = authentication.getName();
			Usuario usuario = usuarioRepository.findByLogeo(logeo).orElse(null);

			if (usuario == null || "0".equals(usuario.getEstado())) {
				request.getSession().invalidate();
				response.sendRedirect("/login?error=true&msg=" + java.net.URLEncoder.encode("Cuenta bloqueada", java.nio.charset.StandardCharsets.UTF_8));
				return;
			}

			boolean esAdmin = usuario.getTipoAcceso() != null
					&& "Administrador".equalsIgnoreCase(usuario.getTipoAcceso().getNomtipoAcceso());

			try {
				if (esAdmin) {
					response.sendRedirect("/admin/home");
				} else {
					response.sendRedirect("/buscador");
				}
			} catch (IOException e) {
				throw new RuntimeException("No se pudo redirigir", e);
			}
		};
	}

	@Bean
	public AuthenticationFailureHandler authenticationFailureHandler() {
		return (HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) -> {
			String error;
			if (exception instanceof DisabledException) {
				error = "Cuenta bloqueada";
			} else if (exception instanceof UsernameNotFoundException) {
				error = exception.getMessage();
			} else {
				error = "Usuario o clave incorrectos";
			}
			response.sendRedirect("/login?error=true&msg=" + java.net.URLEncoder.encode(error, java.nio.charset.StandardCharsets.UTF_8));
		};
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		DelegatingPasswordEncoder delegating = (DelegatingPasswordEncoder)
				PasswordEncoderFactories.createDelegatingPasswordEncoder();
		delegating.setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder());
		return delegating;
	}
}
