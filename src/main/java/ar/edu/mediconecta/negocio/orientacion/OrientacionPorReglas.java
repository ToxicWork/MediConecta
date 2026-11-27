package ar.edu.mediconecta.negocio.orientacion;

import java.util.List;
import java.util.Optional;

/**
 * El fallback del asistente: sugiere la especialidad por palabras clave, sin IA. Se usa cuando el modelo no responde a
 * tiempo, está caído o devuelve algo que no pasa las validaciones. Sólo sugiere especialidades que existen en la
 * cartilla; si ninguna regla aplica, Clínica médica (o Medicina general), que es la puerta de entrada.
 */
public final class OrientacionPorReglas {

    /** Cómo se reconoce cada especialidad en la cartilla (raíz del nombre) y las palabras del motivo que la sugieren. */
    private record Regla(List<String> raicesDeLaEspecialidad, List<String> palabras) {
    }

    private static final List<Regla> REGLAS = List.of(
            new Regla(List.of("cardio"), List.of("corazon", "palpitacion", "taquicardia", "presion alta", "hipertension",
                    "pecho")),
            new Regla(List.of("dermato"), List.of("piel", "grano", "acne", "mancha", "lunar", "picazon", "sarpullido",
                    "ronchas", "eccema")),
            new Regla(List.of("pediatr"), List.of("mi hijo", "mi hija", "bebe", "nene", "nena", "nino", "nina")),
            new Regla(List.of("trauma"), List.of("hueso", "fractura", "esguince", "rodilla", "espalda", "columna",
                    "tobillo", "hombro", "golpe", "cintura", "muneca")),
            new Regla(List.of("gineco", "obstetr"), List.of("embaraz", "menstrua", "periodo", "ovario", "utero",
                    "mamas", "anticoncep")),
            new Regla(List.of("oftalmo"), List.of("ojo", "vista", "vision", "anteojos")),
            new Regla(List.of("otorrino"), List.of("oido", "garganta", "nariz", "sinusitis", "amigdal")),
            new Regla(List.of("psiquiat", "psicolog"), List.of("ansiedad", "angustia", "depresion", "estres", "panico",
                    "no puedo dormir", "insomnio")),
            new Regla(List.of("odonto"), List.of("diente", "muela", "encia")),
            new Regla(List.of("gastro"), List.of("estomago", "diarrea", "acidez", "digestion", "vomit", "nauseas")),
            new Regla(List.of("neuro"), List.of("cabeza", "migrana", "mareo", "hormigueo")),
            new Regla(List.of("endocrino"), List.of("tiroides", "diabetes", "azucar en sangre")));

    private static final List<String> PUERTA_DE_ENTRADA = List.of("clinica", "medicina general", "medico de familia");

    private OrientacionPorReglas() {
    }

    /** La especialidad de la cartilla que mejor coincide con el motivo, o la de clínica médica si ninguna coincide. */
    public static Optional<String> sugerir(String motivo, List<String> especialidades) {
        String texto = SaneadorDeMotivo.normalizar(motivo);
        String mejor = null;
        long mejorPuntaje = 0;
        for (Regla regla : REGLAS) {
            Optional<String> enCartilla = buscar(especialidades, regla.raicesDeLaEspecialidad());
            long puntaje = regla.palabras().stream().filter(texto::contains).count();
            if (enCartilla.isPresent() && puntaje > mejorPuntaje) {
                mejor = enCartilla.get();
                mejorPuntaje = puntaje;
            }
        }
        return mejor != null ? Optional.of(mejor) : buscar(especialidades, PUERTA_DE_ENTRADA);
    }

    private static Optional<String> buscar(List<String> especialidades, List<String> raices) {
        return especialidades.stream()
                .filter(e -> raices.stream().anyMatch(SaneadorDeMotivo.normalizar(e)::contains))
                .findFirst();
    }
}
