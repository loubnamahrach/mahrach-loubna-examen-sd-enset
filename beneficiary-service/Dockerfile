# Image construite depuis la racine du projet : docker build -f beneficiary-service/Dockerfile .
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY beneficiary-service/target/beneficiary-service.jar app.jar
ENV JAVA_OPTS="-Xms128m -Xmx384m"
EXPOSE 8081
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
