# Use a imagem base oficial do OpenJDK 17 para Java
FROM openjdk:17-jdk-slim

# Define o diretório de trabalho dentro do container
WORKDIR /app

# Copia o arquivo JAR da sua aplicação para o container
# Certifique-se de que o nome do JAR corresponde ao gerado pelo Maven (geralmente target/*.jar)
# Substitua 'safeid-0.0.1-SNAPSHOT.jar' pelo nome real do seu JAR se for diferente
COPY target/safeid-0.0.1-SNAPSHOT.jar app.jar

# Expõe a porta em que a aplicação Spring Boot será executada
EXPOSE 8080

# Comando para executar a aplicação Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]
