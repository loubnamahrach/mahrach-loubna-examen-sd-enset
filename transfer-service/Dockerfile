# Image construite depuis la racine du projet : docker build -f transfer-service/Dockerfile .
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY transfer-service/target/transfer-service.jar app.jar
ENV JAVA_OPTS="-Xms128m -Xmx384m"
EXPOSE 8082
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
