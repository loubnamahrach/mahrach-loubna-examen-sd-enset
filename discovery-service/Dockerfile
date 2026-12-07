# Image construite depuis la racine du projet : docker build -f discovery-service/Dockerfile .
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY discovery-service/target/discovery-service.jar app.jar
ENV JAVA_OPTS="-Xms128m -Xmx384m"
EXPOSE 8761
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
