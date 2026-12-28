
# ------------------------------------------
# Stage 1: Build
# ------------------------------------------
FROM eclipse-temurin:25-jdk AS builder

WORKDIR /workspace

# Copy Maven wrapper and project descriptor first
# to improve Docker layer caching.
COPY mvnw pom.xml ./
COPY .mvn/ .mvn/

RUN chmod +x mvnw

# Download dependencies
RUN ./mvnw -B -DskipTests dependency:go-offline

# Copy application source
COPY src/ src/

# Build executable Spring Boot JAR
RUN ./mvnw -B -DskipTests package

# Ensure exactly one executable JAR is available
RUN set -eux; \
    JAR_COUNT="$(find target -maxdepth 1 -type f -name '*.jar' ! -name '*.jar.original' | wc -l)"; \
    test "$JAR_COUNT" -eq 1; \
    JAR_PATH="$(find target -maxdepth 1 -type f -name '*.jar' ! -name '*.jar.original' -print -quit)"; \
    mkdir -p /out; \
    cp "$JAR_PATH" /out/app.jar


# ------------------------------------------
# Stage 2: Production Runtime
# ------------------------------------------
FROM eclipse-temurin:25-jre

WORKDIR /app

# Application configuration
ENV SERVER_PORT=8080

# Create a dedicated non-root user
RUN groupadd --system --gid 10001 appgroup && \
    useradd --system \
    --uid 10001 \
    --gid appgroup \
    --home-dir /app \
    --shell /usr/sbin/nologin \
    appuser && \
    mkdir -p /app /tmp && \
    chown -R appuser:appgroup /app /tmp

# Copy only the executable application JAR
COPY --from=builder --chown=appuser:appgroup /out/app.jar /app/app.jar

# Container port
EXPOSE 8080

# Run as non-root
USER 10001:10001

# Graceful shutdown signal
STOPSIGNAL SIGTERM

# JVM configuration and application startup
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:InitialRAMPercentage=25.0", "-jar", "/app/app.jar"]
