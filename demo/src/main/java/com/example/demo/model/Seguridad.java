package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "SEGURIDAD")
public class Seguridad {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDSEGURIDAD")
	private Integer idseguridad;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDUSUARIO", referencedColumnName = "IDUSUARIO", unique = true)
	private Usuario idUsuario;

	@Column(name = "PASSWORD_HASH", length = 255, nullable = false)
	private String passwordHash;

	@Column(name = "TOKEN", length = 512)
	private String token;

	@Column(name = "TOKEN_EXPIRA")
	private LocalDateTime tokenExpira;

	@Column(name = "TOKEN_ACTIVO", length = 1)
	private String tokenActivo;

	@Column(name = "USUCRE", length = 30)
	private String usucre;

	@Column(name = "PCCRE", length = 30)
	private String pccre;

	@Column(name = "FECCRE")
	private LocalDateTime feccre;

	@Column(name = "USUMOD", length = 30)
	private String usumod;

	@Column(name = "PCMOD", length = 30)
	private String pcmod;

	@Column(name = "FECMOD")
	private LocalDateTime fecmod;

	@Column(name = "ESTADO", length = 1)
	private String estado;

	public Seguridad() {
	}

	public Integer getIdseguridad() {
		return idseguridad;
	}

	public void setIdseguridad(Integer idseguridad) {
		this.idseguridad = idseguridad;
	}

	public Usuario getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(Usuario idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public LocalDateTime getTokenExpira() {
		return tokenExpira;
	}

	public void setTokenExpira(LocalDateTime tokenExpira) {
		this.tokenExpira = tokenExpira;
	}

	public String getTokenActivo() {
		return tokenActivo;
	}

	public void setTokenActivo(String tokenActivo) {
		this.tokenActivo = tokenActivo;
	}

	public String getUsucre() {
		return usucre;
	}

	public void setUsucre(String usucre) {
		this.usucre = usucre;
	}

	public String getPccre() {
		return pccre;
	}

	public void setPccre(String pccre) {
		this.pccre = pccre;
	}

	public LocalDateTime getFeccre() {
		return feccre;
	}

	public void setFeccre(LocalDateTime feccre) {
		this.feccre = feccre;
	}

	public String getUsumod() {
		return usumod;
	}

	public void setUsumod(String usumod) {
		this.usumod = usumod;
	}

	public String getPcmod() {
		return pcmod;
	}

	public void setPcmod(String pcmod) {
		this.pcmod = pcmod;
	}

	public LocalDateTime getFecmod() {
		return fecmod;
	}

	public void setFecmod(LocalDateTime fecmod) {
		this.fecmod = fecmod;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
