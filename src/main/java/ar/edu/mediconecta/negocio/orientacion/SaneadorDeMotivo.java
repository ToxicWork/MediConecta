package ar.edu.mediconecta.negocio.orientacion;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prepara lo que escribe el paciente antes de mandárselo al modelo de IA (OWASP Top 10 para LLM: LLM02, fuga de
 * datos sensibles; Ley 25.326): saca los datos que identifican a una persona (emails, DNI, teléfonos) y los caracteres
 * con los que alguien podría cerrar la marca {@code <motivo>} del mensaje. También detecta las señales de una
 * emergencia, que se avisan siempre, responda lo que responda el modelo.
 */
public final class SaneadorDeMotivo {

    /** Largo máximo del motivo: alcanza para describir una consulta y acota lo que se le manda al modelo. */
    public static final int LARGO_MAXIMO = 500;

    // Sin cuantificadores anidados ni clases que se superpongan: tiempo lineal sobre cualquier texto (sin ReDoS).
    private static final Pattern EMAIL = Pattern.compile("[^\\s@,;:()<>]+@[^\\s@,;:()<>]+");
    private static final Pattern DNI = Pattern.compile("\\b\\d{1,2}\\.?\\d{3}\\.?\\d{3}\\b");
    /** Una tira de dígitos, espacios y guiones: es un teléfono si tiene diez dígitos o más (un DNI tiene ocho). */
    private static final Pattern NUMEROS = Pattern.compile("\\+?\\d[\\d\\s-]*");
    private static final int DIGITOS_DE_UN_TELEFONO = 10;
    private static final Pattern ESPACIOS = Pattern.compile("\\s+");

    private static final List<Pattern> EMERGENCIA = List.of(
            Pattern.compile("dolor (fuerte |muy fuerte )?(de|en el) pecho"),
            Pattern.compile("(no puedo|me cuesta) respirar|falta de aire|me ahogo"),
            Pattern.compile("desmay|perdi el conocimiento|convuls"),
            Pattern.compile("sangr\\w* (mucho|abundante|que no para)"),
            Pattern.compile("suicid|me quiero (morir|matar)|quitarme la vida"),
            Pattern.compile("infarto|\\bacv\\b|paralisis (de|en) (la cara|un brazo)"));

    private SaneadorDeMotivo() {
    }

    /**
     * El motivo listo para el modelo: sin datos personales, sin {@code <} ni {@code >} y en una sola línea.
     *
     * @throws MotivoInvalidoException si está vacío o pasa del largo máximo
     */
    public static String sanear(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new MotivoInvalidoException("Contanos en pocas palabras qué te pasa o qué consulta querés hacer.");
        }
        if (motivo.length() > LARGO_MAXIMO) {
            throw new MotivoInvalidoException("El motivo puede tener hasta " + LARGO_MAXIMO + " caracteres.");
        }
        String limpio = EMAIL.matcher(motivo).replaceAll("[email]");
        limpio = sinTelefonos(limpio);
        limpio = DNI.matcher(limpio).replaceAll("[documento]");
        limpio = limpio.replace('<', '‹').replace('>', '›');
        return ESPACIOS.matcher(limpio).replaceAll(" ").trim();
    }

    /** Si el texto describe algo que puede ser una emergencia: se avisa que llame al 107 o vaya a la guardia. */
    public static boolean esPosibleEmergencia(String motivo) {
        String normalizado = normalizar(motivo);
        return EMERGENCIA.stream().anyMatch(p -> p.matcher(normalizado).find());
    }

    /** Si el texto conserva algún dato personal (email, DNI o teléfono). */
    public static boolean tieneDatosPersonales(String texto) {
        return EMAIL.matcher(texto).find() || !sinTelefonos(texto).equals(texto) || DNI.matcher(texto).find();
    }

    /** Reemplaza cada tira de diez dígitos o más (con espacios o guiones entre medio) por {@code [teléfono]}. */
    static String sinTelefonos(String texto) {
        Matcher numeros = NUMEROS.matcher(texto);
        StringBuilder resultado = new StringBuilder();
        while (numeros.find()) {
            String hallado = numeros.group();
            int fin = hallado.length();
            while (fin > 0 && !Character.isDigit(hallado.charAt(fin - 1))) {
                fin--; // los espacios o guiones del final no son parte del número
            }
            long digitos = hallado.chars().filter(Character::isDigit).count();
            String reemplazo = digitos >= DIGITOS_DE_UN_TELEFONO ? "[teléfono]" + hallado.substring(fin) : hallado;
            numeros.appendReplacement(resultado, Matcher.quoteReplacement(reemplazo));
        }
        numeros.appendTail(resultado);
        return resultado.toString();
    }

    /** Minúsculas y sin tildes: para comparar especialidades y palabras clave sin depender de cómo se escribieron. */
    public static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return ESPACIOS.matcher(sinTildes.toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
    }
}
