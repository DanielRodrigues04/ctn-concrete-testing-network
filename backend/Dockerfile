FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests=false
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN useradd --system --uid 1001 ctn
COPY --from=build /app/target/ctn-backend-*.jar app.jar
USER ctn
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
