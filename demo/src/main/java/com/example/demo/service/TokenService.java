package com.example.demo.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

/**
 * Gestiona los tokens de busqueda de los usuarios:
 * - Cada usuario arranca con 5 tokens.
 * - Cada busqueda gasta 1 token.
 * - Si pasaron 5 horas desde ULTIMA_RECARGA_TOKENS, se recargan a 5.
 */
@Service
public class TokenService {

	private static final int TOKENS_INICIALES = 50;
	private static final int HORAS_RECARGA = 5;

	private final UsuarioRepository usuarioRepository;

	public TokenService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	/** Devuelve los tokens actuales recargando antes si ya paso el tiempo. */
	@Transactional
	public int obtenerTokens(Usuario usuario) {
		recargarSiCorresponde(usuario);
		return usuario.getTokens() == null ? 0 : usuario.getTokens();
	}

	/** Gasta 1 token. Lanza IllegalStateException si no quedan. */
	@Transactional
	public void gastarToken(Usuario usuario) {
		recargarSiCorresponde(usuario);

		Integer tokens = usuario.getTokens();
		if (tokens == null || tokens <= 0) {
			throw new IllegalStateException("No tienes tokens disponibles. Vuelve en "
					+ minutosParaRecarga(usuario) + " minutos.");
		}

		usuario.setTokens(tokens - 1);
		usuarioRepository.save(usuario);
	}

	/** Calcula cuantos minutos faltan para la recarga. */
	public long minutosParaRecarga(Usuario usuario) {
		if (usuario.getUltimaRecargaTokens() == null) {
			return 0;
		}
		long transcurridas = ChronoUnit.HOURS.between(usuario.getUltimaRecargaTokens(), LocalDateTime.now());
		long restantes = HORAS_RECARGA - transcurridas;
		if (restantes <= 0) {
			return 0;
		}
		long minutosTranscurridos = ChronoUnit.MINUTES.between(
				usuario.getUltimaRecargaTokens(), LocalDateTime.now());
		long minutosTotales = HORAS_RECARGA * 60L;
		return minutosTotales - minutosTranscurridos;
	}

	/** Recarga los tokens si ya pasaron las HORAS_RECARGA desde la ultima recarga. */
	private void recargarSiCorresponde(Usuario usuario) {
		LocalDateTime ultima = usuario.getUltimaRecargaTokens();

		if (ultima == null) {
			// Primera vez o usuario antiguo: asignar tokens
			usuario.setTokens(TOKENS_INICIALES);
			usuario.setUltimaRecargaTokens(LocalDateTime.now());
			usuarioRepository.save(usuario);
			return;
		}

		long horasTranscurridas = ChronoUnit.HOURS.between(ultima, LocalDateTime.now());
		if (horasTranscurridas >= HORAS_RECARGA) {
			usuario.setTokens(TOKENS_INICIALES);
			usuario.setUltimaRecargaTokens(LocalDateTime.now());
			usuarioRepository.save(usuario);
		}
	}
}
