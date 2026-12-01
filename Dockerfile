# Imagen para desplegar la API en Render.
# Etapa 1: compila el proyecto con Maven y Java 21 -> genera el .jar
FROM maven:3.9-eclipse-temurin-21 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
# -DskipTests: la prueba contextLoads necesita la base de datos, que no existe durante la compilación
RUN mvn -q -DskipTests package

# Etapa 2: imagen liviana solo con Java para ejecutar el .jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=compilacion /app/target/*.jar app.jar
# Render gratis tiene 512 MB de RAM: se limita la memoria de Java para que no se caiga
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
