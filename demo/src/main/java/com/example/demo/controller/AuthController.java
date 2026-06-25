package com.example.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.RegistroDTO;
import com.example.demo.model.Distrito;
import com.example.demo.model.TipoAcceso;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.repository.TipoAccesoRepository;
import com.example.demo.service.RegistroService;

import jakarta.validation.Valid;

@Controller
public class AuthController {

	private final RegistroService registroService;
	private final TipoAccesoRepository tipoAccesoRepository;
	private final DistritoRepository distritoRepository;

	public AuthController(RegistroService registroService,
			TipoAccesoRepository tipoAccesoRepository,
			DistritoRepository distritoRepository) {
		this.registroService = registroService;
		this.tipoAccesoRepository = tipoAccesoRepository;
		this.distritoRepository = distritoRepository;
	}

	@GetMapping("/login")
	public String login(@RequestParam(value = "error", required = false) String error,
			@RequestParam(value = "logout", required = false) String logout,
			Model model) {
		if (error != null) {
			model.addAttribute("msgError", "Usuario o clave incorrectos");
		}
		if (logout != null) {
			model.addAttribute("msgExito", "Sesion cerrada correctamente");
		}
		return "login";
	}

	@GetMapping("/registro")
	public String mostrarRegistro(Model model) {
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
		List<TipoAcceso> tiposAcceso = tipoAccesoRepository.findAll().stream()
				.filter(ta -> !"0".equals(ta.getEstado()))
				.toList();
		List<Distrito> distritos = distritoRepository.findAll().stream()
				.filter(d -> !"0".equals(d.getEstado()))
				.toList();
		model.addAttribute("tiposAcceso", tiposAcceso);
		model.addAttribute("distritos", distritos);
	}
}
