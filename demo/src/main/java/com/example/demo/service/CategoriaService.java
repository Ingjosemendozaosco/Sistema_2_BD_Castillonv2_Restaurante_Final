package com.example.demo.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Categoria;
import com.example.demo.repository.CategoriaRepository;

@Service
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;

	public CategoriaService(CategoriaRepository categoriaRepository) {
		this.categoriaRepository = categoriaRepository;
	}

	public List<Categoria> listarActivas() {
		return categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado()))
				.toList();
	}

	public List<Categoria> listarTodas() {
		List<Categoria> lista = categoriaRepository.findAll();
		lista.sort(Comparator.comparing(Categoria::getIdcategoria).reversed());
		return lista;
	}

	public Categoria buscarPorId(Integer id) {
		return categoriaRepository.findById(id).orElse(null);
	}

	@Transactional
	public Categoria guardar(Categoria categoria) {
		if (categoria.getEstado() == null) {
			categoria.setEstado("1");
		}
		return categoriaRepository.save(categoria);
	}

	@Transactional
	public Categoria actualizar(Categoria categoria) {
		return categoriaRepository.save(categoria);
	}

	@Transactional
	public void eliminarLogico(Integer id) {
		Categoria categoria = categoriaRepository.findById(id).orElse(null);
		if (categoria != null) {
			categoria.setEstado("0");
			categoriaRepository.save(categoria);
		}
	}

	public boolean tieneProductosAsociados(Integer idCategoria) {
		// Se verifica desde el controller usando ProductoRepository
		return false;
	}
}
