package ar.edu.mediconecta.negocio;

import ar.edu.mediconecta.Fixtures;
import ar.edu.mediconecta.Inyectar;
import ar.edu.mediconecta.integracion.ia.OrientacionGateway;
import ar.edu.mediconecta.integracion.ia.RespuestaDelModelo;
import ar.edu.mediconecta.modelo.Profesional;
import ar.edu.mediconecta.negocio.orientacion.FuenteDeOrientacion;
import ar.edu.mediconecta.negocio.orientacion.LimiteDeConsultasDeIa;
import ar.edu.mediconecta.negocio.orientacion.MotivoInvalidoException;
import ar.edu.mediconecta.negocio.orientacion.ResultadoOrientacion;
import jakarta.ejb.SessionContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** El servicio que usan la web y la API: límite por paciente, la cartilla como lista y los profesionales sugeridos. */
class ServicioDeOrientacionTest {

    private final OrientacionGateway gateway = mock(OrientacionGateway.class);
    private final ServicioDeAgenda agenda = mock(ServicioDeAgenda.class);
    private final LimiteDeConsultasDeIa limite = mock(LimiteDeConsultasDeIa.class);
    private final SessionContext contexto = mock(SessionContext.class);
    private final Profesional traumatologa = Fixtures.profesional(1L, "Traumatología");
    private final Profesional cardiologo = Fixtures.profesional(2L, "Cardiología");
    private ServicioDeOrientacion servicio;

    @BeforeEach
    void armar() {
        servicio = new ServicioDeOrientacion();
        Inyectar.en(servicio, "gateway", gateway);
        Inyectar.en(servicio, "agenda", agenda);
        Inyectar.en(servicio, "limite", limite);
        Inyectar.en(servicio, "contexto", contexto);
        Principal juan = () -> "juan.perez@mediconecta.test";
        when(contexto.getCallerPrincipal()).thenReturn(juan);
        when(agenda.profesionales()).thenReturn(List.of(traumatologa, cardiologo));
    }

    @Test
    void consultaAlAsistenteConLaCartillaYCuentaLaConsultaDelPaciente() {
        when(gateway.orientar(anyString(), anyList())).thenReturn(new RespuestaDelModelo("Traumatología", "Ok.", false));
        ResultadoOrientacion resultado = servicio.orientar("me duele la rodilla");
        assertEquals("Traumatología", resultado.especialidad());
        assertEquals(FuenteDeOrientacion.IA, resultado.fuente());
        verify(limite).registrar("juan.perez@mediconecta.test");
        verify(gateway).orientar("me duele la rodilla", List.of("Cardiología", "Traumatología"));
    }

    @Test
    void unMotivoInvalidoNoGastaUnaConsulta() {
        assertThrows(MotivoInvalidoException.class, () -> servicio.orientar(""));
        verify(limite, never()).registrar(any());
    }

    @Test
    void ofreceLosProfesionalesDeLaEspecialidadSugerida() {
        assertEquals(List.of(traumatologa), servicio.profesionalesDe("traumatologia"));
        assertTrue(servicio.profesionalesDe(null).isEmpty());
        assertTrue(servicio.profesionalesDe("Dermatología").isEmpty());
    }
}
