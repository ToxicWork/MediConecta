package ar.edu.mediconecta.integracion.obrasocial;

import jakarta.xml.ws.WebServiceException;
import org.junit.jupiter.api.Test;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Qué fallas del legado se reintentan (Eje C, «no responde en 5 s»): un legado lento no, para que el fallback llegue
 * antes de los 5 s; una falla de conexión, que es rápida, sí.
 */
class RespuestaDemoradaTest {

    @Test
    void unTimeoutDeLecturaEsUnaRespuestaDemorada() {
        assertTrue(CoberturaSoapAdapter.esRespuestaDemorada(
                new WebServiceException("Could not send Message.", new SocketTimeoutException("Read timed out"))));
        assertTrue(CoberturaSoapAdapter.esRespuestaDemorada(
                new WebServiceException(new HttpTimeoutException("request timed out"))));
    }

    @Test
    void unaFallaAlConectarNoLoEsYSeReintenta() {
        assertFalse(CoberturaSoapAdapter.esRespuestaDemorada(
                new WebServiceException(new SocketTimeoutException("Connect timed out"))));
        assertFalse(CoberturaSoapAdapter.esRespuestaDemorada(
                new WebServiceException(new HttpConnectTimeoutException("HTTP connect timed out"))));
        assertFalse(CoberturaSoapAdapter.esRespuestaDemorada(
                new WebServiceException(new ConnectException("Connection refused"))));
    }

    @Test
    void otraFallaTecnicaNoEsUnaDemora() {
        assertFalse(CoberturaSoapAdapter.esRespuestaDemorada(new WebServiceException("HTTP 503")));
    }
}
