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
	public String landing() {
		return "home";
	}

	@GetMapping("/productos-publicos")
	public String productosPublicos() {
		return "productos_publicos";
	}

	@GetMapping("/historia")
	public String historia() {
		return "historia";
	}

	@GetMapping("/contacto")
	public String contacto() {
		return "contacto";
	}

	@GetMapping("/manual-usuario")
	public String manualUsuario() {
		return "manual_usuario";
	}

	private String redirigirPorRol(Authentication authentication) {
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
		if (authentication == null || !authentication.isAuthenticated()) {
			return "redirect:/";
		}
		return redirigirPorRol(authentication);
	}
}
