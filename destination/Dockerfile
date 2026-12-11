# Java images of the destination: a Maven build stage and one runtime stage per application.
# Every base image is pinned by digest (rules base-images, unpinned-images, java-lts).
#
# Stage "maven": the JDK image of the stack plus Maven 3.10.2 from the Apache archive, checked by SHA-256
# (SHA-512 checked against apache.org: see foundation/evidence/commands.md). The pinned maven:3.10.2 image has
# no arm64 variant (decision F3 of decision-log.md).
FROM eclipse-temurin:25.0.5.1_2-jdk-noble@sha256:c7eef3dfeb81468533ea48c67bddaa8c7ca916454259e4d0d734d12bcff8e125 AS maven
ADD --checksum=sha256:8ba13121794243e604dbca50439f6ae649ce602675a167129556fd502947b249 \
    https://archive.apache.org/dist/maven/maven-3/3.10.2/binaries/apache-maven-3.10.2-bin.tar.gz /tmp/maven.tar.gz
RUN tar -xzf /tmp/maven.tar.gz -C /opt && rm /tmp/maven.tar.gz \
    && ln -s /opt/apache-maven-3.10.2/bin/mvn /usr/local/bin/mvn
ENV MAVEN_HOME=/opt/apache-maven-3.10.2

# Stage "build": compiles every module and runs the unit tests (integration tests need Docker: profile "test").
FROM maven AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp package -DskipITs

# Runtime: the JRE image of the stack, a non-root user.
FROM eclipse-temurin:25.0.5.1_2-jre-noble@sha256:2ec98aa522c472deadfd2b7c5b39bca680e33ef522a53a72f10789bdf89a6bb5 AS runtime
RUN groupadd --system --gid 10001 app && useradd --system --uid 10001 --gid app --home-dir /app --no-create-home app \
    && mkdir -p /app /data/datasets && chown app:app /app /data/datasets
WORKDIR /app
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

FROM runtime AS online
COPY --from=build /src/online/target/online-*-exec.jar /app/app.jar
EXPOSE 8080

FROM runtime AS batch
COPY --from=build /src/batch/target/batch-*-exec.jar /app/app.jar

FROM runtime AS loader
COPY --from=build /src/loader/target/loader-*-exec.jar /app/app.jar
