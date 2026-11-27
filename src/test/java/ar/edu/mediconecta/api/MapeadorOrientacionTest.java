package ar.edu.mediconecta.api;

import ar.edu.mediconecta.api.dto.ProblemaApi;
import ar.edu.mediconecta.negocio.orientacion.DemasiadasConsultasException;
import ar.edu.mediconecta.negocio.orientacion.MotivoInvalidoException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Los errores de la orientación con IA en Problem Details: 422 y 429. */
class MapeadorOrientacionTest {

    private static final String RUTA = "/mediconecta/api/v1/orientacion";

    @Test
    void unMotivoInvalidoEs422DatosInvalidos() {
        ProblemaApi problema = MapeadorDeExcepciones.clasificar(new MotivoInvalidoException("Falta el motivo."), true, RUTA);
        assertEquals(422, problema.status());
        assertEquals("datos_invalidos", problema.error());
        assertEquals("Falta el motivo.", problema.detail());
    }

    @Test
    void pasarElLimiteDeConsultasEs429() {
        ProblemaApi problema = MapeadorDeExcepciones.clasificar(new DemasiadasConsultasException(Duration.ofMinutes(3)),
                true, RUTA);
        assertEquals(429, problema.status());
        assertEquals("demasiadas_consultas", problema.error());
        assertEquals(RUTA, problema.instance());
    }
}
