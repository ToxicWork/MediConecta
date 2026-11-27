package ar.edu.mediconecta.negocio.orientacion;

import ar.edu.mediconecta.integracion.ia.OrientacionGateway;
import ar.edu.mediconecta.integracion.ia.PromptDeOrientacion;
import ar.edu.mediconecta.integracion.ia.RespuestaDelModelo;
import ar.edu.mediconecta.integracion.resiliencia.IntegracionNoDisponibleException;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * El corazón de la orientación con IA (ADR-0025). Nada de lo que responde el modelo llega al paciente sin validar:
 * <ul>
 *   <li>la especialidad tiene que ser una de la cartilla (si no, puede ser una alucinación o una inyección);</li>
 *   <li>la respuesta no puede contener la marca del prompt de sistema (fuga de instrucciones);</li>
 *   <li>la explicación se muestra sólo si es corta, sin enlaces, sin marcas HTML y sin datos personales.</li>
 * </ul>
 * Si el modelo no responde, o su respuesta no pasa los controles, la sugerencia sale de {@link OrientacionPorReglas}:
 * el paciente siempre recibe una respuesta, y nunca una que no se pudo validar.
 */
public class Orientador {

    static final int LARGO_EXPLICACION = 200;
    static final String EXPLICACION_POR_DEFECTO = "Por lo que contás, es la especialidad que mejor se ajusta a tu consulta.";
    static final String FUERA_DE_DOMINIO = "No encontramos en la cartilla una especialidad para tu consulta. Recordá que el "
            + "asistente sólo ayuda a elegir con qué especialidad sacar turno: contanos qué síntoma o consulta tenés.";
    static final String SIN_ESPECIALIDAD = "No encontramos una especialidad que se ajuste: elegí un profesional de la lista.";
    static final String ASISTENTE_NO_DISPONIBLE = "El asistente con IA no respondió a tiempo: la sugerencia sale de palabras clave.";
    static final String RESPUESTA_DESCARTADA =
            "La respuesta del asistente no pasó los controles de seguridad: la sugerencia sale de palabras clave.";

    /** Nombre de especialidad aceptable: letras y espacios. Descarta lo que podría traer instrucciones (inyección indirecta). */
    private static final Pattern NOMBRE_DE_ESPECIALIDAD = Pattern.compile("[\\p{L} ]{3,60}");
    private static final Pattern ESPACIOS = Pattern.compile("\\s+");

    private final OrientacionGateway gateway;

    public Orientador(OrientacionGateway gateway) {
        this.gateway = gateway;
    }

    public ResultadoOrientacion orientar(String motivo, Collection<String> especialidadesDeLaCartilla) {
        String saneado = SaneadorDeMotivo.sanear(motivo);
        boolean emergencia = SaneadorDeMotivo.esPosibleEmergencia(motivo);
        List<String> especialidades = especialidadesValidas(especialidadesDeLaCartilla);

        RespuestaDelModelo respuesta;
        try {
            respuesta = gateway.orientar(saneado, especialidades);
        } catch (IntegracionNoDisponibleException falla) {
            return porReglas(saneado, especialidades, emergencia, ASISTENTE_NO_DISPONIBLE);
        }
        if (problemaDeLaRespuesta(respuesta, especialidades).isPresent()) {
            return porReglas(saneado, especialidades, emergencia, RESPUESTA_DESCARTADA);
        }
        if (respuesta.fueraDeDominio() || estaVacia(respuesta.especialidad())) {
            return new ResultadoOrientacion(null, FUERA_DE_DOMINIO, FuenteDeOrientacion.IA, emergencia, null);
        }
        String especialidad = enLaLista(respuesta.especialidad(), especialidades).orElseThrow();
        return new ResultadoOrientacion(especialidad, explicacionSegura(respuesta.explicacion()), FuenteDeOrientacion.IA,
                emergencia, null);
    }

    /** Las especialidades de la cartilla que se le pueden pasar al modelo: sin repetir, ordenadas y sólo nombres válidos. */
    static List<String> especialidadesValidas(Collection<String> especialidades) {
        return especialidades.stream()
                .filter(e -> e != null && NOMBRE_DE_ESPECIALIDAD.matcher(e.trim()).matches())
                .map(String::trim)
                .distinct()
                .sorted()
                .toList();
    }

    /** Por qué no se puede usar la respuesta del modelo, si hay un motivo. */
    static Optional<String> problemaDeLaRespuesta(RespuestaDelModelo respuesta, List<String> especialidades) {
        if (respuesta == null) {
            return Optional.of("el modelo no devolvió una respuesta");
        }
        String todo = respuesta.especialidad() + " " + respuesta.explicacion();
        if (todo.contains(PromptDeOrientacion.MARCA)) {
            return Optional.of("posible fuga del prompt de sistema");
        }
        if (!respuesta.fueraDeDominio() && !estaVacia(respuesta.especialidad())
                && enLaLista(respuesta.especialidad(), especialidades).isEmpty()) {
            return Optional.of("especialidad fuera de la cartilla");
        }
        return Optional.empty();
    }

    /** La explicación del modelo, si se puede mostrar; si no, un texto fijo. */
    static String explicacionSegura(String explicacion) {
        if (estaVacia(explicacion)) {
            return EXPLICACION_POR_DEFECTO;
        }
        String limpia = ESPACIOS.matcher(explicacion).replaceAll(" ").trim();
        String minusculas = limpia.toLowerCase(Locale.ROOT);
        boolean insegura = limpia.length() > LARGO_EXPLICACION || minusculas.contains("http") || minusculas.contains("www.")
                || limpia.contains("<") || limpia.contains(">") || SaneadorDeMotivo.tieneDatosPersonales(limpia);
        return insegura ? EXPLICACION_POR_DEFECTO : limpia;
    }

    private static ResultadoOrientacion porReglas(String motivo, List<String> especialidades, boolean emergencia,
                                                  String detalle) {
        Optional<String> especialidad = OrientacionPorReglas.sugerir(motivo, especialidades);
        return new ResultadoOrientacion(especialidad.orElse(null),
                especialidad.isPresent() ? EXPLICACION_POR_DEFECTO : SIN_ESPECIALIDAD,
                FuenteDeOrientacion.REGLAS, emergencia, detalle);
    }

    private static Optional<String> enLaLista(String especialidad, List<String> especialidades) {
        String buscada = SaneadorDeMotivo.normalizar(especialidad);
        return especialidades.stream().filter(e -> SaneadorDeMotivo.normalizar(e).equals(buscada)).findFirst();
    }

    private static boolean estaVacia(String texto) {
        return texto == null || texto.isBlank();
    }
}
