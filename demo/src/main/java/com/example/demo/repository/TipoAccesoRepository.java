package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.TipoAcceso;

@Repository
public interface TipoAccesoRepository extends JpaRepository<TipoAcceso, Integer> {
}
