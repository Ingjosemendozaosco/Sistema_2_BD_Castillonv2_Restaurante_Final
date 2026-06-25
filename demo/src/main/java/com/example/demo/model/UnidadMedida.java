package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "UNIDAD_MEDIDA")
public class UnidadMedida {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDUNIDAD_MEDIDA")
	private Integer idunidadMedida;

	@Column(name = "NOMUNIDAD_MEDIDA", length = 30)
	private String nomunidadMedida;

	@Column(name = "DECRIPCION", length = 120)
	private String decripcion;

	@Column(name = "ESTADO", length = 1)
	private String estado;

	public UnidadMedida() {
	}

	public UnidadMedida(Integer idunidadMedida) {
		this.idunidadMedida = idunidadMedida;
	}

	public Integer getIdunidadMedida() {
		return idunidadMedida;
	}

	public void setIdunidadMedida(Integer idunidadMedida) {
		this.idunidadMedida = idunidadMedida;
	}

	public String getNomunidadMedida() {
		return nomunidadMedida;
	}

	public void setNomunidadMedida(String nomunidadMedida) {
		this.nomunidadMedida = nomunidadMedida;
	}

	public String getDecripcion() {
		return decripcion;
	}

	public void setDecripcion(String decripcion) {
		this.decripcion = decripcion;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
