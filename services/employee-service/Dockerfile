FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml ./pom.xml
COPY services ./services
RUN mvn -B -ntp -pl services/employee-service -am -DskipTests clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/services/employee-service/target/employee-service-1.0.0.jar app.jar
EXPOSE 8082
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=10 CMD bash -c '</dev/tcp/127.0.0.1/8082'
ENTRYPOINT ["java", "-Duser.timezone=Asia/Yekaterinburg", "-jar", "app.jar"]
