package cl.duocuc.induztek.usuarios.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import cl.duocuc.induztek.usuarios.dto.UsuarioRequest;
import cl.duocuc.induztek.usuarios.dto.UsuarioResponse;
import cl.duocuc.induztek.usuarios.dto.UsuarioUpdateRequest;
import cl.duocuc.induztek.usuarios.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final UsuarioService usuarioService;

	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@GetMapping
	public ResponseEntity<List<UsuarioResponse>> listar() {
		return ResponseEntity.ok(usuarioService.listar());
	}

	@GetMapping("/{id}")
	public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(usuarioService.buscarPorId(id));
	}

	@GetMapping("/correo/{correo}")
	public ResponseEntity<UsuarioResponse> buscarPorCorreo(@PathVariable String correo) {
		return ResponseEntity.ok(usuarioService.buscarPorCorreo(correo));
	}

	@PostMapping
	public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UsuarioResponse> actualizar(@PathVariable Long id,
			@Valid @RequestBody UsuarioUpdateRequest request) {
		return ResponseEntity.ok(usuarioService.actualizar(id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void eliminar(@PathVariable Long id) {
		usuarioService.eliminar(id);
	}
		@PostMapping(value = "/{id}/foto", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<UsuarioResponse> subirFoto(
			@PathVariable Long id,
			@RequestParam("archivo") org.springframework.web.multipart.MultipartFile archivo) {
		return ResponseEntity.ok(usuarioService.guardarFoto(id, archivo));
	}

	@GetMapping(value = "/fotos/{nombreArchivo}", produces = {org.springframework.http.MediaType.IMAGE_JPEG_VALUE, org.springframework.http.MediaType.IMAGE_PNG_VALUE})
	public ResponseEntity<byte[]> obtenerFoto(@PathVariable String nombreArchivo) {
		byte[] imagen = usuarioService.obtenerFoto(nombreArchivo);
		return ResponseEntity.ok(imagen);
	}

		@PostMapping("/recuperar-clave/solicitar")
	public ResponseEntity<java.util.Map<String, String>> solicitarRecuperacion(
			@RequestBody java.util.Map<String, String> body) {
		String email = body.get("email");
		usuarioService.solicitarCodigoRecuperacion(email);
		return ResponseEntity.ok(java.util.Map.of("mensaje", "Código generado y enviado"));
	}

	@PostMapping("/recuperar-clave/confirmar")
	public ResponseEntity<java.util.Map<String, String>> confirmarRecuperacion(
			@RequestBody java.util.Map<String, String> body) {
		String email = body.get("email");
		String codigo = body.get("codigo");
		String nuevaPassword = body.get("nuevaPassword");
		usuarioService.confirmarRecuperacion(email, codigo, nuevaPassword);
		return ResponseEntity.ok(java.util.Map.of("mensaje", "Contraseña actualizada exitosamente"));
	}

}
