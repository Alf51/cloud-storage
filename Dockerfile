ARG IMAGE_JRE=bellsoft/liberica-runtime-container:jre-21-slim-musl

FROM ${IMAGE_JRE} as layers
WORKDIR /layers
COPY build/libs/*.jar cloud-storage-1.0.jar
RUN java -Djarmode=layertools -jar cloud-storage-1.0.jar extract

FROM ${IMAGE_JRE}
WORKDIR /workspace
COPY --from=layers /layers/dependencies/ ./
COPY --from=layers /layers/snapshot-dependencies/ ./
COPY --from=layers /layers/spring-boot-loader/ ./
COPY --from=layers /layers/application/ ./
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]