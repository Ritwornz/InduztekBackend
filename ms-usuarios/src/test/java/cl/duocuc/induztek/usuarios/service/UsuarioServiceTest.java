package cl.duocuc.induztek.usuarios.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duocuc.induztek.usuarios.dto.UsuarioRequest;
import cl.duocuc.induztek.usuarios.dto.UsuarioResponse;
import cl.duocuc.induztek.usuarios.exception.RecursoNoEncontradoException;
import cl.duocuc.induztek.usuarios.exception.ReglaNegocioException;
import cl.duocuc.induztek.usuarios.model.Usuario;
import cl.duocuc.induztek.usuarios.repository.UsuarioRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void listar_retornaListaDeUsuarios() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Carlos");
        u.setCorreo("carlos@induztek.cl");
        u.setRol("TECNICO");
        u.setActivo(true);

        when(usuarioRepository.findAll()).thenReturn(List.of(u));

        List<UsuarioResponse> resultado = usuarioService.listar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("carlos@induztek.cl", resultado.get(0).getCorreo());
    }

    @Test
    void buscarPorId_usuarioNoExiste_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> usuarioService.buscarPorId(99L));
    }

    @Test
    void crear_correoDuplicado_lanzaReglaNegocioException() {
        UsuarioRequest req = new UsuarioRequest();
        req.setNombre("Pedro");
        req.setCorreo("carlos@induztek.cl");
        req.setPassword("123456");
        req.setRol("TECNICO");

        when(usuarioRepository.existsByCorreo("carlos@induztek.cl")).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> usuarioService.crear(req));
    }

    @Test
    void crear_clienteSinEmpresa_lanzaReglaNegocioException() {
        UsuarioRequest req = new UsuarioRequest();
        req.setNombre("Minera");
        req.setCorreo("minera@test.cl");
        req.setPassword("123456");
        req.setRol("CLIENTE");
        req.setEmpresa(null);

        when(usuarioRepository.existsByCorreo("minera@test.cl")).thenReturn(false);

        assertThrows(ReglaNegocioException.class, () -> usuarioService.crear(req));
    }

    @Test
    void crear_usuarioValido_guardaExitosamente() {
        UsuarioRequest req = new UsuarioRequest();
        req.setNombre("Alejandro");
        req.setCorreo("alej@induztek.cl");
        req.setPassword("123456");
        req.setRol("TECNICO");

        when(usuarioRepository.existsByCorreo("alej@induztek.cl")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario guardado = inv.getArgument(0);
            guardado.setId(10L);
            return guardado;
        });

        UsuarioResponse respuesta = usuarioService.crear(req);

        assertNotNull(respuesta);
        assertEquals("alej@induztek.cl", respuesta.getCorreo());
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }
}
