FROM maven:3.9.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 taller && mkdir -p /datos/archivos /wallet && chown -R taller /datos
COPY --from=compilacion /app/target/taller-mecanico-1.0.0.jar app.jar
USER taller
ENV TALLER_ARCHIVOS=/datos/archivos \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
