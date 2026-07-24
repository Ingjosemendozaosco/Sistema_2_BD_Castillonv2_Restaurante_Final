package com.example.demo.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;


@Entity
@Table(name = "persona")
public class Persona {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDPERSONA")
	private Integer idpersona;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDDISTRITO", referencedColumnName = "IDDISTRITO")
	private Distrito distrito;

	@Column(name = "NOMBRES", length = 80)
	@NotBlank(message = "El nombre es obligatorio")
	@Pattern(regexp = "^[\\p{L} ]+$", message = "El nombre no debe contener numeros ni caracteres especiales")
	private String nombre;

	@Column(name = "APEPATERNO", length = 70)
	@NotBlank(message = "El apellido paterno es obligatorio")
	@Pattern(regexp = "^[\\p{L} ]+$", message = "El apellido paterno no debe contener numeros ni caracteres especiales")
	private String apePaterno;

	@Column(name = "APEMATERNO", length = 70)
	@NotBlank(message = "El apellido materno es obligatorio")
	@Pattern(regexp = "^[\\p{L} ]+$", message = "El apellido materno no debe contener numeros ni caracteres especiales")
	private String apeMaterno;

	@Column(name = "EST_CIVIL", length = 2)
	private String estCivil;

	@Column(name = "DNI", length = 8)
	@Pattern(regexp = "^(|\\d{8})$", message = "El DNI debe contener exactamente 8 numeros")
	private String dni;

	@Column(name = "DIRECCION", length = 90)
	private String direccion;

	@Column(name = "CELULAR", length = 15)
	@Pattern(regexp = "^(|\\d{9,15})$", message = "El celular debe contener solo numeros")
	private String celular;

	@Column(name = "FECNAC")
	@PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
	private LocalDate fechnac;

	@Column(name = "CORREO", length = 80)
	private String correo;

	@Column(name = "ESTADO", length = 1)
	private String estado;

	public Persona() {
	}

	public Integer getIdpersona() {
		return idpersona;
	}

	public void setIdpersona(Integer idpersona) {
		this.idpersona = idpersona;
	}

	public Distrito getDistrito() {
		return distrito;
	}

	public void setDistrito(Distrito distrito) {
		this.distrito = distrito;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApePaterno() {
		return apePaterno;
	}

	public void setApePaterno(String apePaterno) {
		this.apePaterno = apePaterno;
	}

	public String getApeMaterno() {
		return apeMaterno;
	}

	public void setApeMaterno(String apeMaterno) {
		this.apeMaterno = apeMaterno;
	}

	public String getEstCivil() {
		return estCivil;
	}

	public void setEstCivil(String estCivil) {
		this.estCivil = estCivil;
	}

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getCelular() {
		return celular;
	}

	public void setCelular(String celular) {
		this.celular = celular;
	}

	public LocalDate getFechnac() {
		return fechnac;
	}

	public void setFechnac(LocalDate fechnac) {
		this.fechnac = fechnac;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
