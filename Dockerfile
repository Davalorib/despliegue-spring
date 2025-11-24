FROM eclipse-temurin:25-jdk

ARG JAR_FILE=forms/target/*.jar
COPY ${JAR_FILE} app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

