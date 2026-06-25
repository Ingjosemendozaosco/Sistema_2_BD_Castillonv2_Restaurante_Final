package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Distrito;

@Repository
public interface DistritoRepository extends JpaRepository<Distrito, Integer> {
}
