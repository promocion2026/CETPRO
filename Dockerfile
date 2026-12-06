# Etapa 1: compila el WAR con Maven (el estudiante no necesita tener Maven instalado)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

# Etapa 2: Tomcat 10.1 (requerido por jakarta.* / Servlet 6.0 declarado en web.xml)
FROM tomcat:10.1-jdk21-temurin
RUN rm -rf /usr/local/tomcat/webapps/ROOT && \
    sed -i 's/maxParameterCount="1000"/maxParameterCount="1000" maxPartCount="200" compression="on" compressibleMimeType="text\/html,text\/xml,text\/plain,text\/css,text\/javascript,application\/javascript,application\/json"/' /usr/local/tomcat/conf/server.xml
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
