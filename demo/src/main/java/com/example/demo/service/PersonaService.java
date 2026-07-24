package com.example.demo.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Persona;
import com.example.demo.model.Usuario;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.UsuarioRepository;

@Service
public class PersonaService {

	private final PersonaRepository personaRepository;
	private final UsuarioRepository usuarioRepository;

	public PersonaService(PersonaRepository personaRepository, UsuarioRepository usuarioRepository) {
		this.personaRepository = personaRepository;
		this.usuarioRepository = usuarioRepository;
	}

	public List<Persona> listarActivos() {
		return personaRepository.findAll().stream()
				.filter(p -> !"0".equals(p.getEstado()))
				.toList();
	}

	public List<Persona> listarTodos() {
		List<Persona> lista = personaRepository.findAll();
		lista.sort(Comparator.comparing(Persona::getIdpersona).reversed());
		return lista;
	}

	public Persona buscarPorId(Integer id) {
		return personaRepository.findById(id).orElse(null);
	}

	@Transactional
	public Persona guardar(Persona persona) {
		if (persona.getEstado() == null) {
			persona.setEstado("1");
		}
		return personaRepository.save(persona);
	}

	@Transactional
	public Persona actualizar(Persona persona) {
		return personaRepository.save(persona);
	}

	@Transactional
	public void eliminarLogico(Integer id) {
		Persona persona = personaRepository.findById(id).orElse(null);
		if (persona != null) {
			persona.setEstado("0");
			personaRepository.save(persona);
			cambiarEstadoUsuario(persona, "0");
		}
	}

	@Transactional
	public void activarLogico(Integer id) {
		Persona persona = personaRepository.findById(id).orElse(null);
		if (persona != null) {
			persona.setEstado("1");
			personaRepository.save(persona);
			cambiarEstadoUsuario(persona, "1");
		}
	}

	private void cambiarEstadoUsuario(Persona persona, String estado) {
		if (persona.getIdpersona() == null) return;
		Usuario usuario = usuarioRepository.findByPersona_Idpersona(persona.getIdpersona()).orElse(null);
		if (usuario != null) {
			usuario.setEstado(estado);
			usuarioRepository.save(usuario);
		}
	}
}
