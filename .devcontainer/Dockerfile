FROM mcr.microsoft.com/devcontainers/java:dev-17-bookworm

USER root

RUN apt-get update \
    && apt-get install -y --no-install-recommends postgresql postgresql-contrib \
    && rm -rf /var/lib/apt/lists/*

USER vscode
