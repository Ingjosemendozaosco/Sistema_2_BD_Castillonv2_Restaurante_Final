package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Distrito;
import com.example.demo.model.Persona;
import com.example.demo.model.TipoUsuario;
import com.example.demo.model.Usuario;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.TipoUsuarioRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.ClienteService;
import com.example.demo.service.PersonaService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/personas")
public class PersonaController {

	private final PersonaService personaService;
	private final PersonaRepository personaRepository;
	private final DistritoRepository distritoRepository;
	private final UsuarioRepository usuarioRepository;
	private final TipoUsuarioRepository tipoUsuarioRepository;
	private final ClienteService clienteService;
	private final PasswordEncoder passwordEncoder;

	public PersonaController(PersonaService personaService, PersonaRepository personaRepository,
			DistritoRepository distritoRepository,
			UsuarioRepository usuarioRepository, TipoUsuarioRepository tipoUsuarioRepository,
			ClienteService clienteService,
			PasswordEncoder passwordEncoder) {
		this.personaService = personaService;
		this.personaRepository = personaRepository;
		this.distritoRepository = distritoRepository;
		this.usuarioRepository = usuarioRepository;
		this.tipoUsuarioRepository = tipoUsuarioRepository;
		this.clienteService = clienteService;
		this.passwordEncoder = passwordEncoder;
	}

	private TipoUsuario obtenerTipoUsuarioPorDefecto() {
		return tipoUsuarioRepository.findFirstByNomtipoAccesoIgnoreCase("Usuario").orElse(null);
	}

	private void cargarSelects(Model model) {
		List<Distrito> distritos = distritoRepository.findAll().stream()
				.filter(d -> !"0".equals(d.getEstado())).toList();
		List<TipoUsuario> tiposAcceso = tipoUsuarioRepository.findAll().stream()
				.filter(ta -> !"0".equals(ta.getEstado())).toList();
		model.addAttribute("distritos", distritos);
		model.addAttribute("tiposAcceso", tiposAcceso);
	}

