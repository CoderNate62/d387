# Use a base image that has Java 17
FROM openjdk:17-jdk-slim

# Set the working directory in the container to /app
WORKDIR /app

# Copy the executable jar from your target folder to the working directory in the Docker image
COPY target/D387_sample_code-0.0.2-SNAPSHOT.jar /app

# Make port 8080 available outside this container
EXPOSE 8080

# Run the app when the container launches
CMD ["java", "-jar", "/app/D387_sample_code-0.0.2-SNAPSHOT.jar"]