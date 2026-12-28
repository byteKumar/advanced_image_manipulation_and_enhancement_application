FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
COPY web web
RUN mvn -q -B package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
RUN useradd --system app
USER app
COPY --from=build /app/target/Program.jar /app/Program.jar
# Sized for a host with 512 MB of memory and a slow, shared CPU.
CMD ["java", "-Xms360m", "-Xmx360m", "-Xmn220m", "-Xss512k", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-XX:+ExitOnOutOfMemoryError", "-Djava.awt.headless=true", "-jar", "/app/Program.jar", "-web"]
