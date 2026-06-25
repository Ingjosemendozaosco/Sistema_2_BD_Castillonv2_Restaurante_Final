package com.example.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Distrito;
import com.example.demo.model.Persona;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.service.PersonaService;

@Controller
@RequestMapping("/personas")
public class PersonaController {

	private final PersonaService personaService;
	private final DistritoRepository distritoRepository;

	public PersonaController(PersonaService personaService, DistritoRepository distritoRepository) {
		this.personaService = personaService;
		this.distritoRepository = distritoRepository;
	}

	@GetMapping
	public String listar(Model model) {
		model.addAttribute("personas", personaService.listarActivos());
		return "personas/lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormulario(Model model) {
		model.addAttribute("persona", new Persona());
		model.addAttribute("distritos", distritoRepository.findAll().stream()
				.filter(d -> !"0".equals(d.getEstado())).toList());
		model.addAttribute("esNuevo", true);
		return "personas/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Persona persona, RedirectAttributes redirect) {
		personaService.guardar(persona);
		redirect.addFlashAttribute("msgExito", "Persona registrada correctamente");
		return "redirect:/personas";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		Persona persona = personaService.buscarPorId(id);
		if (persona == null) {
			return "redirect:/personas";
		}
		model.addAttribute("persona", persona);
		model.addAttribute("distritos", distritoRepository.findAll().stream()
				.filter(d -> !"0".equals(d.getEstado())).toList());
		model.addAttribute("esNuevo", false);
		return "personas/formulario";
	}

	@PostMapping("/actualizar")
	public String actualizar(@ModelAttribute Persona persona, RedirectAttributes redirect) {
		personaService.actualizar(persona);
		redirect.addFlashAttribute("msgExito", "Persona actualizada correctamente");
		return "redirect:/personas";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
		personaService.eliminarLogico(id);
		redirect.addFlashAttribute("msgExito", "Persona eliminada (desactivada)");
		return "redirect:/personas";
	}
}
