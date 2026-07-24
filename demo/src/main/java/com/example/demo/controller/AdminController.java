package com.example.demo.controller;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.Persona;
import com.example.demo.model.Producto;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.service.PersonaService;
import com.example.demo.service.ProductoService;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final ProductoService productoService;
	private final PersonaService personaService;
	private final CategoriaRepository categoriaRepository;

	public AdminController(ProductoService productoService,
			PersonaService personaService,
			CategoriaRepository categoriaRepository) {
		this.productoService = productoService;
		this.personaService = personaService;
		this.categoriaRepository = categoriaRepository;
	}

	@GetMapping("/home")
	public String adminHome(Authentication authentication, Model model) {
		List<Producto> productos = productoService.listarTodos();
		List<Persona> personas = personaService.listarTodos();

		long totalProductos = productos.stream().filter(p -> "1".equals(p.getEstado())).count();
		long totalClientes = personas.stream().filter(p -> "1".equals(p.getEstado())).count();

		model.addAttribute("totalClientes", totalClientes);
		model.addAttribute("totalProductos", totalProductos);
		model.addAttribute("totalCategorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).count());

		// Ultimos 5 productos registrados
		model.addAttribute("ultimosProductos", productos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.sorted(Comparator.comparing(Producto::getIdproducto).reversed())
				.limit(5).toList());

		// Ultimos 5 clientes registrados
		model.addAttribute("ultimosClientes", personas.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.sorted(Comparator.comparing(Persona::getIdpersona).reversed())
				.limit(5).toList());

		return "admin/home";
	}

	/* ============================================================
	   DASHBOARD DE PRODUCTOS
	   ============================================================ */
	@GetMapping("/productos/dashboard")
	public String dashboardProductos(Model model) {
		cargarDatosDashboardProductos(model);
		return "admin/dashboard_productos";
	}

	@GetMapping("/productos/dashboard/detalle")
	public String detalleDashboardProductos(Model model) {
		cargarDatosDashboardProductos(model);
		return "admin/dashboard_productos_detalle";
	}

	private void cargarDatosDashboardProductos(Model model) {
		List<Producto> todos = productoService.listarTodos();

		long totalActivos = todos.stream().filter(p -> "1".equals(p.getEstado())).count();
		long totalInactivos = todos.stream().filter(p -> "0".equals(p.getEstado())).count();

		List<Producto> activos = todos.stream().filter(p -> "1".equals(p.getEstado())).toList();

		// Productos mas caros (top 5)
		List<Producto> topCaros = activos.stream()
				.filter(p -> p.getPrecioUnitario() != null)
				.sorted(Comparator.comparing(Producto::getPrecioUnitario).reversed())
				.limit(5)
				.toList();

		// Productos por categoria
		List<Map<String, Object>> porCategoria = activos.stream()
				.filter(p -> p.getCategoria() != null)
				.collect(Collectors.groupingBy(Producto::getCategoria))
				.entrySet().stream()
				.sorted((e1, e2) -> Long.compare(e2.getValue().size(), e1.getValue().size()))
				.map(e -> {
					Map<String, Object> m = new LinkedHashMap<>();
					m.put("nombre", e.getKey().getNomcategoria());
					m.put("cantidad", e.getValue().size());
					long pct = totalActivos == 0 ? 0 : (e.getValue().size() * 100 / totalActivos);
					m.put("porcentaje", pct);
					return m;
				})
				.toList();

		model.addAttribute("totalActivos", totalActivos);
		model.addAttribute("totalInactivos", totalInactivos);
		model.addAttribute("porCategoria", porCategoria);
		model.addAttribute("topCaros", topCaros);
	}

	/* ============================================================
	   DASHBOARD DE CLIENTES
	   ============================================================ */
	@GetMapping("/clientes/dashboard")
	public String dashboardClientes(Model model) {
		cargarDatosDashboardClientes(model);
		return "admin/dashboard_clientes";
	}

	@GetMapping("/clientes/dashboard/detalle")
	public String detalleDashboardClientes(Model model) {
		cargarDatosDashboardClientes(model);
		return "admin/dashboard_clientes_detalle";
	}

	private void cargarDatosDashboardClientes(Model model) {
		List<Persona> todos = personaService.listarTodos();

		long totalActivos = todos.stream().filter(p -> "1".equals(p.getEstado())).count();
		long totalInactivos = todos.stream().filter(p -> "0".equals(p.getEstado())).count();

		// Clientes por distrito
		List<Map<String, Object>> porDistrito = todos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.filter(p -> p.getDistrito() != null)
				.collect(Collectors.groupingBy(Persona::getDistrito))
				.entrySet().stream()
				.sorted((e1, e2) -> Long.compare(e2.getValue().size(), e1.getValue().size()))
				.map(e -> {
					Map<String, Object> m = new LinkedHashMap<>();
					m.put("nombre", e.getKey().getNomdistrito());
					m.put("cantidad", e.getValue().size());
					long pct = totalActivos == 0 ? 0 : (e.getValue().size() * 100 / totalActivos);
					m.put("porcentaje", pct);
					return m;
				})
				.toList();

		// Registrados recientemente (top 8 por ID descendente, ya que no hay feccre)
		List<Persona> recientes = todos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.sorted(Comparator.comparing(Persona::getIdpersona).reversed())
				.limit(8)
				.toList();

		model.addAttribute("totalActivos", totalActivos);
		model.addAttribute("totalInactivos", totalInactivos);
		model.addAttribute("porDistrito", porDistrito);
		model.addAttribute("recientes", recientes);
	}
}
