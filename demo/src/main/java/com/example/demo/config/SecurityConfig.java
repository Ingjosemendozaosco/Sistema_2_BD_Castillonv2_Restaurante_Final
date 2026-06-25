package com.example.demo.config;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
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
				// Rutas publicas
				.requestMatchers("/login", "/registro", "/css/**", "/js/**", "/img/**",
						"/webjars/**", "/favicon.ico").permitAll()
				// Panel admin: solo Administrador
				.requestMatchers("/admin/**", "/personas/**", "/productos/**").hasRole("ADMIN")
				// Buscador: cualquier usuario autenticado
				.requestMatchers("/buscador/**", "/home").authenticated()
				.anyRequest().authenticated()
			)
			.formLogin(form -> form
				.loginPage("/login")
				.successHandler(redirigirPorRol(usuarioRepository))
				.failureUrl("/login?error=true")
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

	/**
	 * Redirige al usuario segun su tipo de acceso:
	 * - Administrador -> /admin/home (panel con CRUDs)
	 * - Cualquier otro -> /buscador (buscador de personas con tokens)
	 */
	private AuthenticationSuccessHandler redirigirPorRol(UsuarioRepository usuarioRepository) {
		return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
			String logeo = authentication.getName();
			Usuario usuario = usuarioRepository.findByLogeo(logeo).orElse(null);

			boolean esAdmin = usuario != null
					&& usuario.getTipoAcceso() != null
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
	public PasswordEncoder passwordEncoder() {
		DelegatingPasswordEncoder delegating = (DelegatingPasswordEncoder)
				PasswordEncoderFactories.createDelegatingPasswordEncoder();
		delegating.setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder());
		return delegating;
	}
}
