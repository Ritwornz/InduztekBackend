package cl.duocuc.induztek.usuarios.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duocuc.induztek.usuarios.dto.UsuarioRequest;
import cl.duocuc.induztek.usuarios.dto.UsuarioResponse;
import cl.duocuc.induztek.usuarios.dto.UsuarioUpdateRequest;
import cl.duocuc.induztek.usuarios.exception.RecursoNoEncontradoException;
import cl.duocuc.induztek.usuarios.exception.ReglaNegocioException;
import cl.duocuc.induztek.usuarios.model.Usuario;
import cl.duocuc.induztek.usuarios.repository.UsuarioRepository;
import java.security.MessageDigest;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Autowired;



@Service
public class UsuarioService {

	private static final String ROL_CLIENTE = "CLIENTE";

	private final UsuarioRepository usuarioRepository;

	public UsuarioService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Transactional(readOnly = true)
	public List<UsuarioResponse> listar() {
		return usuarioRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public UsuarioResponse buscarPorId(Long id) {
		return toResponse(obtenerOFallar(id));
	}

	@Transactional(readOnly = true)
	public UsuarioResponse buscarPorCorreo(String correo) {
		return usuarioRepository.findByCorreo(correo)
				.map(this::toResponse)
				.orElseThrow(() -> new RecursoNoEncontradoException(
						"No se encontró un usuario con el correo " + correo));
	}

	@Transactional
	public UsuarioResponse crear(UsuarioRequest request) {
		if (usuarioRepository.existsByCorreo(request.getCorreo())) {
			throw new ReglaNegocioException("Ya existe un usuario con el correo " + request.getCorreo());
		}
		validarEmpresaCliente(request.getRol(), request.getEmpresa());

		Usuario usuario = new Usuario();
		usuario.setNombre(request.getNombre());
		usuario.setCorreo(request.getCorreo().toLowerCase());
		usuario.setPasswordHash(generarSha256(request.getPassword()));
		usuario.setRol(request.getRol());
		usuario.setActivo(request.getActivo() == null ? Boolean.TRUE : request.getActivo());
		usuario.setEmpresa(request.getEmpresa());
		return toResponse(usuarioRepository.save(usuario));
	}

	@Transactional
	public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request) {
		Usuario usuario = obtenerOFallar(id);
		if (usuarioRepository.existsByCorreoAndIdNot(request.getCorreo(), id)) {
			throw new ReglaNegocioException("Ya existe un usuario con el correo " + request.getCorreo());
		}
		validarEmpresaCliente(request.getRol(), request.getEmpresa());

		usuario.setNombre(request.getNombre());
		usuario.setCorreo(request.getCorreo().toLowerCase());
		usuario.setRol(request.getRol());
		usuario.setActivo(request.getActivo() == null ? usuario.getActivo() : request.getActivo());
		usuario.setEmpresa(request.getEmpresa());
		if (request.getPassword() != null && !request.getPassword().isBlank()) {
			usuario.setPasswordHash(generarSha256(request.getPassword()));
		}
		return toResponse(usuarioRepository.save(usuario));
	}

	@Transactional
	public void eliminar(Long id) {
		Usuario usuario = obtenerOFallar(id);
		usuarioRepository.delete(usuario);
	}

	private Usuario obtenerOFallar(Long id) {
		return usuarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el usuario con id " + id));
	}

	private void validarEmpresaCliente(String rol, String empresa) {
		if (ROL_CLIENTE.equals(rol) && (empresa == null || empresa.isBlank())) {
			throw new ReglaNegocioException("La empresa es obligatoria cuando el rol es CLIENTE");
		}
	}

		private UsuarioResponse toResponse(Usuario usuario) {
		return new UsuarioResponse(
			usuario.getId(),
			usuario.getNombre(),
			usuario.getCorreo(),
			usuario.getRol(),
			usuario.getActivo(),
			usuario.getEmpresa(),
			usuario.getFotoUrl()
		);
	}


