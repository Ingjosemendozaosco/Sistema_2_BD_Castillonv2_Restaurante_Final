package com.example.demo.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "DISTRITO")
public class Distrito {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDDISTRITO")
	private Integer iddistrito;

	@Column(name = "IDPROVINCIA")
	private Integer idprovincia;

	@Column(name = "NOMDISTRITO", length = 250)
	private String nomdistrito;

	@Column(name = "ESTADO", length = 1)
	private String estado;

	public Distrito() {
	}

	public Distrito(Integer iddistrito) {
		this.iddistrito = iddistrito;
	}

	public Integer getIddistrito() {
		return iddistrito;
	}

	public void setIddistrito(Integer iddistrito) {
		this.iddistrito = iddistrito;
	}

	public Integer getIdprovincia() {
		return idprovincia;
	}

	public void setIdprovincia(Integer idprovincia) {
		this.idprovincia = idprovincia;
	}

	public String getNomdistrito() {
		return nomdistrito;
	}

	public void setNomdistrito(String nomdistrito) {
		this.nomdistrito = nomdistrito;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
