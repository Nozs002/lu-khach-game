FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package dependency:copy-dependencies \
    -DincludeScope=runtime \
    -DoutputDirectory=target/dependency \
    -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/classes ./target/classes
COPY --from=build /app/target/dependency ./target/dependency

EXPOSE 8080

CMD ["sh", "-c", "exec java -cp 'target/classes:target/dependency/*' com.game.Main \"${PORT:-8080}\""]
