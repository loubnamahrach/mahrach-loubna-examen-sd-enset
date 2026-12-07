# Image construite depuis la racine du projet : docker build -f config-service/Dockerfile .
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY config-service/target/config-service.jar app.jar
COPY config-repo /config-repo
ENV CONFIG_REPO=file:/config-repo/
ENV JAVA_OPTS="-Xms128m -Xmx384m"
EXPOSE 8888
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
