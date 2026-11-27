# ADR-0025: Orientación con IA a través de un gateway propio

- **Estado:** aceptado (27/11/2026)
- **Fecha:** 27/11/2026
- **Patrón:** Adapter/Gateway (como los otros sistemas externos, ADR-0007), Circuit Breaker propio (ADR-0008),
  Fallback y Rate Limiting por usuario
- **Resuelve:** la funcionalidad de IA que pide la cátedra para el 3er checkpoint («funcionando a través de su gateway») y
  su testing (criterios de testing, 8.3). Historia de usuario HU-11.

## Contexto

El paciente que no sabe a qué especialista ir termina eligiendo al azar o sacando un turno con clínica médica para que
lo deriven. Un modelo de lenguaje puede sugerir la especialidad a partir de lo que el paciente cuenta. También trae
riesgos propios (OWASP Top 10 para aplicaciones con LLM):

- **Inyección de prompt directa (LLM01):** el paciente le pide al modelo que ignore sus reglas.
- **Inyección indirecta (LLM01):** datos del sistema que llegan al modelo con instrucciones adentro, como el nombre de
  una especialidad cargado a mano por un administrativo.
- **Fuga de datos sensibles (LLM02, Ley 25.326):** el motivo de consulta es un dato de salud.
- **Salida sin validar (LLM05):** una especialidad inventada, un enlace o HTML.
- **Revelar el prompt de sistema (LLM07).**
- **Consumo sin límite (LLM10).**
- **Pedidos peligrosos para el dominio:** un diagnóstico, un remedio, una dosis.
- **El proveedor caído o lento.**

## Decisión

- **Qué hace:** sugiere una especialidad, sólo de las que hay en la cartilla, con una oración de explicación. No
  diagnostica. Está en la Agenda del paciente y en `POST /api/v1/orientacion`, sólo para pacientes.
- **Gateway** (`integracion/ia`): `OrientacionGateway` es el puerto y `ClaudeOrientacionAdapter` el adaptador. El
  adaptador:
  - usa el SDK oficial de Anthropic (`claude-opus-5-5`, esfuerzo bajo) con salida estructurada (`RespuestaDelModelo`);
  - corta a los 5 s y no deja que el SDK reintente;
  - pasa por un Circuit Breaker propio: 3 fallas seguidas lo abren 30 s.
- **Clave y proveedor:** la clave sale sólo de la variable de entorno `ANTHROPIC_API_KEY` del servidor. Sin ella, el
  adaptador habla con el simulador de `externos.war` (`/externos/api/ia/v1/messages`), que imita la API de Anthropic. Lo
  usan el pipeline y las pruebas, y la consola lo pone en línea, lento, caído o «malicioso».
- **Prompt** (`PromptDeOrientacion`): las reglas van en el mensaje de sistema. El motivo y la lista de especialidades van
  en el mensaje del usuario, marcados como datos. El mensaje de sistema lleva una marca interna que nunca debe aparecer
  en una respuesta.
- **Antes de llamar al modelo** (`SaneadorDeMotivo`, `Orientador`):
  - se sacan emails, DNI y teléfonos del motivo, y los caracteres que cerrarían la marca `<motivo>`;
  - el motivo tiene un máximo de 500 caracteres;
  - sólo pasan los nombres de especialidad hechos de letras y espacios.
- **Después de llamar al modelo:** la respuesta se descarta si la especialidad no es de la cartilla o si trae la marca
  interna. La explicación se muestra sólo si es corta y no tiene enlaces, HTML ni datos personales. Si no, se usa un
  texto fijo.
- **Fallback** (`OrientacionPorReglas`): por palabras clave, entre las especialidades de la cartilla. Se usa si el
  proveedor no responde a tiempo o si su respuesta no pasa los controles. El paciente siempre recibe una sugerencia y ve
  de dónde salió: de la IA o de las palabras clave.
- **Emergencias:** las señales de alarma (dolor de pecho, falta de aire, pérdida de conocimiento, ideas de suicidio) se
  detectan sin IA. El aviso de llamar al 107 sale siempre, responda lo que responda el modelo.
- **Límite:** 10 consultas cada 10 minutos por paciente. Pasado el límite, la API responde 429 `demasiadas_consultas`
  con `Retry-After`.
- **Privacidad:** el motivo no se guarda ni se escribe en el log. El log sólo dice de qué fuente salió la sugerencia y
  cuánto tardó.

## Alternativas descartadas

- **Mostrar la respuesta del modelo tal cual:** cualquier inyección o alucinación llegaría al paciente.
- **Un resumen de la historia clínica con IA para el profesional:** obligaba a mandarle datos clínicos identificables al
  proveedor.
- **Sin fallback, con un mensaje de error:** el paciente se quedaba sin sugerencia cada vez que el proveedor tardara.

## Consecuencias

- **A favor:**
  - Ningún texto del modelo llega al paciente sin validar.
  - Con el proveedor caído, lento o comprometido, la funcionalidad sigue respondiendo (con el fallback) en menos de 6 s.
  - El pipeline la prueba sin clave real.
- **En contra:**
  - El WAR suma unos 40 MB por el SDK. WildFly necesita 1 GB de heap (scripts de `wildfly/` y el pipeline).
  - WildFly apagaba JSON-B al ver las anotaciones de Jackson del SDK: `web.xml` lo deja explícito.
  - Para la demo con el modelo real, alguien tiene que cargar `ANTHROPIC_API_KEY` en la máquina. Sin ella, la demo usa
    el simulador.
  - Las sugerencias por palabras clave son más pobres que las del modelo.
- **Pruebas:**
  - Unitarias: `OrientadorTest`, `SaneadorDeMotivoTest`, `OrientacionPorReglasTest`, `LimiteDeConsultasTest`,
    `ServicioDeOrientacionTest`, `PromptDeOrientacionTest` y `MapeadorOrientacionTest`.
  - De punta a punta: `pruebas/prueba_ia.py`, con 22 verificaciones (acceso, camino feliz, fuera de dominio, pedidos
    peligrosos, emergencia, inyección directa, modelo comprometido, proveedor caído y lento, pantalla y límite).
  - De contrato: el endpoint está en `prueba_contrato_api.py` y en `ApiRestAssuredIT`.
