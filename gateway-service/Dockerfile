# Image construite depuis la racine du projet : docker build -f gateway-service/Dockerfile .
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY gateway-service/target/gateway-service.jar app.jar
ENV JAVA_OPTS="-Xms128m -Xmx384m"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
