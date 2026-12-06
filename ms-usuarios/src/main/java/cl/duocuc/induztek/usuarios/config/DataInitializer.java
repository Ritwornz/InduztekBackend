package cl.duocuc.induztek.usuarios.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import cl.duocuc.induztek.usuarios.model.Usuario;
import cl.duocuc.induztek.usuarios.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

	private final UsuarioRepository usuarioRepository;

	// Hash SHA-256 de "123456"
	private static final String CLAVE_123456 = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

	public DataInitializer(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public void run(String... args) {
		if (usuarioRepository.count() > 0) {
			return;
		}

		// ID 1: Administrador Induztek
		Usuario admin = new Usuario();
		admin.setNombre("Administrador Induztek");
		admin.setCorreo("admin@induztek.cl");
		admin.setPasswordHash(CLAVE_123456);
		admin.setRol("ADMINISTRADOR");
		admin.setActivo(true);
		usuarioRepository.save(admin);

		// ID 2: Carlos Sánchez (Técnico de terreno)
		Usuario tecnico = new Usuario();
		tecnico.setNombre("Carlos Sánchez");
		tecnico.setCorreo("carlos.sanchez@induztek.cl");
		tecnico.setPasswordHash(CLAVE_123456);
		tecnico.setRol("TECNICO");
		tecnico.setActivo(true);
		usuarioRepository.save(tecnico);

		// ID 3: Juan Pérez (Cliente supervisor)
		Usuario cliente = new Usuario();
		cliente.setNombre("Juan Pérez");
		cliente.setCorreo("cliente.minera@induztek.cl");
		cliente.setPasswordHash(CLAVE_123456);
		cliente.setRol("CLIENTE");
		cliente.setEmpresa("Minera Los Pelambres");
		cliente.setActivo(true);
		usuarioRepository.save(cliente);

		// ID 4: Ángel Galdames (Administrador)
		Usuario angel = new Usuario();
		angel.setNombre("Ángel Galdames");
		angel.setCorreo("angelgaldamesavello@gmail.com");
		angel.setPasswordHash(CLAVE_123456);
		angel.setRol("ADMINISTRADOR");
		angel.setActivo(true);
		usuarioRepository.save(angel);
	}
}
