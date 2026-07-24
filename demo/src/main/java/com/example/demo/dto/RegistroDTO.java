package com.example.demo.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que se piden en el formulario de registro publico.
 * Combina campos de PERSONA + USUARIO + SEGURIDAD.
 */
public class RegistroDTO {

	// --- Datos personales (PERSONA) ---
	@NotBlank(message = "El nombre es obligatorio")
	@Pattern(regexp = "^[\\p{L} ]+$", message = "El nombre no debe contener numeros ni caracteres especiales")
	private String nombre;

	@NotBlank(message = "El apellido paterno es obligatorio")
	@Pattern(regexp = "^[\\p{L} ]+$", message = "El apellido paterno no debe contener numeros ni caracteres especiales")
	private String apePaterno;

	@NotBlank(message = "El apellido materno es obligatorio")
	@Pattern(regexp = "^[\\p{L} ]+$", message = "El apellido materno no debe contener numeros ni caracteres especiales")
	private String apeMaterno;

	@NotBlank(message = "El DNI es obligatorio")
	@Size(min = 8, max = 8, message = "El DNI debe tener 8 digitos")
	@Pattern(regexp = "\\d{8}", message = "El DNI debe contener exactamente 8 numeros")
	private String dni;

	@PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
	private LocalDate fechnac;
	private String direccion;
	@Pattern(regexp = "^(|\\d{9,15})$", message = "El celular debe contener solo numeros")
	private String celular;

	@Email(message = "El correo no es valido")
	private String correo;
	private String estCivil;
	private Integer iddistrito;

	// --- Datos de acceso (USUARIO + SEGURIDAD) ---
	@NotBlank(message = "El usuario es obligatorio")
	@Size(min = 4, max = 7, message = "El usuario debe tener entre 4 y 7 caracteres")
	@Pattern(regexp = "[a-zA-Z0-9]{4,7}", message = "Solo letras y numeros, sin espacios ni caracteres especiales")
	private String logeo;

	@NotBlank(message = "La clave es obligatoria")
	@Size(min = 8, message = "La clave debe tener al menos 8 caracteres")
	private String clave;

	private Integer idtipoAcceso;

	public RegistroDTO() {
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

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public LocalDate getFechnac() {
		return fechnac;
	}

	public void setFechnac(LocalDate fechnac) {
		this.fechnac = fechnac;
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

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getEstCivil() {
		return estCivil;
	}

	public void setEstCivil(String estCivil) {
		this.estCivil = estCivil;
	}

	public Integer getIddistrito() {
		return iddistrito;
	}

	public void setIddistrito(Integer iddistrito) {
		this.iddistrito = iddistrito;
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

	public Integer getIdtipoAcceso() {
		return idtipoAcceso;
	}

	public void setIdtipoAcceso(Integer idtipoAcceso) {
		this.idtipoAcceso = idtipoAcceso;
	}
}
