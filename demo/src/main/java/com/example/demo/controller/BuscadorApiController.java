package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Persona;
import com.example.demo.model.Producto;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.ProductoRepository;

/**
 * Endpoints API para autocompletado en el buscador.
 * Devuelven JSON con los primeros 5 resultados (no consume tokens).
 */
@RestController
@RequestMapping("/api")
public class BuscadorApiController {

	private final PersonaRepository personaRepository;
	private final ProductoRepository productoRepository;

	public BuscadorApiController(PersonaRepository personaRepository,
			ProductoRepository productoRepository) {
		this.personaRepository = personaRepository;
		this.productoRepository = productoRepository;
	}

	/** Autocompletado de personas: devuelve los primeros 10 resultados. */
	@GetMapping("/personas/buscar")
	public ResponseEntity<List<Map<String, String>>> autocompletePersonas(
			@RequestParam("q") String q) {

		List<Persona> resultados = personaRepository.buscar(q.trim()).stream()
				.limit(10)
				.toList();

			List<Map<String, String>> data = resultados.stream().map(p -> {
				Map<String, String> m = new HashMap<>();
				m.put("id", String.valueOf(p.getIdpersona()));
				m.put("nombre", p.getNombre() + " " + p.getApePaterno() + " " + p.getApeMaterno());
				m.put("dni", p.getDni() != null ? p.getDni() : "");
				return m;
			}).toList();

		return ResponseEntity.ok(data);
	}

	/** Autocompletado de productos: devuelve los primeros 10 resultados. */
	@GetMapping("/productos/buscar")
	public ResponseEntity<List<Map<String, String>>> autocompleteProductos(
			@RequestParam("q") String q) {

		List<Producto> resultados = productoRepository.buscar(q.trim()).stream()
				.limit(10)
				.toList();

		List<Map<String, String>> data = resultados.stream().map(p -> {
			Map<String, String> m = new HashMap<>();
			m.put("id", String.valueOf(p.getIdproducto()));
			m.put("nombre", p.getNomproducto());
			m.put("precio", p.getPrecioUnitario() != null ? p.getPrecioUnitario().toString() : "");
			m.put("categoria", p.getCategoria() != null ? p.getCategoria().getNomcategoria() : "");
			return m;
		}).toList();

		return ResponseEntity.ok(data);
	}
}
