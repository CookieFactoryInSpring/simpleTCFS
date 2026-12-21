# Multi-stage build

# Build and test the executable Spring Boot archive.
FROM eclipse-temurin:25-jdk-noble AS builder
WORKDIR /opt/app
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -B dependency:go-offline
COPY ./src ./src
RUN ./mvnw -B verify

# Split the archive according to Spring Boot's layer index.  Dependencies change
# less often than application classes, so Docker can reuse the expensive layers.
FROM builder AS extractor
ARG JAR_FILE=simpleTCFS-0.0.1-SNAPSHOT.jar
RUN java -Djarmode=tools -jar target/${JAR_FILE} extract --layers --launcher --destination /layers

# The runtime image contains neither Maven nor the source tree.
FROM eclipse-temurin:25-jre-noble AS runtime
LABEL org.opencontainers.image.authors="Philippe Collet philippe.collet@univ-cotedazur.fr"
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
RUN addgroup dockergroup; adduser --ingroup dockergroup --disabled-password --system --shell /bin/false dockeruser
WORKDIR /opt/app
RUN chown dockeruser:dockergroup /opt/app
COPY --from=extractor --chown=dockeruser:dockergroup /layers/dependencies/ ./
COPY --from=extractor --chown=dockeruser:dockergroup /layers/spring-boot-loader/ ./
COPY --from=extractor --chown=dockeruser:dockergroup /layers/snapshot-dependencies/ ./
COPY --from=extractor --chown=dockeruser:dockergroup /layers/application/ ./
EXPOSE 8080
USER dockeruser
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
