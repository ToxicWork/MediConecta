package ar.edu.mediconecta.negocio.orientacion;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ventana deslizante por usuario: como máximo {@code maximo} consultas al asistente cada {@code ventana}. Acota el
 * gasto y el abuso del modelo (OWASP Top 10 para LLM: LLM10). Vive en memoria: alcanza para un solo servidor, y un
 * reinicio sólo hace que el límite empiece de nuevo.
 */
public class LimiteDeConsultas {

    private final int maximo;
    private final Duration ventana;
    private final Clock reloj;
    private final Map<String, Deque<Instant>> consultas = new ConcurrentHashMap<>();

    public LimiteDeConsultas(int maximo, Duration ventana, Clock reloj) {
        this.maximo = maximo;
        this.ventana = ventana;
        this.reloj = reloj;
    }

    /**
     * Registra una consulta del usuario.
     *
     * @throws DemasiadasConsultasException si ya hizo {@code maximo} consultas dentro de la ventana
     */
    public void registrar(String usuario) {
        Instant ahora = reloj.instant();
        Deque<Instant> suyas = consultas.computeIfAbsent(usuario, u -> new ArrayDeque<>());
        synchronized (suyas) {
            while (!suyas.isEmpty() && !suyas.peekFirst().isAfter(ahora.minus(ventana))) {
                suyas.pollFirst();
            }
            if (suyas.size() >= maximo) {
                throw new DemasiadasConsultasException(Duration.between(ahora, suyas.peekFirst().plus(ventana)));
            }
            suyas.addLast(ahora);
        }
    }
}
