FROM maven:3.9.9-eclipse-temurin-17

ARG USER_ID=1000
ARG GROUP_ID=1000

LABEL org.opencontainers.image.title="REST Assured Enterprise API Automation Framework"
LABEL org.opencontainers.image.description="Production-ready REST Assured TestNG API automation framework"
LABEL org.opencontainers.image.source="https://github.com/Prathamesh24599/Rest-Assured"

RUN groupadd --gid ${GROUP_ID} appgroup \
    && useradd --uid ${USER_ID} --gid appgroup --create-home --shell /bin/bash appuser

WORKDIR /workspace

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY --chown=appuser:appgroup . .

RUN chown -R appuser:appgroup /workspace

USER appuser

CMD ["mvn", "clean", "test", "-Papi-smoke", "-Denv=local"]
