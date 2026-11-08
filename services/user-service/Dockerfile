FROM docker.1ms.run/eclipse-temurin:11-jre
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]