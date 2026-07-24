package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
	boolean existsByNomproducto(String nomproducto);

	/** Busca productos activos por nombre o descripcion parcial. */
	@Query("SELECT p FROM Producto p WHERE p.estado = '1' AND " +
			"(:q IS NULL OR :q = '' OR " +
			" LOWER(p.nomproducto) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
			" LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
			" CAST(p.idproducto AS string) = :q)")
	List<Producto> buscar(@Param("q") String q);
}
