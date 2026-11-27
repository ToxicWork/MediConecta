package ar.edu.mediconecta.negocio.orientacion;

import ar.edu.mediconecta.modelo.ErrorDeNegocioException;

import java.time.Duration;

/**
 * El paciente pasó el límite de consultas al asistente (OWASP Top 10 para LLM: LLM10, consumo sin límite). La API
 * responde 429 {@code demasiadas_consultas} con {@code Retry-After}.
 */
public class DemasiadasConsultasException extends ErrorDeNegocioException {

    private final transient Duration espera;

    public DemasiadasConsultasException(Duration espera) {
        super("Hiciste muchas consultas seguidas al asistente: probá de nuevo en unos minutos.");
        this.espera = espera;
    }

    public Duration getEspera() {
        return espera;
    }
}
