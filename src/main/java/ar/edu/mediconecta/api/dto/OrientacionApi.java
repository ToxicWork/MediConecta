package ar.edu.mediconecta.api.dto;

import java.util.List;

/**
 * Respuesta de {@code POST /api/v1/orientacion}.
 *
 * @param especialidad  la especialidad sugerida, una de la cartilla, o {@code null} si no corresponde ninguna
 * @param explicacion   una oración para el paciente
 * @param fuente        {@code IA} (respondió el modelo y pasó los controles) o {@code REGLAS} (el fallback)
 * @param emergencia    si el motivo tiene señales de una emergencia
 * @param avisos        el aviso de que no es un diagnóstico y, si hay señales de emergencia, a quién llamar
 * @param detalle       por qué se usó el fallback, o {@code null}
 * @param profesionales los profesionales de la cartilla con esa especialidad
 */
public record OrientacionApi(String especialidad, String explicacion, String fuente, boolean emergencia,
                             List<String> avisos, String detalle, List<ProfesionalApi> profesionales) {
}
