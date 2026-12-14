FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw

COPY src/ src/
RUN sh mvnw -B -DskipTests package \
    && cp target/cut-optimizer-*.jar /app/cut-optimizer.jar

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/cut-optimizer.jar ./cut-optimizer.jar
USER 10001:10001
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "cut-optimizer.jar"]
