package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Producto;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.UnidadMedidaRepository;
import com.example.demo.service.ProductoService;

@Controller
@RequestMapping("/productos")
public class ProductoController {

	private final ProductoService productoService;
	private final CategoriaRepository categoriaRepository;
	private final UnidadMedidaRepository unidadMedidaRepository;

	public ProductoController(ProductoService productoService,
			CategoriaRepository categoriaRepository,
			UnidadMedidaRepository unidadMedidaRepository) {
		this.productoService = productoService;
		this.categoriaRepository = categoriaRepository;
		this.unidadMedidaRepository = unidadMedidaRepository;
	}

	@GetMapping
	public String listar(Model model) {
		model.addAttribute("productos", productoService.listarActivos());
		return "productos/lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormulario(Model model) {
		model.addAttribute("producto", new Producto());
		model.addAttribute("categorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).toList());
		model.addAttribute("unidades", unidadMedidaRepository.findAll().stream()
				.filter(u -> !"0".equals(u.getEstado())).toList());
		model.addAttribute("esNuevo", true);
		return "productos/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Producto producto, RedirectAttributes redirect) {
		productoService.guardar(producto);
		redirect.addFlashAttribute("msgExito", "Producto registrado correctamente");
		return "redirect:/productos";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		Producto producto = productoService.buscarPorId(id);
		if (producto == null) {
			return "redirect:/productos";
		}
		model.addAttribute("producto", producto);
		model.addAttribute("categorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).toList());
		model.addAttribute("unidades", unidadMedidaRepository.findAll().stream()
				.filter(u -> !"0".equals(u.getEstado())).toList());
		model.addAttribute("esNuevo", false);
		return "productos/formulario";
	}

	@PostMapping("/actualizar")
	public String actualizar(@ModelAttribute Producto producto, RedirectAttributes redirect) {
		productoService.actualizar(producto);
		redirect.addFlashAttribute("msgExito", "Producto actualizado correctamente");
		return "redirect:/productos";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
		productoService.eliminarLogico(id);
		redirect.addFlashAttribute("msgExito", "Producto eliminado (desactivado)");
		return "redirect:/productos";
	}
}
