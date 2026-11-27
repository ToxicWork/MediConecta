#!/usr/bin/env bash
# Levanta WildFly con la app MediConecta ya desplegada (deployments/mediconecta.war).
# Uso: ./wildfly/iniciar-servidor.sh
# Usa el perfil standalone-full.xml: es el que trae el broker ActiveMQ Artemis (mensajería JMS).
set -euo pipefail

export JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home}"
WILDFLY_HOME="${WILDFLY_HOME:-$HOME/Downloads/wildfly-41.0.1.Final}"

if [ ! -x "$WILDFLY_HOME/bin/standalone.sh" ]; then
  echo "No encuentro WildFly en $WILDFLY_HOME. Seteá WILDFLY_HOME." >&2
  exit 1
fi

# Memoria: 1 GB de heap (el SDK de Anthropic de la orientación con IA pesa unos 40 MB). Se respeta si ya está definida.
export JBOSS_JAVA_SIZING="${JBOSS_JAVA_SIZING:--Xms256m -Xmx1024m -XX:MetaspaceSize=96M -XX:MaxMetaspaceSize=512m}"

echo "JAVA_HOME=$JAVA_HOME"
echo "WILDFLY_HOME=$WILDFLY_HOME"
echo "App: http://localhost:8080/mediconecta/login.xhtml"
exec "$WILDFLY_HOME/bin/standalone.sh" -c standalone-full.xml
