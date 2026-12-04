# Courier Service Type Selector - Parcelis
# Builds the Java 17 sources with the JDK, then runs them on a small JRE image.
# The host injects PORT; Main.java reads it and listens on 0.0.0.0.

FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY src ./src
RUN mkdir -p out \
    && javac --release 17 -encoding UTF-8 -d out src/main/java/courier/*.java

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/out ./out
COPY resources ./resources
ENV PORT=8081
EXPOSE 8081
CMD ["java", "-cp", "out", "courier.Main"]
