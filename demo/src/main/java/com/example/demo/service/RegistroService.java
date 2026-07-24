package com.example.demo.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.RegistroDTO;
import com.example.demo.model.Distrito;
import com.example.demo.model.Persona;
import com.example.demo.model.TipoUsuario;
import com.example.demo.model.Usuario;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.TipoUsuarioRepository;
import com.example.demo.repository.UsuarioRepository;

@Service
public class RegistroService {

	private final PersonaRepository personaRepository;
	private final UsuarioRepository usuarioRepository;
	private final TipoUsuarioRepository tipoUsuarioRepository;
	private final DistritoRepository distritoRepository;
	private final ClienteService clienteService;
	private final PasswordEncoder passwordEncoder;

	public RegistroService(PersonaRepository personaRepository,
			UsuarioRepository usuarioRepository,
			TipoUsuarioRepository tipoUsuarioRepository,
			DistritoRepository distritoRepository,
			ClienteService clienteService,
			PasswordEncoder passwordEncoder) {
		this.personaRepository = personaRepository;
		this.usuarioRepository = usuarioRepository;
		this.tipoUsuarioRepository = tipoUsuarioRepository;
		this.distritoRepository = distritoRepository;
		this.clienteService = clienteService;
		this.passwordEncoder = passwordEncoder;
	}

	private TipoUsuario obtenerTipoUsuarioPorDefecto() {
		return tipoUsuarioRepository.findFirstByNomtipoAccesoIgnoreCase("Usuario").orElse(null);
	}

	/**
	 * Registra un nuevo usuario en una sola transaccion:
	 * 1. Guarda la PERSONA
	 * 2. Crea el USUARIO con la clave hasheada en USUARIO.CLAVE
	 */
	@Transactional
	public void registrar(RegistroDTO dto) {
		// 1) Persona
		Persona persona = new Persona();
		persona.setNombre(dto.getNombre());
		persona.setApePaterno(dto.getApePaterno());
		persona.setApeMaterno(dto.getApeMaterno());
		persona.setDni(dto.getDni());
		persona.setFechnac(dto.getFechnac());
		persona.setDireccion(dto.getDireccion());
		persona.setCelular(dto.getCelular());
		persona.setCorreo(dto.getCorreo());
		persona.setEstCivil(dto.getEstCivil());
		persona.setEstado("1");

		if (dto.getIddistrito() != null) {
			Distrito distrito = distritoRepository.findById(dto.getIddistrito()).orElse(null);
			persona.setDistrito(distrito);
		}

		persona = personaRepository.save(persona);
		clienteService.asegurarClienteActivoPorPersona(persona);

		// 2) Usuario con clave hasheada directamente en USUARIO.CLAVE
		Usuario usuario = new Usuario();
		usuario.setIdempleado(null); // registro publico sin empleado
		usuario.setPersona(persona);
		usuario.setLogeo(dto.getLogeo());
		usuario.setClave(passwordEncoder.encode(dto.getClave()));
		usuario.setEstado("1");
		usuario.setTokens(50); // tokens iniciales
		usuario.setUltimaRecargaTokens(LocalDateTime.now());

		if (dto.getIdtipoAcceso() != null) {
			TipoUsuario tipoUsuario = tipoUsuarioRepository.findById(dto.getIdtipoAcceso()).orElse(null);
			usuario.setTipoAcceso(tipoUsuario);
		} else {
			// Evita depender de IDs fijos al migrar entre bases.
			TipoUsuario usuarioAcceso = obtenerTipoUsuarioPorDefecto();
			usuario.setTipoAcceso(usuarioAcceso);
		}

		usuarioRepository.save(usuario);
	}

	/** Verifica si el nombre de usuario ya existe. */
	public boolean existeLogeo(String logeo) {
		return usuarioRepository.existsByLogeoIgnoreCase(logeo);
	}

	/** Verifica si el DNI ya esta registrado. */
	public boolean existeDni(String dni) {
		return personaRepository.existsByDni(dni);
	}
}
