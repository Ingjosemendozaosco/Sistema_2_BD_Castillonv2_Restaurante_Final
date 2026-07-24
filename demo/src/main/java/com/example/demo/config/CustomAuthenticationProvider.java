package com.example.demo.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public CustomAuthenticationProvider(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		String username = authentication.getName();
		String rawPassword = authentication.getCredentials().toString();

		Usuario usuario = usuarioRepository.findByLogeo(username)
				.orElseThrow(() -> new BadCredentialsException("Usuario o clave incorrectos"));

		if ("0".equals(usuario.getEstado())) {
			throw new DisabledException("Cuenta bloqueada");
		}

		String storedPassword = usuario.getClave();
		if (storedPassword == null) {
			throw new BadCredentialsException("Usuario o clave incorrectos");
		}

		boolean passwordMatches;
		if (storedPassword.startsWith("{") || storedPassword.startsWith("$2")) {
			passwordMatches = passwordEncoder.matches(rawPassword, storedPassword);
		} else {
			passwordMatches = passwordEncoder.matches(rawPassword, "{noop}" + storedPassword);
		}
		if (passwordMatches && !storedPassword.startsWith("$2") && !storedPassword.startsWith("{bcrypt}")) {
			usuario.setClave(passwordEncoder.encode(rawPassword));
			usuarioRepository.save(usuario);
		}

		if (!passwordMatches) {
			throw new BadCredentialsException("Usuario o clave incorrectos");
		}

		List<SimpleGrantedAuthority> authorities = new ArrayList<>();
		authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
		if (usuario.getTipoAcceso() != null && usuario.getTipoAcceso().getNomtipoAcceso() != null) {
			String nomTipo = usuario.getTipoAcceso().getNomtipoAcceso();
			if ("Administrador".equalsIgnoreCase(nomTipo)) {
				authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
			} else {
				authorities.add(new SimpleGrantedAuthority("ROLE_" + nomTipo.replace(" ", "_").toUpperCase()));
			}
		}

		return new UsernamePasswordAuthenticationToken(usuario.getLogeo(), rawPassword, authorities);
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
	}
}
