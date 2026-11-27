package ar.edu.mediconecta.negocio.orientacion;

import java.io.Serializable;

/**
 * Lo que ve el paciente.
 *
 * @param especialidad  una de las especialidades de la cartilla, o {@code null} si no corresponde ninguna
 * @param explicacion   una oración ya validada (del modelo) o un texto fijo (del fallback)
 * @param fuente        IA o reglas
 * @param emergencia    si el motivo tiene señales de una emergencia
 * @param detalle       por qué se usó el fallback, o {@code null} si respondió la IA
 */
public record ResultadoOrientacion(String especialidad, String explicacion, FuenteDeOrientacion fuente,
                                   boolean emergencia, String detalle) implements Serializable {

    /** El aviso que acompaña siempre a la sugerencia. */
    public static final String AVISO = "Es una orientación para elegir especialista, no un diagnóstico.";

    public static final String AVISO_EMERGENCIA =
            "Si es una emergencia, llamá ya al 107 (SAME) o al 911, o andá a la guardia más cercana.";

    public boolean isConEspecialidad() {
        return especialidad != null;
    }

    // Getters con nombre de JavaBean para las páginas JSF (el EL de Jakarta EE 10 no lee los componentes de un record).

    public String getEspecialidad() {
        return especialidad;
    }

    public String getExplicacion() {
        return explicacion;
    }

    public FuenteDeOrientacion getFuente() {
        return fuente;
    }

    public boolean isEmergencia() {
        return emergencia;
    }

    public String getDetalle() {
        return detalle;
    }

    public String getAviso() {
        return AVISO;
    }
}
