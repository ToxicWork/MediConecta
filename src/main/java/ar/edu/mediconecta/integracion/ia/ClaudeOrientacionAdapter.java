package ar.edu.mediconecta.integracion.ia;

import ar.edu.mediconecta.integracion.ConfiguracionIntegraciones;
import ar.edu.mediconecta.integracion.resiliencia.CircuitBreaker;
import ar.edu.mediconecta.integracion.resiliencia.EstadoCircuito;
import ar.edu.mediconecta.integracion.resiliencia.IntegracionNoDisponibleException;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.JsonSchemaLocalValidation;
import com.anthropic.errors.AnthropicException;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.StructuredMessage;
import com.anthropic.models.messages.StructuredMessageCreateParams;
import com.anthropic.models.messages.StructuredOutputConfig;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

/**
 * Adapter del proveedor de IA: Claude, por el SDK oficial de Anthropic (ADR-0025). Concentra la resiliencia, igual que
 * los adaptadores de la obra social y de la pasarela:
 * <ul>
 *   <li>Timeout de 5 s y sin reintentos del SDK: si el modelo tarda, el negocio usa el fallback por palabras clave.</li>
 *   <li>Circuit Breaker: 3 fallas seguidas abren el circuito 30 s y en ese lapso ni se llama al proveedor.</li>
 *   <li>Salida estructurada: el SDK pide un JSON con la forma de {@link RespuestaDelModelo}.</li>
 * </ul>
 * Sin {@code ANTHROPIC_API_KEY} en el entorno del servidor habla con el simulador de {@code externos.war} (mismo
 * contrato que la API de Anthropic), que es lo que usan el pipeline y las pruebas. Al modelo nunca le llega un dato
 * que identifique al paciente: el negocio sanea el motivo antes.
 */
@ApplicationScoped
public class ClaudeOrientacionAdapter implements OrientacionGateway {

    static final Duration TIMEOUT = Duration.ofSeconds(5);
    static final long MAXIMO_DE_TOKENS = 2048;

    private static final Logger LOG = Logger.getLogger(ClaudeOrientacionAdapter.class.getName());

    @Inject
    private ConfiguracionIntegraciones config;

    private final CircuitBreaker circuito = new CircuitBreaker("Asistente de IA", 3, Duration.ofSeconds(30));
    private AnthropicClient cliente;

    @PostConstruct
    void iniciar() {
        cliente = AnthropicOkHttpClient.builder()
                .apiKey(config.claveIa())
                .baseUrl(config.urlIa())
                .timeout(TIMEOUT)
                .maxRetries(0)
                .build();
        LOG.info(() -> "Asistente de IA: modelo " + config.modeloIa() + " en "
                + (config.iaConProveedorReal() ? "la API de Anthropic" : "el simulador (" + config.urlIa() + ")"));
    }

    @PreDestroy
    void cerrar() {
        cliente.close();
    }

    @Override
    public RespuestaDelModelo orientar(String motivo, List<String> especialidades) {
        StructuredMessageCreateParams<RespuestaDelModelo> pedido = MessageCreateParams.builder()
                .model(config.modeloIa())
                .maxTokens(MAXIMO_DE_TOKENS)
                .system(PromptDeOrientacion.SISTEMA)
                .outputConfig(StructuredOutputConfig.<RespuestaDelModelo>builder()
                        .format(RespuestaDelModelo.class, JsonSchemaLocalValidation.YES)
                        .effort(OutputConfig.Effort.LOW)
                        .build())
                .addUserMessage(PromptDeOrientacion.mensajeDelUsuario(motivo, especialidades))
                .build();
        StructuredMessage<RespuestaDelModelo> respuesta = circuito.ejecutar(() -> llamar(pedido));
        if (respuesta.stopReason().filter(StopReason.REFUSAL::equals).isPresent()) {
            LOG.info("El modelo declinó el pedido: se usa el fallback.");
            return null;
        }
        return respuesta.content().stream()
                .flatMap(bloque -> bloque.text().stream())
                .map(texto -> texto.text())
                .findFirst()
                .orElse(null);
    }

    private StructuredMessage<RespuestaDelModelo> llamar(StructuredMessageCreateParams<RespuestaDelModelo> pedido) {
        try {
            return cliente.messages().create(pedido);
        } catch (AnthropicException falla) {
            // Timeout, conexión, 429, 5xx o una respuesta que no tiene la forma pedida: para el negocio es lo mismo,
            // el proveedor no está disponible y corresponde el fallback. Ni el motivo ni la respuesta van al log.
            throw new IntegracionNoDisponibleException("El asistente de IA no respondió: "
                    + falla.getClass().getSimpleName(), false, falla);
        }
    }

    @Override
    public EstadoCircuito estadoCircuito() {
        return circuito.instantanea();
    }
}
