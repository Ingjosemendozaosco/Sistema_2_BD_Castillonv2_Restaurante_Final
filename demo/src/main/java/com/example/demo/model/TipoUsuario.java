package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tipo_usuario")
public class TipoUsuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDTIPO_USUARIO")
	private Integer idtipoAcceso;

	@Column(name = "NOMUSUARIO", length = 90)
	private String nomtipoAcceso;

	@Column(name = "ESTADO", length = 1)
	private String estado;

	public TipoUsuario() {
	}

	public TipoUsuario(Integer idtipoAcceso) {
		this.idtipoAcceso = idtipoAcceso;
	}

	public Integer getIdtipoAcceso() {
		return idtipoAcceso;
	}

	public void setIdtipoAcceso(Integer idtipoAcceso) {
		this.idtipoAcceso = idtipoAcceso;
	}

	public String getNomtipoAcceso() {
		return nomtipoAcceso;
	}

	public void setNomtipoAcceso(String nomtipoAcceso) {
		this.nomtipoAcceso = nomtipoAcceso;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
