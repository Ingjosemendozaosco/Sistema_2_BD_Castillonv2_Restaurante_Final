package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

/**
 * Busca el usuario por su campo LOGEO y usa USUARIO.CLAVE para validar.
 * - Si la clave empieza con {bcrypt} o {noop} -> el DelegatingPasswordEncoder la detecta automaticamente.
 * - Si NO tiene prefijo (datos seed antiguos como usuario01/clave01) -> la envuelve con {noop}.
 * - El rol se forma como ROLE_ + nombre del TIPO_ACCESO (ej. ROLE_Administrador).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;

	public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Usuario usuario = usuarioRepository.findByLogeo(username)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

		// Verificar que el usuario este activo
		if ("0".equals(usuario.getEstado())) {
			throw new UsernameNotFoundException("Usuario desactivado: " + username);
		}

		// Adaptar la clave para el DelegatingPasswordEncoder
		String encodedPassword = usuario.getClave();
		if (encodedPassword != null && !encodedPassword.startsWith("{")) {
			// Clave sin prefijo (datos seed) -> envolver con {noop}
			DelegatingPasswordEncoder delegating = (DelegatingPasswordEncoder)
					PasswordEncoderFactories.createDelegatingPasswordEncoder();
			encodedPassword = "{noop}" + encodedPassword;
		}

		// Roles basados en el tipo de acceso
		List<SimpleGrantedAuthority> authorities = new ArrayList<>();
		authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

		if (usuario.getTipoAcceso() != null && usuario.getTipoAcceso().getNomtipoAcceso() != null) {
			String nomTipo = usuario.getTipoAcceso().getNomtipoAcceso();
			// El Administrador se mapea a ROLE_ADMIN para que coincida con hasRole("ADMIN")
			if ("Administrador".equalsIgnoreCase(nomTipo)) {
				authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
			} else {
				String rolNombre = nomTipo.replace(" ", "_").toUpperCase();
				authorities.add(new SimpleGrantedAuthority("ROLE_" + rolNombre));
			}
		}

		return new User(usuario.getLogeo(), encodedPassword, authorities);
	}
}