	private String generarSha256(String password) {
		if (password == null || password.isBlank()) {
			return "";
		}
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder();
			for (byte b : hash) {
				hex.append(String.format("%02x", b));
			}
			return hex.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("Error al generar hash SHA-256", e);
		}
	}
		private final Path directorioFotos = Paths.get("uploads", "fotos");

	@Transactional
	public UsuarioResponse guardarFoto(Long id, MultipartFile archivo) {
		Usuario usuario = obtenerOFallar(id);
		try {
			if (!Files.exists(directorioFotos)) {
				Files.createDirectories(directorioFotos);
			}

			String extension = ".jpg";
			if (archivo.getOriginalFilename() != null && archivo.getOriginalFilename().contains(".")) {
				extension = archivo.getOriginalFilename().substring(archivo.getOriginalFilename().lastIndexOf("."));
			}

			String nombreArchivo = "perfil_" + id + "_" + System.currentTimeMillis() + extension;
			Path rutaDestino = directorioFotos.resolve(nombreArchivo);
			Files.copy(archivo.getInputStream(), rutaDestino, StandardCopyOption.REPLACE_EXISTING);

			String urlPublica = "/api/usuarios/fotos/" + nombreArchivo;
			usuario.setFotoUrl(urlPublica);
			return toResponse(usuarioRepository.save(usuario));
		} catch (IOException e) {
			throw new ReglaNegocioException("Error al almacenar la foto: " + e.getMessage());
		}
	}

	@Transactional(readOnly = true)
	public byte[] obtenerFoto(String nombreArchivo) {
		try {
			Path rutaArchivo = directorioFotos.resolve(nombreArchivo);
			if (!Files.exists(rutaArchivo)) {
				throw new RecursoNoEncontradoException("Foto no encontrada: " + nombreArchivo);
			}
			return Files.readAllBytes(rutaArchivo);
		} catch (IOException e) {
			throw new ReglaNegocioException("Error al leer la foto: " + e.getMessage());
		}
	}

		@Autowired(required = false)
	private JavaMailSender mailSender;

	// Almacén temporal en memoria: correo -> código de 6 dígitos
	private final Map<String, String> codigosRecuperacion = new ConcurrentHashMap<>();

	public void solicitarCodigoRecuperacion(String correo) {
		Usuario usuario = usuarioRepository.findByCorreo(correo)
				.orElseThrow(() -> new RecursoNoEncontradoException("No existe usuario con el correo: " + correo));

		// Genera código aleatorio de 6 dígitos
		String codigo = String.format("%06d", new Random().nextInt(999999));
		codigosRecuperacion.put(correo.trim().toLowerCase(), codigo);

		System.out.println("=========================================");
		System.out.println("CÓDIGO DE RECUPERACIÓN GENERADO: " + codigo + " PARA: " + correo);
		System.out.println("=========================================");

		// Intenta enviar el correo si Gmail está configurado
		if (mailSender != null) {
			try {
				SimpleMailMessage mensaje = new SimpleMailMessage();
				mensaje.setTo(correo);
				mensaje.setSubject("Induztek - Código de Recuperación de Contraseña");
				mensaje.setText("Tu código de recuperación es: " + codigo + "\n\nEste código es de un solo uso.");
				mailSender.send(mensaje);
				System.out.println("Correo enviado con éxito a: " + correo);
			} catch (Exception e) {
				System.err.println("Error al enviar correo por Gmail: " + e.getMessage());
			}
		}
	}

	public void confirmarRecuperacion(String correo, String codigo, String nuevaPassword) {
		String correoKey = correo.trim().toLowerCase();
		String codigoGuardado = codigosRecuperacion.get(correoKey);

		if (codigoGuardado == null || !codigoGuardado.equals(codigo.trim())) {
			throw new IllegalArgumentException("Código inválido o expirado");
		}

		Usuario usuario = usuarioRepository.findByCorreo(correo)
				.orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

		usuario.setPasswordHash(generarSha256(nuevaPassword));		usuarioRepository.save(usuario);

		codigosRecuperacion.remove(correoKey);
	}

	private String encriptarSha256(String texto) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(texto.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder();
			for (byte b : hash) {
				String h = Integer.toHexString(0xff & b);
				if (h.length() == 1) hex.append('0');
				hex.append(h);
			}
			return hex.toString();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

}
