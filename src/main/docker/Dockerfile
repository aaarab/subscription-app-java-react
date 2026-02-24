# Stage 1: Build the frontend
FROM node:24-alpine AS frontend
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

# Stage 2: Build the backend
FROM maven:3.9-eclipse-temurin-25-alpine AS backend
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Copy the built frontend assets from the frontend stage to the Spring Boot static resources folder
# vite.config.ts outputs to target/classes/static, so we copy from there
COPY --from=frontend /app/target/classes/static ./src/main/resources/static
RUN mvn clean package -DskipTests

# Stage 3: Run the application
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=backend /app/target/*.jar app.jar
# Install curl for healthcheck if needed, or use wget (alpine has wget by default)
# RUN apk --no-cache add curl
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]