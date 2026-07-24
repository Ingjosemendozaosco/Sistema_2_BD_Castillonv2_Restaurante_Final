package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Categoria;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.service.CategoriaService;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

	private final CategoriaService categoriaService;
	private final ProductoRepository productoRepository;

	public CategoriaController(CategoriaService categoriaService,
			ProductoRepository productoRepository) {
		this.categoriaService = categoriaService;
		this.productoRepository = productoRepository;
	}

	@GetMapping
	public String listar(Model model) {
		model.addAttribute("categorias", categoriaService.listarTodas());
		return "categorias/lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormulario(Model model) {
		model.addAttribute("categoria", new Categoria());
		model.addAttribute("esNuevo", true);
		return "categorias/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Categoria categoria, RedirectAttributes redirect) {
		categoriaService.guardar(categoria);
		redirect.addFlashAttribute("msgExito", "Categoria registrada correctamente");
		return "redirect:/categorias";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		Categoria categoria = categoriaService.buscarPorId(id);
		if (categoria == null) {
			return "redirect:/categorias";
		}
		model.addAttribute("categoria", categoria);
		model.addAttribute("esNuevo", false);
		return "categorias/formulario";
	}

	@PostMapping("/actualizar")
	public String actualizar(@ModelAttribute Categoria categoria, RedirectAttributes redirect) {
		if (categoria.getIdcategoria() == null) {
			redirect.addFlashAttribute("msgError", "No se pudo actualizar: falta el identificador de la categoria");
			return "redirect:/categorias";
		}
		Categoria existente = categoriaService.buscarPorId(categoria.getIdcategoria());
		if (existente == null) {
			return "redirect:/categorias";
		}
		existente.setNomcategoria(categoria.getNomcategoria());
		existente.setEstado(categoria.getEstado());

		categoriaService.actualizar(existente);
		redirect.addFlashAttribute("msgExito", "Categoria actualizada correctamente");
		return "redirect:/categorias";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
		// Verificar si tiene productos asociados
		long totalProductos = productoRepository.findAll().stream()
				.filter(p -> p.getCategoria() != null && p.getCategoria().getIdcategoria().equals(id)
						&& !"0".equals(p.getEstado()))
				.count();

		if (totalProductos > 0) {
			redirect.addFlashAttribute("msgError",
					"No se puede desactivar: existen " + totalProductos + " producto(s) activos en esta categoria");
			return "redirect:/categorias";
		}

		categoriaService.eliminarLogico(id);
		redirect.addFlashAttribute("msgExito", "Categoria desactivada correctamente");
		return "redirect:/categorias";
	}
}