	@GetMapping
	public String listar(Model model) {
		List<Persona> personas = personaService.listarTodos();
		model.addAttribute("personas", personas);
		cargarSelects(model);

		List<Usuario> todosUsuarios = usuarioRepository.findAll();
		Map<Integer, String> logeoPorId = new java.util.HashMap<>();
		for (Usuario u : todosUsuarios) {
			if (u.getLogeo() != null && !u.getLogeo().isBlank()
					&& u.getPersona() != null && u.getPersona().getIdpersona() != null) {
				logeoPorId.put(u.getPersona().getIdpersona(), u.getLogeo());
			}
		}
		model.addAttribute("logeoPorId", logeoPorId);
		return "personas/lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormulario(Model model) {
		model.addAttribute("persona", new Persona());
		cargarSelects(model);
		model.addAttribute("esNuevo", true);
		return "personas/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute Persona persona,
			BindingResult result,
			@RequestParam(required = false) String logeo,
			@RequestParam(required = false) String clave,
			Model model,
			RedirectAttributes redirect) {
		if (result.hasErrors()) {
			cargarSelects(model);
			model.addAttribute("esNuevo", true);
			model.addAttribute("logeo", logeo);
			return "personas/formulario";
		}
		if (persona.getDni() != null && !persona.getDni().isBlank()
				&& personaRepository.existsByDni(persona.getDni())) {
			redirect.addFlashAttribute("msgError", "El DNI '" + persona.getDni() + "' ya esta registrado.");
			return "redirect:/personas/nuevo";
		}
		if (persona.getCorreo() != null && !persona.getCorreo().isBlank()
				&& personaRepository.existsByCorreo(persona.getCorreo())) {
			redirect.addFlashAttribute("msgError", "El correo '" + persona.getCorreo() + "' ya esta registrado.");
			return "redirect:/personas/nuevo";
		}
		if (logeo != null && !logeo.isBlank()) {
			if (!logeo.matches("[a-zA-Z0-9]{4,7}")) {
				redirect.addFlashAttribute("msgError", "El usuario debe tener entre 4 y 7 caracteres (solo letras y numeros, sin espacios).");
				return "redirect:/personas/nuevo";
			}
			if (usuarioRepository.existsByLogeoIgnoreCase(logeo)) {
				redirect.addFlashAttribute("msgError", "El nombre de usuario '" + logeo + "' ya existe. Use otro.");
				return "redirect:/personas/nuevo";
			}
			if (clave == null || clave.isBlank() || clave.length() < 8) {
				redirect.addFlashAttribute("msgError", "La contraseña debe tener al menos 8 caracteres.");
				return "redirect:/personas/nuevo";
			}
		}
		if (persona.getDistrito() != null && persona.getDistrito().getIddistrito() != null) {
			persona.setDistrito(distritoRepository.findById(persona.getDistrito().getIddistrito()).orElse(null));
		} else {
			persona.setDistrito(null);
		}
		persona = personaService.guardar(persona);
		clienteService.asegurarClienteActivoPorPersona(persona);

		if (logeo != null && !logeo.isBlank()) {
			Usuario usuario = new Usuario();
			usuario.setLogeo(logeo);
			usuario.setClave(passwordEncoder.encode(clave));
			usuario.setEstado("1");
			usuario.setTokens(50);
			usuario.setUltimaRecargaTokens(LocalDateTime.now());
			usuario.setPersona(persona);
			TipoUsuario tu = obtenerTipoUsuarioPorDefecto();
			usuario.setTipoAcceso(tu);
			usuarioRepository.save(usuario);
		}

		redirect.addFlashAttribute("msgExito", "Persona registrada correctamente");
		return "redirect:/personas";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		Persona persona = personaService.buscarPorId(id);
		if (persona == null) {
			return "redirect:/personas";
		}
		String logeo = "";
		Usuario usuario = usuarioRepository.findByPersona_Idpersona(id).orElse(null);
		if (usuario != null) {
			logeo = usuario.getLogeo();
		}
		model.addAttribute("persona", persona);
		model.addAttribute("logeo", logeo);
		cargarSelects(model);
		model.addAttribute("esNuevo", false);
		return "personas/formulario";
	}

