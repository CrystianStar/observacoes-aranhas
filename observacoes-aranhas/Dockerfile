# Usa Java 21 para executar a aplicação.
FROM eclipse-temurin:21-jre

# Define a pasta de trabalho dentro do container.
WORKDIR /app

# Copia o JAR que você acabou de testar.
COPY target/observacoes-aranhas-0.0.1-SNAPSHOT.jar app.jar

# Documenta a porta usada pela API.
EXPOSE 8080

# Inicia a aplicação quando o container sobe.
ENTRYPOINT ["java", "-jar", "app.jar"]