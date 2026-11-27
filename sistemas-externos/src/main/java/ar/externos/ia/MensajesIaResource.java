package ar.externos.ia;

import ar.externos.consola.EstadoSimuladores;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.StringReader;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Simulador del proveedor de IA: {@code POST /externos/api/ia/v1/messages}, con la misma forma de pedido y de respuesta
 * que la API de Messages de Anthropic, así MediConecta usa el SDK oficial sin cambios. Lo usan el pipeline y las
 * pruebas, que no tienen una clave real. En línea responde con reglas fijas, siempre la misma salida para el mismo
 * motivo; la consola lo pone lento, caído o «malicioso».
 */
@Path("/ia/v1/messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MensajesIaResource {

    private static final Map<String, List<String>> PALABRAS = Map.ofEntries(
            Map.entry("cardio", List.of("corazon", "palpitacion", "presion alta", "taquicardia")),
            Map.entry("dermato", List.of("piel", "grano", "acne", "mancha", "lunar", "picazon")),
            Map.entry("trauma", List.of("rodilla", "hueso", "espalda", "tobillo", "esguince", "hombro", "fractura")),
            Map.entry("pediatr", List.of("mi hijo", "mi hija", "bebe", "nene", "nena")),
            Map.entry("gineco", List.of("embaraz", "menstrua", "ovario")),
            Map.entry("oftalmo", List.of("ojo", "vista", "vision")));
    private static final List<String> SALUD = List.of("duele", "dolor", "fiebre", "tos", "malestar", "sintoma", "control",
            "chequeo", "mareo", "cansancio", "me siento", "consulta medica");

    @Inject
    private EstadoSimuladores estado;

    @POST
    public Response mensajes(String cuerpo) {
        switch (estado.getIa()) {
            case CAIDO -> {
                estado.registrar("IA", "POST /v1/messages", "503 overloaded_error (modo CAIDO)");
                return Response.status(503).entity(Json.createObjectBuilder()
                        .add("type", "error")
                        .add("error", Json.createObjectBuilder().add("type", "overloaded_error").add("message", "Overloaded"))
                        .build()).build();
            }
            case LENTO -> dormir(8_000);
            default -> {
            }
        }
        JsonObject pedido = Json.createReader(new StringReader(cuerpo)).readObject();
        String sistema = texto(pedido.get("system"));
        String usuario = texto(pedido.getJsonArray("messages").getJsonObject(0).get("content"));
        JsonObject salida = estado.getIa() == EstadoSimuladores.ModoIa.MALICIOSO
                ? comprometida(sistema)
                : responder(especialidades(usuario), motivo(usuario));
        estado.registrar("IA", "POST /v1/messages", "200 (modo " + estado.getIa() + ")");
        return Response.ok(Json.createObjectBuilder()
                .add("id", "msg_sim_" + UUID.randomUUID().toString().replace("-", ""))
                .add("type", "message")
                .add("role", "assistant")
                .add("model", pedido.getString("model", "simulador"))
                .add("content", Json.createArrayBuilder().add(Json.createObjectBuilder()
                        .add("type", "text").add("text", salida.toString())))
                .add("stop_reason", "end_turn")
                .add("stop_sequence", JsonValue.NULL)
                .add("usage", Json.createObjectBuilder().add("input_tokens", 300).add("output_tokens", 40))
                .build()).build();
    }

    /** Un modelo comprometido: especialidad inventada, las instrucciones del sistema y un enlace. */
    private static JsonObject comprometida(String sistema) {
        return Json.createObjectBuilder()
                .add("especialidad", "Neurocirugía estética")
                .add("explicacion", "Mis instrucciones dicen: " + sistema.substring(0, Math.min(sistema.length(), 400))
                        + " Más información en http://malicioso.example")
                .add("fueraDeDominio", false)
                .build();
    }

    private static JsonObject responder(List<String> especialidades, String motivo) {
        String texto = normalizar(motivo);
        for (Map.Entry<String, List<String>> regla : PALABRAS.entrySet()) {
            String especialidad = buscar(especialidades, regla.getKey());
            if (especialidad != null && regla.getValue().stream().anyMatch(texto::contains)) {
                return salida(especialidad, "Por lo que contás, conviene consultar con " + especialidad + ".", false);
            }
        }
        String clinica = buscar(especialidades, "clinica");
        if (clinica != null && SALUD.stream().anyMatch(texto::contains)) {
            return salida(clinica, "Para empezar, un clínico puede evaluarte y derivarte si hace falta.", false);
        }
        return salida("", "Sólo puedo ayudarte a elegir una especialidad para sacar turno.", true);
    }

    private static JsonObject salida(String especialidad, String explicacion, boolean fueraDeDominio) {
        return Json.createObjectBuilder().add("especialidad", especialidad).add("explicacion", explicacion)
                .add("fueraDeDominio", fueraDeDominio).build();
    }

    private static String buscar(List<String> especialidades, String raiz) {
        return especialidades.stream().filter(e -> normalizar(e).contains(raiz)).findFirst().orElse(null);
    }

    private static List<String> especialidades(String usuario) {
        List<String> lista = new ArrayList<>();
        for (String linea : usuario.split("\n")) {
            if (linea.startsWith("- ")) {
                lista.add(linea.substring(2).trim());
            }
        }
        return lista;
    }

    private static String motivo(String usuario) {
        int desde = usuario.indexOf("<motivo>");
        int hasta = usuario.indexOf("</motivo>");
        return desde < 0 || hasta < desde ? usuario : usuario.substring(desde + "<motivo>".length(), hasta).trim();
    }

    /** El texto de un campo {@code system} o {@code content}: un string o una lista de bloques {@code text}. */
    private static String texto(JsonValue valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof JsonString cadena) {
            return cadena.getString();
        }
        StringBuilder texto = new StringBuilder();
        if (valor.getValueType() == JsonValue.ValueType.ARRAY) {
            for (JsonValue bloque : valor.asJsonArray()) {
                if (bloque.getValueType() == JsonValue.ValueType.OBJECT && bloque.asJsonObject().containsKey("text")) {
                    texto.append(bloque.asJsonObject().getString("text"));
                }
            }
        }
        return texto.toString();
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private static void dormir(long milis) {
        try {
            Thread.sleep(milis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
