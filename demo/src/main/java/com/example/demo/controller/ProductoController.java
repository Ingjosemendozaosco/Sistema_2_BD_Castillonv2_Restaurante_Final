package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Producto;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.service.ProductoService;

@Controller
@RequestMapping("/productos")
public class ProductoController {

	private final ProductoService productoService;
	private final CategoriaRepository categoriaRepository;
	private final ProductoRepository productoRepository;

	public ProductoController(ProductoService productoService,
			CategoriaRepository categoriaRepository,
			ProductoRepository productoRepository) {
		this.productoService = productoService;
		this.categoriaRepository = categoriaRepository;
		this.productoRepository = productoRepository;
	}

	@GetMapping("/check-nombre")
	@ResponseBody
	public boolean checkNombre(@RequestParam String nombre,
			@RequestParam(required = false) Integer id) {
		if (id != null) {
			Producto p = productoRepository.findById(id).orElse(null);
			if (p != null && p.getNomproducto().equalsIgnoreCase(nombre)) {
				return false; // mismo producto editandose
			}
		}
		return productoRepository.existsByNomproducto(nombre);
	}

	@GetMapping
	public String listar(Model model) {
		// Mostrar todos los productos (activos e inactivos) - se filtran con la barra de busqueda
		model.addAttribute("productos", productoService.listarTodos());
		model.addAttribute("categorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).toList());
		return "productos/lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormulario(Model model) {
		model.addAttribute("producto", new Producto());
		model.addAttribute("categorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).toList());
		model.addAttribute("esNuevo", true);
		return "productos/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Producto producto, RedirectAttributes redirect) {
		// Re-asociar la categoria desde la BD (evita TransientPropertyValueException)
		if (producto.getCategoria() != null && producto.getCategoria().getIdcategoria() != null) {
			producto.setCategoria(categoriaRepository.findById(producto.getCategoria().getIdcategoria()).orElse(null));
		}
		// Validar precio maximo
		if (producto.getPrecioUnitario() != null && producto.getPrecioUnitario().compareTo(new BigDecimal("1000")) > 0) {
			redirect.addFlashAttribute("msgError", "El precio no puede superar los S/ 1,000.00");
			return "redirect:/productos/nuevo";
		}
		// Validar nombre duplicado
		if (productoRepository.existsByNomproducto(producto.getNomproducto())) {
			redirect.addFlashAttribute("msgWarning", "Ya existe un producto con el nombre \"" + producto.getNomproducto() + "\"");
		}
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
		model.addAttribute("esNuevo", false);
		return "productos/formulario";
	}

	@PostMapping("/actualizar")
	public String actualizar(@ModelAttribute Producto producto, RedirectAttributes redirect) {
		// Validar que el ID llegue correctamente
		if (producto.getIdproducto() == null) {
			redirect.addFlashAttribute("msgError", "No se pudo actualizar: falta el identificador del producto");
			return "redirect:/productos";
		}
		// Cargar el producto original
		Producto existente = productoService.buscarPorId(producto.getIdproducto());
		if (existente == null) {
			return "redirect:/productos";
		}
		// Validar precio maximo
		if (producto.getPrecioUnitario() != null && producto.getPrecioUnitario().compareTo(new BigDecimal("1000")) > 0) {
			redirect.addFlashAttribute("msgError", "El precio no puede superar los S/ 1,000.00");
			return "redirect:/productos/editar/" + producto.getIdproducto();
		}
		// Validar nombre duplicado (solo si cambio el nombre)
		if (!existente.getNomproducto().equalsIgnoreCase(producto.getNomproducto())
				&& productoRepository.existsByNomproducto(producto.getNomproducto())) {
			redirect.addFlashAttribute("msgWarning", "Ya existe otro producto con el nombre \"" + producto.getNomproducto() + "\"");
		}
		// Copiar solo los campos editables del formulario
		existente.setNomproducto(producto.getNomproducto());
		existente.setDescripcion(producto.getDescripcion());
		existente.setPrecioUnitario(producto.getPrecioUnitario());
		existente.setMarca(producto.getMarca());
		// Actualizar estado si se envía desde el formulario (checkbox)
		if (producto.getEstado() != null) {
			existente.setEstado(producto.getEstado());
		}

		// Re-asociar la categoria desde la BD (evita TransientPropertyValueException)
		if (producto.getCategoria() != null && producto.getCategoria().getIdcategoria() != null) {
			existente.setCategoria(categoriaRepository.findById(producto.getCategoria().getIdcategoria()).orElse(null));
		} else {
			existente.setCategoria(null);
		}

		productoService.actualizar(existente);
		redirect.addFlashAttribute("msgExito", "Producto actualizado correctamente");
		return "redirect:/productos";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
		productoService.eliminarLogico(id);
		redirect.addFlashAttribute("msgExito", "Producto eliminado (desactivado)");
		return "redirect:/productos";
	}

	@GetMapping("/activar/{id}")
	public String activar(@PathVariable Integer id, RedirectAttributes redirect) {
		productoService.activar(id);
		redirect.addFlashAttribute("msgExito", "Producto activado correctamente");
		return "redirect:/productos";
	}
}
