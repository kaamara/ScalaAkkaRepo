FROM sbtscala/scala-sbt:eclipse-temurin-jammy-22_36_1.10.4_3.5.2 AS build
WORKDIR /build
COPY build.sbt .
COPY project/build.properties project/plugins.sbt project/
RUN sbt -batch update
COPY src src
RUN sbt -batch test assembly

FROM eclipse-temurin:17-jre-alpine
RUN apk upgrade --no-cache
COPY --from=build /build/target/scala-2.13/app.jar /app.jar
USER 1000
HEALTHCHECK --interval=5s --retries=12 CMD wget -qO /dev/null http://127.0.0.1:8080/health
ENTRYPOINT ["java", "-jar", "/app.jar"]
