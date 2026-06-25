package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Controller
public class HomeController {

	private final UsuarioRepository usuarioRepository;

	public HomeController(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@GetMapping("/")
	public String raiz(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return "redirect:/login";
		}

		Usuario usuario = usuarioRepository.findByLogeo(authentication.getName()).orElse(null);
		boolean esAdmin = usuario != null
				&& usuario.getTipoAcceso() != null
				&& "Administrador".equalsIgnoreCase(usuario.getTipoAcceso().getNomtipoAcceso());

		if (esAdmin) {
			return "redirect:/admin/home";
		}
		return "redirect:/buscador";
	}

	@GetMapping("/home")
	public String home(Authentication authentication) {
		return raiz(authentication);
	}
}
