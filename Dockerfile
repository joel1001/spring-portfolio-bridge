# Build and run the chat API (deploy separately from the React frontend).
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven \
  && mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/spring-portfolio-bridge-*.jar app.jar
ENV PORT=8088
EXPOSE 8088
CMD ["sh", "-c", "java -jar app.jar"]
