package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Cliente;
import com.example.demo.model.Persona;
import com.example.demo.repository.ClienteRepository;

@Service
public class ClienteService {

	private final ClienteRepository clienteRepository;

	public ClienteService(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	@Transactional
	public void asegurarClienteActivoPorPersona(Persona persona) {
		if (persona == null || persona.getIdpersona() == null) {
			return;
		}
		if (clienteRepository.existsByPersona_Idpersona(persona.getIdpersona())) {
			return;
		}

		Cliente cliente = new Cliente();
		cliente.setPersona(persona);
		cliente.setIdempresa(null);
		cliente.setEstado("1");
		clienteRepository.save(cliente);
	}

	@Transactional
	public void actualizarEstadoPorPersona(Persona persona, String estado) {
		if (persona == null || persona.getIdpersona() == null) {
			return;
		}
		clienteRepository.findByPersona_Idpersona(persona.getIdpersona()).ifPresent(cliente -> {
			cliente.setEstado(estado);
			clienteRepository.save(cliente);
		});
	}
}
