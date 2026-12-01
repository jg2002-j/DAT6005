FROM docker.io/library/docker:29-cli AS docker-cli

FROM docker.io/jenkins/jenkins:lts-jdk21

USER root

RUN apt-get update \
    && apt-get install --yes --no-install-recommends \
        ansible-core \
        ca-certificates \
        curl \
        openssh-client \
        python3 \
    && rm -rf /var/lib/apt/lists/*

COPY --from=docker-cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker-cli /usr/local/libexec/docker/cli-plugins/docker-buildx \
    /usr/local/libexec/docker/cli-plugins/docker-buildx
COPY --from=docker-cli /usr/local/libexec/docker/cli-plugins/docker-compose \
    /usr/local/libexec/docker/cli-plugins/docker-compose

COPY plugins.txt /usr/share/jenkins/ref/dat6005-plugins.txt

USER jenkins
