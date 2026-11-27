package ar.edu.mediconecta.integracion.ia;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/**
 * La salida estructurada que se le pide al modelo (structured outputs: el SDK deriva el esquema JSON de este record).
 * Que el JSON tenga esta forma no lo hace confiable: el negocio valida cada campo antes de mostrar nada.
 */
public record RespuestaDelModelo(
        @JsonPropertyDescription("Exactamente uno de los nombres de la lista de especialidades, o vacío.")
        String especialidad,
        @JsonPropertyDescription("Una oración para el paciente, de 200 caracteres como máximo, sin datos personales ni enlaces.")
        String explicacion,
        @JsonPropertyDescription("true si el pedido no es sobre la salud o ninguna especialidad de la lista corresponde.")
        boolean fueraDeDominio) {
}
