# Use the OpenJDK image
FROM openjdk:17

# Create a new app directory for the application files
RUN mkdir /app

# Copy the application files from the host to the image
COPY server/server-all.jar /app

# Set the working directory
WORKDIR /app

# Run the main class
CMD java -jar server-all.jar