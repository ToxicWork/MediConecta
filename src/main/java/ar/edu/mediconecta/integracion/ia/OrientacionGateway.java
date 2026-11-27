package ar.edu.mediconecta.integracion.ia;

import ar.edu.mediconecta.integracion.resiliencia.EstadoCircuito;

import java.util.List;

/**
 * Gateway (Adapter) del proveedor de IA que sugiere la especialidad (ADR-0025). Igual que los otros sistemas externos,
 * el negocio no conoce al proveedor: el adaptador real habla con Claude por el SDK de Anthropic, con timeout de 5 s y
 * circuit breaker. Ante una falla técnica lanza {@code IntegracionNoDisponibleException} y el negocio usa su fallback.
 */
public interface OrientacionGateway {

    /**
     * Pide al modelo una especialidad para el motivo, elegida entre las disponibles.
     *
     * @param motivo         lo que escribió el paciente, ya saneado (sin datos personales)
     * @param especialidades las especialidades de la cartilla, ya saneadas
     * @return lo que respondió el modelo, sin validar: lo valida el negocio
     */
    RespuestaDelModelo orientar(String motivo, List<String> especialidades);

    EstadoCircuito estadoCircuito();
}
