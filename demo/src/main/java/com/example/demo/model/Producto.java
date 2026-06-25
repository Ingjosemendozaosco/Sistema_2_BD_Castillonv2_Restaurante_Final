package com.example.demo.model;

import java.math.BigDecimal;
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
@Table(name = "PRODUCTO")
public class Producto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDPRODUCTO")
	private Integer idproducto;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDUNIDAD_MEDIDA", referencedColumnName = "IDUNIDAD_MEDIDA")
	private UnidadMedida unidadMedida;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDCATEGORIA", referencedColumnName = "IDCATEGORIA")
	private Categoria categoria;

	@Column(name = "NOMPRODUCTO", length = 100, nullable = false)
	private String nomproducto;

	@Column(name = "DESCRIPCION", length = 250)
	private String descripcion;

	@Column(name = "PRECIO_UNITARIO", precision = 6, scale = 2, nullable = false)
	private BigDecimal precioUnitario;

	@Column(name = "STOCK_ACTUAL")
	private Integer stockActual;

	// ===== Campos de auditoria =====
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

	public Producto() {
	}

	public Integer getIdproducto() {
		return idproducto;
	}

	public void setIdproducto(Integer idproducto) {
		this.idproducto = idproducto;
	}

	public UnidadMedida getUnidadMedida() {
		return unidadMedida;
	}

	public void setUnidadMedida(UnidadMedida unidadMedida) {
		this.unidadMedida = unidadMedida;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public String getNomproducto() {
		return nomproducto;
	}

	public void setNomproducto(String nomproducto) {
		this.nomproducto = nomproducto;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public BigDecimal getPrecioUnitario() {
		return precioUnitario;
	}

	public void setPrecioUnitario(BigDecimal precioUnitario) {
		this.precioUnitario = precioUnitario;
	}

	public Integer getStockActual() {
		return stockActual;
	}

	public void setStockActual(Integer stockActual) {
		this.stockActual = stockActual;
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
