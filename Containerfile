# Image used to run the RWA application and the Java tests (local Podman and GitLab CI).
# The project code and node_modules are NOT baked in; they are provided at run time.
FROM eclipse-temurin:25-jdk

ARG MAVEN_VERSION=3.9.11
ARG NODE_VERSION=22.20.0
ARG PLAYWRIGHT_VERSION=1.64.0
ARG ALLURE_VERSION=2.46.2

ENV DEBIAN_FRONTEND=noninteractive \
    MAVEN_HOME=/opt/maven \
    PLAYWRIGHT_BROWSERS_PATH=/ms-playwright \
    PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1 \
    PATH=/opt/maven/bin:/opt/node/bin:/opt/allure/bin:$PATH

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        ca-certificates curl git xz-utils unzip python3 make g++ \
    && rm -rf /var/lib/apt/lists/*

RUN curl -fsSL "https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz" \
    | tar -xz -C /opt \
    && mv "/opt/apache-maven-${MAVEN_VERSION}" /opt/maven

RUN ARCH="$(dpkg --print-architecture)" \
    && case "$ARCH" in amd64) NODE_ARCH=x64 ;; arm64) NODE_ARCH=arm64 ;; *) echo "Unsupported arch $ARCH" && exit 1 ;; esac \
    && curl -fsSL "https://nodejs.org/dist/v${NODE_VERSION}/node-v${NODE_VERSION}-linux-${NODE_ARCH}.tar.xz" \
    | tar -xJ -C /opt \
    && mv "/opt/node-v${NODE_VERSION}-linux-${NODE_ARCH}" /opt/node

# Browser version must match the playwright version in pom.xml
RUN PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=0 npx -y "playwright@${PLAYWRIGHT_VERSION}" install --with-deps chromium \
    && rm -rf /var/lib/apt/lists/* /root/.npm

# Generates the HTML report from the Allure results written by the tests
RUN curl -fsSL -o /tmp/allure.zip "https://repo.maven.apache.org/maven2/io/qameta/allure/allure-commandline/${ALLURE_VERSION}/allure-commandline-${ALLURE_VERSION}.zip" \
    && unzip -q /tmp/allure.zip -d /opt \
    && mv "/opt/allure-${ALLURE_VERSION}" /opt/allure \
    && rm /tmp/allure.zip

WORKDIR /work
