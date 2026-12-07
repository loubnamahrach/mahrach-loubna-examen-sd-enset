# Image construite depuis la racine du projet : docker build -f chat-bot-service/Dockerfile .
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY chat-bot-service/target/chat-bot-service.jar app.jar
ENV JAVA_OPTS="-Xms128m -Xmx384m"
EXPOSE 8083
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
