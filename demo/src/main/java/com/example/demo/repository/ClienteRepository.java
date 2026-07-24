package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
	boolean existsByPersona_Idpersona(Integer idpersona);
	java.util.Optional<Cliente> findByPersona_Idpersona(Integer idpersona);
}
