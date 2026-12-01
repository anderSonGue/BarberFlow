# Etapa 1: Compilación y empaquetado con Maven y JDK 21
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Etapa 2: Imagen ligera de ejecución (JRE 21) con usuario no-root
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S barberflow && adduser -S barberflow -G barberflow \
    && apk add --no-cache curl

COPY --from=build /app/target/*.jar app.jar
RUN chown barberflow:barberflow app.jar

USER barberflow

EXPOSE 4000

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:4000/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
