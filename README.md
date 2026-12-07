# Examen Systèmes Distribués - Gestion des bénéficiaires et des virements

Réalisé par : Loubna MAHRACH - SDIA - ENSET Mohammedia

Ce projet est une application bancaire qui permet de gérer des bénéficiaires et des virements.
Elle est faite en micro-services avec Spring Boot, et utilise CQRS et Event Sourcing avec Axon.

## Les services

- config-service (8888) : la configuration centralisée
- discovery-service (8761) : Eureka
- gateway-service (8080) : la passerelle
- beneficiary-service (8081) : les bénéficiaires
- transfer-service (8082) : les virements
- chat-bot-service (8083) : l'assistant qui utilise les serveurs MCP des deux services
- frontend (3000) : l'interface en React

Il y a aussi Axon Server (8024) et PostgreSQL.

## Technologies

Java 21, Spring Boot, Spring Cloud, Axon Framework, Spring AI (MCP et OpenAI), React, Docker.

## Lancer le projet

Il faut avoir Java 21, Maven et Docker Desktop.

```
mvn clean package -DskipTests
set OPENAI_API_KEY=ma-cle
docker compose up -d --build
```


Ensuite :

- Application : http://localhost:3000
- Eureka : http://localhost:8761
- Axon Server : http://localhost:8024
- Swagger : http://localhost:8081/swagger-ui/index.html et http://localhost:8082/swagger-ui/index.html

Pour arrêter : `docker compose down`

## Tests

```
mvn test
```

## Rapport

Le rapport avec les captures est dans le dossier `docs`.
