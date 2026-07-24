package com.example.demo.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Service
public class UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final ClienteService clienteService;
	private final PasswordEncoder passwordEncoder;

	public UsuarioService(UsuarioRepository usuarioRepository, ClienteService clienteService, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.clienteService = clienteService;
		this.passwordEncoder = passwordEncoder;
	}

	public List<Usuario> listarTodos() {
		List<Usuario> lista = usuarioRepository.findAll();
		lista.sort(Comparator.comparing(Usuario::getIdusuario).reversed());
		return lista;
	}

	public Usuario buscarPorId(Integer id) {
		return usuarioRepository.findById(id).orElse(null);
	}

	public boolean existeLogeo(String logeo) {
		return usuarioRepository.existsByLogeoIgnoreCase(logeo);
	}

	public boolean existeLogeoExcluyendo(String logeo, Integer idExcluir) {
		return usuarioRepository.findByLogeo(logeo)
				.filter(u -> !u.getIdusuario().equals(idExcluir))
				.isPresent();
	}

	@Transactional
	public Usuario guardar(Usuario usuario) {
		// Hashear la clave si es nueva (no empieza con $2a$ o $2b$)
		if (usuario.getClave() != null && !usuario.getClave().startsWith("$2")) {
			usuario.setClave(passwordEncoder.encode(usuario.getClave()));
		}
		if (usuario.getEstado() == null) {
			usuario.setEstado("1");
		}
		if (usuario.getTokens() == null) {
			usuario.setTokens(50);
		}
		Usuario guardado = usuarioRepository.save(usuario);
		clienteService.asegurarClienteActivoPorPersona(guardado.getPersona());
		return guardado;
	}

	@Transactional
	public Usuario actualizar(Usuario usuario) {
		// Si se envio una nueva clave, hashearla
		if (usuario.getClave() != null && !usuario.getClave().isEmpty()
				&& !usuario.getClave().startsWith("$2")) {
			usuario.setClave(passwordEncoder.encode(usuario.getClave()));
		}
		Usuario guardado = usuarioRepository.save(usuario);
		clienteService.asegurarClienteActivoPorPersona(guardado.getPersona());
		return guardado;
	}

	@Transactional
	public void cambiarClave(Integer idUsuario, String nuevaClave) {
		Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);
		if (usuario != null) {
			usuario.setClave(passwordEncoder.encode(nuevaClave));
			usuarioRepository.save(usuario);
		}
	}

	@Transactional
	public void eliminarLogico(Integer id) {
		Usuario usuario = usuarioRepository.findById(id).orElse(null);
		if (usuario != null) {
			usuario.setEstado("0");
			usuarioRepository.save(usuario);
		}
	}

	@Transactional
	public void activar(Integer id) {
		Usuario usuario = usuarioRepository.findById(id).orElse(null);
		if (usuario != null) {
			usuario.setEstado("1");
			usuarioRepository.save(usuario);
		}
	}

	@Transactional
	public void recargarTokens(Integer id, int cantidad) {
		Usuario usuario = usuarioRepository.findById(id).orElse(null);
		if (usuario != null) {
			usuario.setTokens(cantidad);
			usuarioRepository.save(usuario);
		}
	}
}
