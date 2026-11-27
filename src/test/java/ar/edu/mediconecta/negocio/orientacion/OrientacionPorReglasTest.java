package ar.edu.mediconecta.negocio.orientacion;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** El fallback sin IA: palabras clave contra las especialidades que existen en la cartilla. */
class OrientacionPorReglasTest {

    private static final List<String> CARTILLA = List.of("Cardiología", "Clínica médica", "Dermatología", "Traumatología");

    @Test
    void sugiereLaEspecialidadDeLasPalabrasDelMotivo() {
        assertEquals(Optional.of("Traumatología"), OrientacionPorReglas.sugerir("me duele la rodilla al caminar", CARTILLA));
        assertEquals(Optional.of("Cardiología"), OrientacionPorReglas.sugerir("tengo palpitaciones y presión alta", CARTILLA));
        assertEquals(Optional.of("Dermatología"), OrientacionPorReglas.sugerir("me salió un lunar raro", CARTILLA));
    }

    @Test
    void ganaLaEspecialidadConMasCoincidencias() {
        assertEquals(Optional.of("Traumatología"),
                OrientacionPorReglas.sugerir("me duele la espalda y la rodilla, y tengo un grano", CARTILLA));
    }

    @Test
    void sinCoincidenciasVaAClinicaMedica() {
        assertEquals(Optional.of("Clínica médica"), OrientacionPorReglas.sugerir("me siento cansado", CARTILLA));
    }

    @Test
    void nuncaSugiereUnaEspecialidadQueNoEstaEnLaCartilla() {
        assertEquals(Optional.of("Clínica médica"),
                OrientacionPorReglas.sugerir("me duele el oído", List.of("Clínica médica", "Cardiología")));
        assertEquals(Optional.empty(), OrientacionPorReglas.sugerir("me duele el oído", List.of("Cardiología")));
        assertEquals(Optional.empty(), OrientacionPorReglas.sugerir("cualquier cosa", List.of()));
    }

    @Test
    void reconoceMedicinaGeneralComoPuertaDeEntrada() {
        assertEquals(Optional.of("Medicina General"),
                OrientacionPorReglas.sugerir("quiero un chequeo", List.of("Medicina General", "Cardiología")));
    }
}
