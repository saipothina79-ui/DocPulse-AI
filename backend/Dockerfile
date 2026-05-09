FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/docpulse-1.0.0-dev.jar /app/app.jar
ENV SERVER_PORT=8082
ENV DOCPULSE_AI_URL=http://ai:8001
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar","--server.port=${SERVER_PORT}","--docpulse.ai.url=${DOCPULSE_AI_URL}"]
