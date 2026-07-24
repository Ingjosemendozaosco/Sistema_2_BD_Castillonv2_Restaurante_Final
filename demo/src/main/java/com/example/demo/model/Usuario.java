package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDUSUARIO")
	private Integer idusuario;

	/** Nullable en la BD: un usuario creado desde el registro publico no tiene empleado. */
	@Column(name = "IDEMPLEADO")
	private Integer idempleado;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDTIPO_USUARIO", referencedColumnName = "IDTIPO_USUARIO")
	private TipoUsuario tipoAcceso;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "IDPERSONA", referencedColumnName = "IDPERSONA")
	private Persona persona;

	@Column(name = "LOGEO", length = 90, nullable = false, unique = true)
	private String logeo;

	/** Aqui se guarda tanto la clave en texto plano (seed) como el hash BCrypt (nuevos registros). */
	@Column(name = "CLAVE", length = 100)
	private String clave;

	@Column(name = "TOKENS")
	private Integer tokens;

	@Column(name = "ULTIMA_RECARGA_TOKENS")
	private LocalDateTime ultimaRecargaTokens;

	@Column(name = "ESTADO", length = 1)
	private String estado;

	public Usuario() {
	}

	public Integer getIdusuario() {
		return idusuario;
	}

	public void setIdusuario(Integer idusuario) {
		this.idusuario = idusuario;
	}

	public Integer getIdempleado() {
		return idempleado;
	}

	public void setIdempleado(Integer idempleado) {
		this.idempleado = idempleado;
	}

	public TipoUsuario getTipoAcceso() {
		return tipoAcceso;
	}

	public void setTipoAcceso(TipoUsuario tipoAcceso) {
		this.tipoAcceso = tipoAcceso;
	}

	public Persona getPersona() {
		return persona;
	}

	public void setPersona(Persona persona) {
		this.persona = persona;
	}

	public String getLogeo() {
		return logeo;
	}

	public void setLogeo(String logeo) {
		this.logeo = logeo;
	}

	public String getClave() {
		return clave;
	}

	public void setClave(String clave) {
		this.clave = clave;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public Integer getTokens() {
		return tokens;
	}

	public void setTokens(Integer tokens) {
		this.tokens = tokens;
	}

	public LocalDateTime getUltimaRecargaTokens() {
		return ultimaRecargaTokens;
	}

	public void setUltimaRecargaTokens(LocalDateTime ultimaRecargaTokens) {
		this.ultimaRecargaTokens = ultimaRecargaTokens;
	}
}
