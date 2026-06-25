package com.example.demo.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Persona;
import com.example.demo.model.Usuario;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.TokenService;

@Controller
@RequestMapping("/buscador")
public class BuscadorController {

	private final PersonaRepository personaRepository;
	private final UsuarioRepository usuarioRepository;
	private final TokenService tokenService;

	public BuscadorController(PersonaRepository personaRepository,
			UsuarioRepository usuarioRepository,
			TokenService tokenService) {
		this.personaRepository = personaRepository;
		this.usuarioRepository = usuarioRepository;
		this.tokenService = tokenService;
	}

	@GetMapping
	public String mostrarBuscador(Authentication authentication, Model model) {
		Usuario usuario = usuarioRepository.findByLogeo(authentication.getName()).orElse(null);
		if (usuario != null) {
			int tokens = tokenService.obtenerTokens(usuario);
			model.addAttribute("tokens", tokens);
			model.addAttribute("minutosRecarga", tokenService.minutosParaRecarga(usuario));
		}
		return "buscador";
	}

	@PostMapping
	public String buscar(@RequestParam("q") String q,
			Authentication authentication,
			Model model,
			RedirectAttributes redirect) {

		Usuario usuario = usuarioRepository.findByLogeo(authentication.getName()).orElse(null);

		try {
			tokenService.gastarToken(usuario);
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("msgError", e.getMessage());
			return "redirect:/buscador";
		}

		List<Persona> resultados = personaRepository.buscar(q.trim());

		model.addAttribute("q", q);
		model.addAttribute("resultados", resultados);
		model.addAttribute("tokens", tokenService.obtenerTokens(usuario));
		model.addAttribute("minutosRecarga", tokenService.minutosParaRecarga(usuario));

		if (resultados.isEmpty()) {
			model.addAttribute("msgInfo", "No se encontraron personas con: " + q);
		}

		return "buscador";
	}
}
