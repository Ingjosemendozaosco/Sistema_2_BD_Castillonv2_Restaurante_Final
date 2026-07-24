package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Persona;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Integer> {

	boolean existsByDni(String dni);
	boolean existsByCorreo(String correo);

	/** Busca personas activas por coincidencia parcial de nombre/apellidos/DNI. */
	@Query("SELECT p FROM Persona p WHERE p.estado = '1' AND " +
			"(:q IS NULL OR :q = '' OR " +
			" LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
			" LOWER(p.apePaterno) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
			" LOWER(p.apeMaterno) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
			" LOWER(CONCAT(p.nombre, ' ', p.apePaterno, ' ', p.apeMaterno)) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
			" p.dni LIKE CONCAT('%', :q, '%') OR " +
			" CAST(p.idpersona AS string) = :q)")
	List<Persona> buscar(@Param("q") String q);
}
