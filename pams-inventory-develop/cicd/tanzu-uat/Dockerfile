# Start with a base image containing Java runtime
FROM k8sdev.mbbank.com.vn/cicd-common/eclipse-temurin:21-jre-alpine

WORKDIR /app

# Add argument spring profile
ARG ENV_PROFILE
ENV ENV_PROFILE=$ENV_PROFILE

# Add the application's jar to the container
ADD target/*.jar app.jar

# Create a group and user
RUN addgroup -S -g 10000 appadmin \
&& adduser -D -u 10000 -G appadmin appadmin \
&& chown -R appadmin:appadmin /app

# Set the default user.
USER appadmin

VOLUME /app
VOLUME /tmp

# Run the jar file
# ENTRYPOINT exec java $JVM_OPTS -jar app.jar
