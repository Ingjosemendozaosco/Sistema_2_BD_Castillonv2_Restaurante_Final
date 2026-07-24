package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

	@Query("SELECT u FROM Usuario u WHERE LOWER(u.logeo) = LOWER(:logeo)")
	Optional<Usuario> findByLogeo(@Param("logeo") String logeo);

	Optional<Usuario> findByPersona_Idpersona(Integer idpersona);

	boolean existsByLogeoIgnoreCase(String logeo);
}
