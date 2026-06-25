package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Persona;
import com.example.demo.repository.PersonaRepository;

@Service
public class PersonaService {

	private final PersonaRepository personaRepository;

	public PersonaService(PersonaRepository personaRepository) {
		this.personaRepository = personaRepository;
	}

	public List<Persona> listarActivos() {
		return personaRepository.findAll().stream()
				.filter(p -> !"0".equals(p.getEstado()))
				.toList();
	}

	public List<Persona> listarTodos() {
		return personaRepository.findAll();
	}

	public Persona buscarPorId(Integer id) {
		return personaRepository.findById(id).orElse(null);
	}

	@Transactional
	public Persona guardar(Persona persona) {
		if (persona.getEstado() == null) {
			persona.setEstado("1");
		}
		persona.setFeccre(LocalDateTime.now());
		return personaRepository.save(persona);
	}

	@Transactional
	public Persona actualizar(Persona persona) {
		persona.setFecmod(LocalDateTime.now());
		return personaRepository.save(persona);
	}

	/** Eliminacion logica: cambia ESTADO a '0' para no romper FK existentes. */
	@Transactional
	public void eliminarLogico(Integer id) {
		Persona persona = personaRepository.findById(id).orElse(null);
		if (persona != null) {
			persona.setEstado("0");
			persona.setFecmod(LocalDateTime.now());
			personaRepository.save(persona);
		}
	}
}
