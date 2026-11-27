FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY app/pom.xml pom.xml
RUN mvn -B -ntp dependency:go-offline
COPY app/src src
RUN mvn -B -ntp -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/smart-clinic-1.0.0.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
