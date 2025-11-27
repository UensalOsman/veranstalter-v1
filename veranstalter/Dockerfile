# syntax=docker.io/docker/dockerfile-upstream:1.15.0

# Copyright (C) 2020 - present Juergen Zimmermann, Hochschule Karlsruhe
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program.  If not, see <https://www.gnu.org/licenses/>.

# Aufruf:   docker build --tag juergenzimmermann/veranstalter:2025.4.2-eclipse-noble .
#               ggf. --progress=plain
#           Get-Content Dockerfile | docker run --rm --interactive hadolint/hadolint:2.12.1-beta-debian

# https://docs.docker.com/engine/reference/builder/#syntax
# https://github.com/moby/buildkit/blob/master/frontend/dockerfile/docs/reference.md
# https://hub.docker.com/r/docker/dockerfile
# https://docs.docker.com/build/building/multi-stage
# https://containers.gitbook.io/build-containers-the-hard-way

# ARG: "build-time" Variable
# ENV: "build-time" und "runtime" Variable
ARG JAVA_VERSION=24.0.1_9

# ---------------------------------------------------------------------------------------
# S t a g e :   b u i l d e r
#
#   "Eclipse Temurin" aus "Eclipse Adoptium Project" als JDK https://github.com/adoptium/containers
#   Ubuntu "Jammy Jellyfish" 22.04 LTS (Long Term Support, April 2027 / 2032) https://ubuntu.com/about/release-cycle https://wiki.ubuntu.com/Releases
#   Docker-Image fuer OpenJDK ist *deprecated*
#   Amazon Coretto stellt fuer non-LTS Releases nur Alpine als Betriebssystem und JDK bereit, nicht mit JRE (s.u.)
#   JAR mit eigenem Code und Dependencies z.B. Spring, Jackson
# ---------------------------------------------------------------------------------------
FROM eclipse-temurin:${JAVA_VERSION}-jdk-noble AS builder

# "working directory" fuer die Docker-Kommandos RUN, ENTRYPOINT, CMD, COPY und ADD
WORKDIR /builder

# Gradle:
#ARG JAR_FILE=build/libs/*.jar
# Maven:
ARG JAR_FILE=target/*.jar

# JAR-Datei mit den Schichten ("layers") erstellen und aufbereiten bzw. entpacken
# https://docs.docker.com/reference/dockerfile/#run---mounttypecache

# Gradle:
#RUN --mount=type=bind,source=build.gradle.kts,target=build.gradle.kts \
#    --mount=type=bind,source=gradle.properties,target=gradle.properties \
#    --mount=type=bind,source=gradlew,target=gradlew \
#    --mount=type=bind,source=settings.gradle.kts,target=settings.gradle.kts \
#    --mount=type=bind,source=gradle,target=gradle \
#    --mount=type=bind,source=src,target=src \
#    --mount=type=cache,target=/root/.gradle ./gradlew --no-configuration-cache --no-daemon --no-watch-fs -DuseTracing=false bootJar
# Maven:
RUN --mount=type=bind,source=pom.xml,target=pom.xml \
    --mount=type=bind,source=mvnw,target=mvnw \
    --mount=type=bind,source=.mvn,target=.mvn \
    --mount=type=bind,source=src,target=src \
    --mount=type=cache,target=/root/.m2 ./mvnw package spring-boot:repackage -Dmaven.test.skip=true -Dspring-boot.build-image.skip=true -P !security -P !observability -P !graphql

RUN cp ${JAR_FILE} application.jar
RUN java -Djarmode=tools -jar application.jar extract

# ---------------------------------------------------------------------------------------
# S t a g e :   f i n a l
#
#   JRE statt JDK
#   Dependencies z.B. Spring, Jackson
#   Loader fuer Spring Boot
#   Eigener uebersetzter Code
# ---------------------------------------------------------------------------------------
FROM eclipse-temurin:${JAVA_VERSION}-jre-noble AS final

# Anzeige bei "docker inspect ..."
# https://specs.opencontainers.org/image-spec/annotations
# https://spdx.org/licenses
# MAINTAINER ist deprecated https://docs.docker.com/engine/reference/builder/#maintainer-deprecated
# https://snyk.io/de/blog/how-and-when-to-use-docker-labels-oci-container-annotations
LABEL org.opencontainers.image.title="veranstalter" \
      org.opencontainers.image.description="Microservice veranstalter v2 mit Basis-Image Eclipse Termurin und Ubuntu Noble" \
      org.opencontainers.image.version="2025.4.2-eclipse-noble" \
      org.opencontainers.image.licenses="GPL-3.0-or-later" \
      org.opencontainers.image.vendor="Juergen Zimmermann" \
      org.opencontainers.image.authors="Juergen.Zimmermann@h-ka.de" \
      org.opencontainers.image.base.name="eclipse-temurin:LATEST_VERSION-jre-noble"

# gleiches Basis-Verzeichnis wie bei "Cloud Native Buildpacks": Mounting von application.yml, private-key.pem, certificate.crt
WORKDIR /workspace

# "here document" wie in einem Shellscipt
RUN <<EOF
set -eux
apt-get update
apt-get upgrade --yes
# https://unix.stackexchange.com/questions/217369/clear-apt-get-list
apt-get autoremove -y
apt-get clean -y
rm -rf /var/lib/apt/lists/*
# https://manpages.debian.org/bookworm/passwd/groupadd.html
# https://manpages.debian.org/bookworm/adduser/addgroup.html
getent group ubuntu || groupadd --gid 1000 ubuntu
#groupadd --gid 1000 ubuntu
# https://manpages.debian.org/bookworm/passwd/useradd.html
# https://manpages.debian.org/bookworm/adduser/adduser.html
id -u ubuntu || useradd --uid 1000 --gid ubuntu --no-create-home ubuntu
#useradd --uid 1000 --gid ubuntu --no-create-home ubuntu
chown -R ubuntu:ubuntu /workspace
#chown -R ubuntu:ubuntu /workspace
EOF

# ADD hat mehr Funktionalitaet als COPY, z.B. auch Download von externen Dateien
# ggf. /builder/snapshot-dependencies/
COPY --from=builder --chown=ubuntu:ubuntu /builder/application/lib/ ./lib/
COPY --from=builder --chown=ubuntu:ubuntu /builder/application/application.jar .

USER ubuntu:ubuntu
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --retries=1 CMD wget -qO- --no-check-certificate https://localhost:8080/actuator/health/ | grep UP || exit 1

# Basis-Kommando, das immer ausgefuehrt wird
ENTRYPOINT ["java", "--enable-preview", "-classpath", "application.jar:lib/*.jar:.", "com.acme.veranstalter.Application"]
