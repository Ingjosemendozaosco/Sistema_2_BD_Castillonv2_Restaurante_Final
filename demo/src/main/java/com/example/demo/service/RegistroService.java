package com.example.demo.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.RegistroDTO;
import com.example.demo.model.Distrito;
import com.example.demo.model.Persona;
import com.example.demo.model.TipoAcceso;
import com.example.demo.model.Usuario;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.TipoAccesoRepository;
import com.example.demo.repository.UsuarioRepository;

@Service
public class RegistroService {

	private final PersonaRepository personaRepository;
	private final UsuarioRepository usuarioRepository;
	private final TipoAccesoRepository tipoAccesoRepository;
	private final DistritoRepository distritoRepository;
	private final PasswordEncoder passwordEncoder;

	public RegistroService(PersonaRepository personaRepository,
			UsuarioRepository usuarioRepository,
			TipoAccesoRepository tipoAccesoRepository,
			DistritoRepository distritoRepository,
			PasswordEncoder passwordEncoder) {
		this.personaRepository = personaRepository;
		this.usuarioRepository = usuarioRepository;
		this.tipoAccesoRepository = tipoAccesoRepository;
		this.distritoRepository = distritoRepository;
		this.passwordEncoder = passwordEncoder;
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
		persona.setGenero(dto.getGenero());
		persona.setDireccion(dto.getDireccion());
		persona.setCelular(dto.getCelular());
		persona.setCorreo(dto.getCorreo());
		persona.setEstCivil(dto.getEstCivil());
		persona.setUsucre(dto.getLogeo());
		persona.setPccre("PC_REG");
		persona.setFeccre(LocalDateTime.now());
		persona.setEstado("1");

		if (dto.getIddistrito() != null) {
			Distrito distrito = distritoRepository.findById(dto.getIddistrito()).orElse(null);
			persona.setDistrito(distrito);
		}

		persona = personaRepository.save(persona);

		// 2) Usuario con clave hasheada directamente en USUARIO.CLAVE
		Usuario usuario = new Usuario();
		usuario.setIdempleado(null); // registro publico sin empleado
		usuario.setLogeo(dto.getLogeo());
		usuario.setClave(passwordEncoder.encode(dto.getClave()));
		usuario.setUsucre(dto.getLogeo());
		usuario.setPccre("PC_REG");
		usuario.setFeccre(LocalDateTime.now());
		usuario.setEstado("1");
		usuario.setTokens(50); // tokens iniciales
		usuario.setUltimaRecargaTokens(LocalDateTime.now());

		if (dto.getIdtipoAcceso() != null) {
			TipoAcceso tipoAcceso = tipoAccesoRepository.findById(dto.getIdtipoAcceso()).orElse(null);
			usuario.setTipoAcceso(tipoAcceso);
		} else {
			// Si no especifica tipo, asignar "Usuario" por defecto (id 6)
			TipoAcceso usuarioAcceso = tipoAccesoRepository.findById(6).orElse(null);
			usuario.setTipoAcceso(usuarioAcceso);
		}

		usuarioRepository.save(usuario);
	}

	/** Verifica si el nombre de usuario ya existe. */
	public boolean existeLogeo(String logeo) {
		return usuarioRepository.existsByLogeo(logeo);
	}

	/** Verifica si el DNI ya esta registrado. */
	public boolean existeDni(String dni) {
		return personaRepository.existsByDni(dni);
	}
}
