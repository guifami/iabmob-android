# syntax=docker/dockerfile:1

# The Android tools only exist for x86, so a Mac with an Apple chip emulates them.
FROM --platform=linux/amd64 cimg/android:2026.12 AS source
USER root
ENV GRADLE_USER_HOME=/gradle
WORKDIR /repo
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties .editorconfig ./
COPY gradle gradle
COPY app app

FROM source AS tests
RUN --mount=type=cache,target=/gradle --mount=type=cache,target=/root/.m2 \
    ./gradlew --no-daemon check koverLog

FROM source AS build
ARG MAPS_API_KEY=""
RUN --mount=type=cache,target=/gradle \
    ./gradlew --no-daemon assembleRelease

FROM alpine:3.23 AS apk
COPY --from=build /repo/app/build/outputs/apk/release/app-release.apk /iabmob.apk
CMD ["cp", "/iabmob.apk", "/out/"]
