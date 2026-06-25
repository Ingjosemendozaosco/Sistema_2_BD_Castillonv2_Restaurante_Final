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
@Table(name = "USUARIO")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDUSUARIO")
	private Integer idusuario;

	/** Nullable en la BD: un usuario creado desde el registro publico no tiene empleado. */
	@Column(name = "IDEMPLEADO")
	private Integer idempleado;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDTIPO_ACCESO", referencedColumnName = "IDTIPO_ACCESO")
	private TipoAcceso tipoAcceso;

	@Column(name = "LOGEO", length = 30, nullable = false, unique = true)
	private String logeo;

	/** Aqui se guarda tanto la clave en texto plano (seed) como el hash BCrypt (nuevos registros). */
	@Column(name = "CLAVE", length = 100)
	private String clave;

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

	public TipoAcceso getTipoAcceso() {
		return tipoAcceso;
	}

	public void setTipoAcceso(TipoAcceso tipoAcceso) {
		this.tipoAcceso = tipoAcceso;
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
