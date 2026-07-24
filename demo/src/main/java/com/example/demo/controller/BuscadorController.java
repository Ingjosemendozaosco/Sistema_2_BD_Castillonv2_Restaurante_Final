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
import com.example.demo.model.Producto;
import com.example.demo.model.Usuario;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.TokenService;

@Controller
@RequestMapping("/buscador")
public class BuscadorController {

	private final PersonaRepository personaRepository;
	private final ProductoRepository productoRepository;
	private final UsuarioRepository usuarioRepository;
	private final TokenService tokenService;

	public BuscadorController(PersonaRepository personaRepository,
			ProductoRepository productoRepository,
			UsuarioRepository usuarioRepository,
			TokenService tokenService) {
		this.personaRepository = personaRepository;
		this.productoRepository = productoRepository;
		this.usuarioRepository = usuarioRepository;
		this.tokenService = tokenService;
	}

	@GetMapping
	public String mostrarBuscador(Authentication authentication, Model model) {
		Usuario usuario = usuarioRepository.findByLogeo(authentication.getName()).orElse(null);
		if (usuario != null) {
			int tokens = tokenService.obtenerTokens(usuario);
			model.addAttribute("tokens", tokens);
			if (tokens == 0) {
				model.addAttribute("segundosRecarga", tokenService.segundosParaRecarga(usuario));
			} else {
				model.addAttribute("segundosRecarga", 0L);
			}
		}
		return "buscador";
	}

	/** Busqueda de personas (apartado 1). */
	@PostMapping("/personas")
	public String buscarPersonas(@RequestParam("q") String q,
			Authentication authentication,
			RedirectAttributes redirect) {

		if (q == null || q.trim().isEmpty()) {
			return "redirect:/buscador";
		}

		Usuario usuario = usuarioRepository.findByLogeo(authentication.getName()).orElse(null);

		try {
			tokenService.gastarToken(usuario);
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("msgError", e.getMessage());
			return "redirect:/buscador";
		}

		List<Persona> resultados = personaRepository.buscar(q.trim());

		redirect.addFlashAttribute("qPersonas", q);
		redirect.addFlashAttribute("resultadosPersonas", resultados);

		if (resultados.isEmpty()) {
			redirect.addFlashAttribute("msgInfo", "No se encontraron personas con: " + q);
		}

		return "redirect:/buscador";
	}

	/** Busqueda de productos (apartado 2). */
	@PostMapping("/productos")
	public String buscarProductos(@RequestParam("q") String q,
			Authentication authentication,
			RedirectAttributes redirect) {

		if (q == null || q.trim().isEmpty()) {
			return "redirect:/buscador";
		}

		Usuario usuario = usuarioRepository.findByLogeo(authentication.getName()).orElse(null);

		try {
			tokenService.gastarToken(usuario);
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("msgError", e.getMessage());
			return "redirect:/buscador";
		}

		List<Producto> resultados = productoRepository.buscar(q.trim());

		redirect.addFlashAttribute("qProductos", q);
		redirect.addFlashAttribute("resultadosProductos", resultados);

		if (resultados.isEmpty()) {
			redirect.addFlashAttribute("msgInfo", "No se encontraron productos con: " + q);
		}

		return "redirect:/buscador";
	}

}