	@PostMapping("/actualizar")
	public String actualizar(@Valid @ModelAttribute Persona persona,
			BindingResult result,
			@RequestParam(required = false) String logeo,
			@RequestParam(required = false) String clave,
			Model model,
			RedirectAttributes redirect) {
		if (persona.getIdpersona() == null) {
			redirect.addFlashAttribute("msgError", "No se pudo actualizar: falta el identificador de la persona");
			return "redirect:/personas";
		}
		Persona existente = personaService.buscarPorId(persona.getIdpersona());
		if (existente == null) {
			return "redirect:/personas";
		}

		if (result.hasErrors()) {
			cargarSelects(model);
			model.addAttribute("esNuevo", false);
			model.addAttribute("logeo", logeo);
			return "personas/formulario";
		}

		if (persona.getDni() != null && !persona.getDni().isBlank()
				&& !persona.getDni().equals(existente.getDni())
				&& personaRepository.existsByDni(persona.getDni())) {
			redirect.addFlashAttribute("msgError", "El DNI '" + persona.getDni() + "' ya esta registrado por otra persona.");
			return "redirect:/personas/editar/" + persona.getIdpersona();
		}
		if (persona.getCorreo() != null && !persona.getCorreo().isBlank()
				&& !persona.getCorreo().equals(existente.getCorreo())
				&& personaRepository.existsByCorreo(persona.getCorreo())) {
			redirect.addFlashAttribute("msgError", "El correo '" + persona.getCorreo() + "' ya esta registrado por otra persona.");
			return "redirect:/personas/editar/" + persona.getIdpersona();
		}

		existente.setNombre(persona.getNombre());
		existente.setApePaterno(persona.getApePaterno());
		existente.setApeMaterno(persona.getApeMaterno());
		existente.setDni(persona.getDni());
		existente.setFechnac(persona.getFechnac());
		existente.setEstCivil(persona.getEstCivil());
		existente.setCelular(persona.getCelular());
		existente.setCorreo(persona.getCorreo());
		existente.setDireccion(persona.getDireccion());
		existente.setEstado("0".equals(persona.getEstado()) ? "0" : "1");

		if (persona.getDistrito() != null && persona.getDistrito().getIddistrito() != null) {
			existente.setDistrito(distritoRepository.findById(persona.getDistrito().getIddistrito()).orElse(null));
		} else {
			existente.setDistrito(null);
		}

		personaService.actualizar(existente);

		boolean logeoChanged = logeo != null && !logeo.isBlank();
		Usuario usuario = usuarioRepository.findByPersona_Idpersona(existente.getIdpersona()).orElse(null);
		if (usuario == null && logeoChanged) {
			if (!logeo.matches("[a-zA-Z0-9]{4,7}")) {
				redirect.addFlashAttribute("msgError", "El usuario debe tener entre 4 y 7 caracteres (solo letras y numeros, sin espacios).");
				return "redirect:/personas/editar/" + persona.getIdpersona();
			}
			if (clave != null && !clave.isBlank() && clave.length() < 8) {
				redirect.addFlashAttribute("msgError", "La contraseña debe tener al menos 8 caracteres.");
				return "redirect:/personas/editar/" + persona.getIdpersona();
			}
			if (usuarioRepository.existsByLogeoIgnoreCase(logeo)) {
				redirect.addFlashAttribute("msgError", "El nombre de usuario '" + logeo + "' ya existe.");
				return "redirect:/personas/editar/" + persona.getIdpersona();
			}
			usuario = new Usuario();
			clienteService.asegurarClienteActivoPorPersona(existente);
			usuario.setLogeo(logeo);
			usuario.setEstado(existente.getEstado());
			usuario.setTokens(50);
			usuario.setUltimaRecargaTokens(LocalDateTime.now());
			usuario.setPersona(existente);
			if (clave != null && !clave.isBlank()) {
				usuario.setClave(passwordEncoder.encode(clave));
			}
			TipoUsuario tu = obtenerTipoUsuarioPorDefecto();
			usuario.setTipoAcceso(tu);
			usuarioRepository.save(usuario);
		} else if (usuario != null) {
			clienteService.asegurarClienteActivoPorPersona(existente);
			usuario.setEstado(existente.getEstado());
			if (logeoChanged && !logeo.equals(usuario.getLogeo())) {
				if (!logeo.matches("[a-zA-Z0-9]{4,7}")) {
					redirect.addFlashAttribute("msgError", "El usuario debe tener entre 4 y 7 caracteres (solo letras y numeros, sin espacios).");
					return "redirect:/personas/editar/" + persona.getIdpersona();
				}
				usuario.setLogeo(logeo);
			}
			if (clave != null && !clave.isBlank()) {
				if (clave.length() < 8) {
					redirect.addFlashAttribute("msgError", "La contraseña debe tener al menos 8 caracteres.");
					return "redirect:/personas/editar/" + persona.getIdpersona();
				}
				usuario.setClave(passwordEncoder.encode(clave));
			}
			TipoUsuario tu = obtenerTipoUsuarioPorDefecto();
			usuario.setTipoAcceso(tu);
			usuarioRepository.save(usuario);
		}
		clienteService.actualizarEstadoPorPersona(existente, existente.getEstado());

		redirect.addFlashAttribute("msgExito", "Persona actualizada correctamente");
		return "redirect:/personas";
	}

	@GetMapping("/activar/{id}")
	public String activar(@PathVariable Integer id, RedirectAttributes redirect) {
		personaService.activarLogico(id);
		redirect.addFlashAttribute("msgExito", "Persona activada correctamente");
		return "redirect:/personas";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
		personaService.eliminarLogico(id);
		redirect.addFlashAttribute("msgExito", "Persona eliminada (desactivada)");
		return "redirect:/personas";
	}
}
