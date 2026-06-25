package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Seguridad;

@Repository
public interface SeguridadRepository extends JpaRepository<Seguridad, Integer> {

	Optional<Seguridad> findByIdUsuario_Idusuario(Integer idUsuario);
}
