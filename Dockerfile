FROM openjdk:17.0

COPY build/libs/Springboot-Kotlin-0.0.1-SNAPSHOT.jar /app/application.jar

CMD ["java", "-jar", "/app/application.jar"]