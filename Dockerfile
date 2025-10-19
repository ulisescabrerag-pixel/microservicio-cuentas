# Dockerfile para el microservicio

# Etapa 1: Construcción
FROM maven:3.9.5-eclipse-temurin-17 AS build

WORKDIR /app

# Copiar archivos de configuración de Maven
COPY pom.xml .

# Descargar dependencias
RUN mvn dependency:go-offline -B

# Copiar código fuente
COPY src ./src

# Compilar y empaquetar la aplicación
RUN mvn clean package -DskipTests

# Etapa 2: Ejecución
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copiar el JAR desde la etapa de construcción
COPY --from=build /app/target/microservicio-cuentas.jar app.jar

# Exponer el puerto
EXPOSE 8080

# Variables de entorno por defecto
ENV SPRING_DATASOURCE_URL=jdbc:oracle:thin:@oracle-db:1521:XE
ENV SPRING_DATASOURCE_USERNAME=system
ENV SPRING_DATASOURCE_PASSWORD=oracle

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]