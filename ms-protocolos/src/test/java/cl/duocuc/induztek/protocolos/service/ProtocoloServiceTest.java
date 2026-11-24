package cl.duocuc.induztek.protocolos.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duocuc.induztek.protocolos.dto.ProtocoloDTO;
import cl.duocuc.induztek.protocolos.dto.ProtocoloRequest;
import cl.duocuc.induztek.protocolos.exception.RecursoNoEncontradoException;
import cl.duocuc.induztek.protocolos.exception.ReglaNegocioException;
import cl.duocuc.induztek.protocolos.model.Protocolo;
import cl.duocuc.induztek.protocolos.repository.ProtocoloRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProtocoloServiceTest {

    @Mock
    private ProtocoloRepository protocoloRepository;

    @InjectMocks
    private ProtocoloService protocoloService;

    @Test
    void listar_retornaListaDeProtocolos() {
        Protocolo p = new Protocolo();
        p.setId(1L);
        p.setCodigoProtocolo("PT-2026-0001");
        p.setClienteId(3L);
        p.setTecnicoId(2L);
        p.setEstado("BORRADOR");
        p.setResultado("PENDIENTE");
        p.setFechaCreacion(LocalDateTime.now());

        when(protocoloRepository.findAll()).thenReturn(List.of(p));

        List<ProtocoloDTO> resultado = protocoloService.listar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("PT-2026-0001", resultado.get(0).getCodigoProtocolo());
    }

    @Test
    void buscarPorId_protocoloNoExiste_lanzaExcepcion() {
        when(protocoloRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> protocoloService.buscarPorId(99L));
    }

    @Test
    void crear_codigoDuplicado_lanzaReglaNegocioException() {
        ProtocoloRequest req = new ProtocoloRequest();
        req.setCodigoProtocolo("PT-2026-0001");
        req.setClienteId(3L);
        req.setTecnicoId(2L);
        req.setEstado("BORRADOR");
        req.setResultado("PENDIENTE");

        when(protocoloRepository.existsByCodigoProtocolo("PT-2026-0001")).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> protocoloService.crear(req));
    }

    @Test
    void crear_protocoloValido_guardaExitosamente() {
        ProtocoloRequest req = new ProtocoloRequest();
        req.setCodigoProtocolo("PT-2026-0007");
        req.setClienteId(3L);
        req.setTecnicoId(2L);
        req.setEstado("BORRADOR");
        req.setResultado("PENDIENTE");

        when(protocoloRepository.existsByCodigoProtocolo("PT-2026-0007")).thenReturn(false);
        when(protocoloRepository.save(any(Protocolo.class))).thenAnswer(inv -> {
            Protocolo guardado = inv.getArgument(0);
            guardado.setId(7L);
            return guardado;
        });

        ProtocoloDTO resultado = protocoloService.crear(req);

        assertNotNull(resultado);
        assertEquals("PT-2026-0007", resultado.getCodigoProtocolo());
        verify(protocoloRepository, times(1)).save(any(Protocolo.class));
    }
}
