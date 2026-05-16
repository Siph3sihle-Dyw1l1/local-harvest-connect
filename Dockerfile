# ==========================================
# Build Stage: Compile the Spring Boot App
# ==========================================
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy the pom.xml and source code
COPY pom.xml .
COPY src ./src

# Build the .war file (skipping tests for faster cloud deployment)
RUN mvn clean package -DskipTests

# ==========================================
# Run Stage: Run the compiled App
# ==========================================
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy the compiled .war file from the Build Stage
COPY --from=build /app/target/*.war app.war

# Declare required environment variables (DO NOT PUT REAL KEYS HERE)
ENV SUPABASE_URL=""
ENV GROQ_API_KEY=""

# Expose the standard web port
EXPOSE 8080

# Start the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.war"]