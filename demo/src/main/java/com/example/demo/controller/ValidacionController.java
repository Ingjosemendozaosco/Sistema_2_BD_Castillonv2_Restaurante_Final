package com.example.demo.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.UsuarioRepository;

@RestController
@RequestMapping("/api/validar")
public class ValidacionController {

	private final UsuarioRepository usuarioRepository;
	private final PersonaRepository personaRepository;

	public ValidacionController(UsuarioRepository usuarioRepository, PersonaRepository personaRepository) {
		this.usuarioRepository = usuarioRepository;
		this.personaRepository = personaRepository;
	}

	@GetMapping("/usuario")
	public Map<String, Boolean> validarUsuario(@RequestParam String logeo) {
		Map<String, Boolean> res = new HashMap<>();
		res.put("existe", usuarioRepository.existsByLogeoIgnoreCase(logeo));
		res.put("valido", logeo.matches("(?i)[a-z0-9]{4,7}"));
		return res;
	}

	@GetMapping("/dni")
	public Map<String, Boolean> validarDni(@RequestParam String dni,
			@RequestParam(required = false) Integer excluir) {
		Map<String, Boolean> res = new HashMap<>();
		if (excluir != null) {
			var opt = personaRepository.findById(excluir);
			if (opt.isPresent() && dni.equals(opt.get().getDni())) {
				res.put("existe", false);
				return res;
			}
		}
		res.put("existe", personaRepository.existsByDni(dni));
		return res;
	}

	@GetMapping("/correo")
	public Map<String, Boolean> validarCorreo(@RequestParam String correo,
			@RequestParam(required = false) Integer excluir) {
		Map<String, Boolean> res = new HashMap<>();
		if (excluir != null) {
			var opt = personaRepository.findById(excluir);
			if (opt.isPresent() && correo.equals(opt.get().getCorreo())) {
				res.put("existe", false);
				return res;
			}
		}
		res.put("existe", personaRepository.existsByCorreo(correo));
		return res;
	}
}
