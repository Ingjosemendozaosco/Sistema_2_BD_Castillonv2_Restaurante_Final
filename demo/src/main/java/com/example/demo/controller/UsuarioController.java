package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Persona;
import com.example.demo.model.TipoUsuario;
import com.example.demo.model.Usuario;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.TipoUsuarioRepository;
import com.example.demo.service.UsuarioService;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

	private final UsuarioService usuarioService;
	private final PersonaRepository personaRepository;
	private final TipoUsuarioRepository tipoUsuarioRepository;

	public UsuarioController(UsuarioService usuarioService,
			PersonaRepository personaRepository,
			TipoUsuarioRepository tipoUsuarioRepository) {
		this.usuarioService = usuarioService;
		this.personaRepository = personaRepository;
		this.tipoUsuarioRepository = tipoUsuarioRepository;
	}

	@GetMapping
	public String listar(Model model) {
		model.addAttribute("usuarios", usuarioService.listarTodos());
		return "usuarios/lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormulario(Model model) {
		model.addAttribute("usuario", new Usuario());
		model.addAttribute("personas", personaRepository.findAll().stream()
				.filter(p -> !"0".equals(p.getEstado())).toList());
		model.addAttribute("tiposUsuario", tipoUsuarioRepository.findAll().stream()
				.filter(t -> !"0".equals(t.getEstado())).toList());
		model.addAttribute("esNuevo", true);
		return "usuarios/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Usuario usuario,
			@RequestParam String claveConfirmar,
			RedirectAttributes redirect) {
		// Validar que las claves coincidan
		if (usuario.getClave() == null || usuario.getClave().isEmpty()) {
			redirect.addFlashAttribute("msgError", "La clave es obligatoria");
			return "redirect:/usuarios/nuevo";
		}
		if (!usuario.getClave().equals(claveConfirmar)) {
			redirect.addFlashAttribute("msgError", "Las claves no coinciden");
			return "redirect:/usuarios/nuevo";
		}
		// Validar unicidad del login
		if (usuarioService.existeLogeo(usuario.getLogeo())) {
			redirect.addFlashAttribute("msgError", "El nombre de usuario ya existe");
			return "redirect:/usuarios/nuevo";
		}

		// Re-asociar persona desde BD
		if (usuario.getPersona() != null && usuario.getPersona().getIdpersona() != null) {
			usuario.setPersona(personaRepository.findById(usuario.getPersona().getIdpersona()).orElse(null));
		}
		// Re-asociar tipo de usuario desde BD
		if (usuario.getTipoAcceso() != null && usuario.getTipoAcceso().getIdtipoAcceso() != null) {
			usuario.setTipoAcceso(tipoUsuarioRepository.findById(usuario.getTipoAcceso().getIdtipoAcceso()).orElse(null));
		}

		usuarioService.guardar(usuario);
		redirect.addFlashAttribute("msgExito", "Usuario registrado correctamente");
		return "redirect:/usuarios";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		Usuario usuario = usuarioService.buscarPorId(id);
		if (usuario == null) {
			return "redirect:/usuarios";
		}
		model.addAttribute("usuario", usuario);
		model.addAttribute("personas", personaRepository.findAll().stream()
				.filter(p -> !"0".equals(p.getEstado())).toList());
		model.addAttribute("tiposUsuario", tipoUsuarioRepository.findAll().stream()
				.filter(t -> !"0".equals(t.getEstado())).toList());
		model.addAttribute("esNuevo", false);
		return "usuarios/formulario";
	}

	@PostMapping("/actualizar")
	public String actualizar(@ModelAttribute Usuario usuario,
			@RequestParam(required = false) String claveNueva,
			RedirectAttributes redirect) {
		if (usuario.getIdusuario() == null) {
			redirect.addFlashAttribute("msgError", "No se pudo actualizar: falta el identificador del usuario");
			return "redirect:/usuarios";
		}

		Usuario existente = usuarioService.buscarPorId(usuario.getIdusuario());
		if (existente == null) {
			return "redirect:/usuarios";
		}

		// Validar unicidad del login excluyendo el actual
		if (usuarioService.existeLogeoExcluyendo(usuario.getLogeo(), usuario.getIdusuario())) {
			redirect.addFlashAttribute("msgError", "El nombre de usuario ya existe");
			return "redirect:/usuarios/editar/" + usuario.getIdusuario();
		}

		existente.setLogeo(usuario.getLogeo());
		existente.setEstado(usuario.getEstado());

		// Re-asociar persona desde BD
		if (usuario.getPersona() != null && usuario.getPersona().getIdpersona() != null) {
			existente.setPersona(personaRepository.findById(usuario.getPersona().getIdpersona()).orElse(null));
		} else {
			existente.setPersona(null);
		}

		// Re-asociar tipo de usuario desde BD
		if (usuario.getTipoAcceso() != null && usuario.getTipoAcceso().getIdtipoAcceso() != null) {
			existente.setTipoAcceso(tipoUsuarioRepository.findById(usuario.getTipoAcceso().getIdtipoAcceso()).orElse(null));
		} else {
			existente.setTipoAcceso(null);
		}

		// Cambiar clave solo si se proporciono una nueva
		if (claveNueva != null && !claveNueva.isEmpty()) {
			existente.setClave(claveNueva); // Se hasheara en el service
		}

		usuarioService.actualizar(existente);
		redirect.addFlashAttribute("msgExito", "Usuario actualizado correctamente");
		return "redirect:/usuarios";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
		usuarioService.eliminarLogico(id);
		redirect.addFlashAttribute("msgExito", "Usuario desactivado correctamente");
		return "redirect:/usuarios";
	}

	@GetMapping("/activar/{id}")
	public String activar(@PathVariable Integer id, RedirectAttributes redirect) {
		usuarioService.activar(id);
		redirect.addFlashAttribute("msgExito", "Usuario activado correctamente");
		return "redirect:/usuarios";
	}

	@PostMapping("/recargar-tokens")
	public String recargarTokens(@RequestParam Integer idUsuario,
			@RequestParam Integer cantidad,
			RedirectAttributes redirect) {
		usuarioService.recargarTokens(idUsuario, cantidad);
		redirect.addFlashAttribute("msgExito", "Tokens recargados correctamente");
		return "redirect:/usuarios";
	}
}
