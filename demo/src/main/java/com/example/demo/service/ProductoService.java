package com.example.demo.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Producto;
import com.example.demo.repository.ProductoRepository;

@Service
public class ProductoService {

	private final ProductoRepository productoRepository;

	public ProductoService(ProductoRepository productoRepository) {
		this.productoRepository = productoRepository;
	}

	public List<Producto> listarActivos() {
		return productoRepository.findAll().stream()
				.filter(p -> !"0".equals(p.getEstado()))
				.toList();
	}

	public List<Producto> listarTodos() {
		List<Producto> lista = productoRepository.findAll();
		lista.sort(Comparator.comparing(Producto::getIdproducto).reversed());
		return lista;
	}

	public Producto buscarPorId(Integer id) {
		return productoRepository.findById(id).orElse(null);
	}

	@Transactional
	public Producto guardar(Producto producto) {
		if (producto.getEstado() == null) {
			producto.setEstado("1");
		}
		return productoRepository.save(producto);
	}

	@Transactional
	public Producto actualizar(Producto producto) {
		return productoRepository.save(producto);
	}

	/** Eliminacion logica: cambia ESTADO a '0' para no romper FK existentes. */
	@Transactional
	public void eliminarLogico(Integer id) {
		Producto producto = productoRepository.findById(id).orElse(null);
		if (producto != null) {
			producto.setEstado("0");
			productoRepository.save(producto);
		}
	}

	/** Activacion logica: cambia ESTADO a '1'. */
	@Transactional
	public void activar(Integer id) {
		Producto producto = productoRepository.findById(id).orElse(null);
		if (producto != null) {
			producto.setEstado("1");
			productoRepository.save(producto);
		}
	}
}
