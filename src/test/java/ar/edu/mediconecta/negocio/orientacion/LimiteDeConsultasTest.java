package ar.edu.mediconecta.negocio.orientacion;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** OWASP LLM10: un paciente no puede consultar al asistente sin límite. */
class LimiteDeConsultasTest {

    private Instant ahora = Instant.parse("2026-11-30T15:00:00Z");
    private final Clock reloj = new Clock() {
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    };
    private final LimiteDeConsultas limite = new LimiteDeConsultas(3, Duration.ofMinutes(10), reloj);

    @Test
    void laConsultaQuePasaElLimiteDiceCuantoEsperar() {
        limite.registrar("juan");
        ahora = ahora.plusSeconds(60);
        limite.registrar("juan");
        limite.registrar("juan");
        DemasiadasConsultasException demasiadas = assertThrows(DemasiadasConsultasException.class,
                () -> limite.registrar("juan"));
        assertEquals(Duration.ofMinutes(9), demasiadas.getEspera());
    }

    @Test
    void cuandoPasaLaVentanaSePuedeVolverAConsultar() {
        for (int i = 0; i < 3; i++) {
            limite.registrar("juan");
        }
        ahora = ahora.plus(Duration.ofMinutes(10));
        assertDoesNotThrow(() -> limite.registrar("juan"));
    }

    @Test
    void elLimiteEsDeCadaPaciente() {
        for (int i = 0; i < 3; i++) {
            limite.registrar("juan");
        }
        assertDoesNotThrow(() -> limite.registrar("ana"));
    }

    @Test
    void elDelServidorEsDeDiezCadaDiezMinutos() {
        LimiteDeConsultasDeIa delServidor = new LimiteDeConsultasDeIa();
        for (int i = 0; i < LimiteDeConsultasDeIa.MAXIMO; i++) {
            delServidor.registrar("juan");
        }
        assertThrows(DemasiadasConsultasException.class, () -> delServidor.registrar("juan"));
        assertEquals(Duration.ofMinutes(10), LimiteDeConsultasDeIa.VENTANA);
    }
}
