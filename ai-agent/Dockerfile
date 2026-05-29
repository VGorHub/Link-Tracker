FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -ntp -pl ai-agent -am -DskipTests \
      -Dspotless.check.skip=true -Dspotbugs.skip=true -Dpmd.skip=true \
      -Dmodernizer.skip=true -Denforcer.skip=true \
      package

FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app
COPY --from=build /workspace/ai-agent/target/ai-agent-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
