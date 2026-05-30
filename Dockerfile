
# Build Stage: Compile the Spring Boot App
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy dependency manifest first for better layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source code and build the WAR
COPY src ./src
RUN mvn clean package -DskipTests

# Run Stage: Minimal production image
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy the compiled WAR from the build stage
COPY --from=build /app/target/*.war app.war

# Required environment variables
# Supply these at runtime via --env or --env-file
# DO NOT hard-code real credentials here
ENV SUPABASE_URL=""
ENV GROQ_API_KEY=""
ENV CLOUDINARY_URL=""

# Expose Spring Boot's default port
EXPOSE 8080

# Start the application
ENTRYPOINT ["java", "-jar", "app.war"]