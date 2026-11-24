package cl.duocuc.induztek.mediciones.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duocuc.induztek.mediciones.dto.MedicionDTO;
import cl.duocuc.induztek.mediciones.dto.MedicionRequest;
import cl.duocuc.induztek.mediciones.exception.RecursoNoEncontradoException;
import cl.duocuc.induztek.mediciones.model.Medicion;
import cl.duocuc.induztek.mediciones.repository.MedicionRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicionServiceTest {

    @Mock
    private MedicionRepository medicionRepository;

    @InjectMocks
    private MedicionService medicionService;

    @Test
    void listar_retornaListaDeMediciones() {
        Medicion m = new Medicion();
        m.setId(1L);
        m.setProtocoloId(1L);
        m.setTipoPrueba("RESISTENCIA_TTR");
        m.setParametro("H1-H2");
        m.setValorMedido(1.23);
        m.setUnidadMedida("Ω");
        m.setCumpleNorma(true);
        m.setFechaMedicion(LocalDateTime.now());

        when(medicionRepository.findAll()).thenReturn(List.of(m));

        List<MedicionDTO> resultado = medicionService.listar();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("RESISTENCIA_TTR", resultado.get(0).getTipoPrueba());
    }

    @Test
    void buscarPorId_medicionNoExiste_lanzaExcepcion() {
        when(medicionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> medicionService.buscarPorId(99L));
    }

    @Test
    void listarPorProtocolo_retornaMedicionesAsociadas() {
        Medicion m = new Medicion();
        m.setId(1L);
        m.setProtocoloId(2L);
        m.setTipoPrueba("AISLAMIENTO_IP");
        m.setParametro("Devanado Primario");
        m.setValorMedido(2.5);
        m.setUnidadMedida("MΩ");
        m.setCumpleNorma(true);
        m.setFechaMedicion(LocalDateTime.now());

        when(medicionRepository.findByProtocoloId(2L)).thenReturn(List.of(m));

        List<MedicionDTO> resultado = medicionService.listarPorProtocolo(2L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(2L, resultado.get(0).getProtocoloId());
    }

    @Test
    void crear_medicionValida_guardaExitosamente() {
        MedicionRequest req = new MedicionRequest();
        req.setProtocoloId(1L);
        req.setTipoPrueba("RESISTENCIA_TTR");
        req.setParametro("X1-X2");
        req.setValorMedido(0.45);
        req.setUnidadMedida("Ω");
        req.setCumpleNorma(true);

        when(medicionRepository.save(any(Medicion.class))).thenAnswer(inv -> {
            Medicion guardada = inv.getArgument(0);
            guardada.setId(5L);
            return guardada;
        });

        MedicionDTO resultado = medicionService.crear(req);

        assertNotNull(resultado);
        assertEquals("X1-X2", resultado.getParametro());
        verify(medicionRepository, times(1)).save(any(Medicion.class));
    }
}
