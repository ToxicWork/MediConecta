@echo off
REM Levanta WildFly con la app MediConecta ya desplegada (deployments/mediconecta.war).
REM Usa el perfil standalone-full.xml: es el que trae el broker ActiveMQ Artemis (mensajeria JMS).
REM Requiere JAVA_HOME configurado (ya seteado como variable de usuario en esta PC).
REM Memoria: 1 GB de heap (el SDK de Anthropic de la orientacion con IA pesa unos 40 MB). Se respeta si ya esta definida.
if not defined JBOSS_JAVA_SIZING set "JBOSS_JAVA_SIZING=-Xms256M -Xmx1024M -XX:MetaspaceSize=96M -XX:MaxMetaspaceSize=512M"
call "%WILDFLY_HOME%\bin\standalone.bat" -c standalone-full.xml
