package com.example.demo.controller;

import java.util.List;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.RegistroDTO;
import com.example.demo.model.Distrito;
import com.example.demo.model.TipoUsuario;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.repository.TipoUsuarioRepository;
import com.example.demo.service.PersonaService;
import com.example.demo.service.ProductoService;
import com.example.demo.service.RegistroService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@Controller
public class AuthController {

	private final RegistroService registroService;
	private final DistritoRepository distritoRepository;
	private final TipoUsuarioRepository tipoUsuarioRepository;
	private final ProductoService productoService;
	private final PersonaService personaService;

	public AuthController(RegistroService registroService,
			DistritoRepository distritoRepository,
			TipoUsuarioRepository tipoUsuarioRepository,
			ProductoService productoService,
			PersonaService personaService) {
		this.registroService = registroService;
		this.distritoRepository = distritoRepository;
		this.tipoUsuarioRepository = tipoUsuarioRepository;
		this.productoService = productoService;
		this.personaService = personaService;
	}

	@GetMapping("/login")
	public String login(@RequestParam(value = "error", required = false) String error,
			@RequestParam(value = "logout", required = false) String logout,
			@RequestParam(value = "msg", required = false) String msg,
			Model model,
			HttpServletRequest request) {
		// Forzar creacion del token CSRF (y nueva sesion tras logout)
		// antes de que Thymeleaf intente renderizar el formulario.
		CsrfToken csrf = (CsrfToken) request.getAttribute("_csrf");
		if (csrf != null) {
			csrf.getToken();
		}

		if (msg != null) {
			model.addAttribute("msgError", msg);
		} else if (error != null) {
			model.addAttribute("msgError", "Usuario o clave incorrectos");
		}
		if (logout != null) {
			model.addAttribute("msgExito", "Sesion cerrada correctamente");
		}

		long totalPlatos = productoService.listarTodos().stream()
				.filter(p -> !"0".equals(p.getEstado())).count();
		long totalClientes = personaService.listarTodos().stream()
				.filter(p -> !"0".equals(p.getEstado())).count();
		model.addAttribute("totalPlatos", totalPlatos);
		model.addAttribute("totalClientes", totalClientes);

		return "login";
	}

	@GetMapping("/registro")
	public String mostrarRegistro(Model model, HttpServletRequest request) {
		CsrfToken csrf = (CsrfToken) request.getAttribute("_csrf");
		if (csrf != null) {
			csrf.getToken();
		}
		model.addAttribute("registroDTO", new RegistroDTO());
		cargarSelects(model);
		return "registro";
	}

	@PostMapping("/registro")
	public String procesarRegistro(@Valid RegistroDTO registroDTO,
			BindingResult result,
			Model model,
			RedirectAttributes redirect) {

		// Validar clave confirmada (campo extra que no esta en el DTO, se usa el mismo)
		if (result.hasErrors()) {
			cargarSelects(model);
			return "registro";
		}

		if (registroService.existeLogeo(registroDTO.getLogeo())) {
			model.addAttribute("msgError", "El nombre de usuario ya existe");
			cargarSelects(model);
			return "registro";
		}

		if (registroService.existeDni(registroDTO.getDni())) {
			model.addAttribute("msgError", "El DNI ya esta registrado");
			cargarSelects(model);
			return "registro";
		}

		registroService.registrar(registroDTO);
		redirect.addFlashAttribute("msgExito",
				"Registro exitoso. Ya puedes iniciar sesion con tus credenciales.");
		return "redirect:/login";
	}

	private void cargarSelects(Model model) {
		List<Distrito> distritos = distritoRepository.findAll().stream()
				.filter(d -> !"0".equals(d.getEstado()))
				.toList();
		model.addAttribute("distritos", distritos);
	}
}
