# ---- Build stage ----
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app

COPY pom.xml ./pom.xml
COPY eureka-server/pom.xml ./eureka-server/pom.xml
COPY api-gateway/pom.xml ./api-gateway/pom.xml
COPY auth-service/pom.xml ./auth-service/pom.xml
COPY user-service/pom.xml ./user-service/pom.xml
COPY pet-service/pom.xml ./pet-service/pom.xml
COPY inventory-service/pom.xml ./inventory-service/pom.xml
COPY billing-service/pom.xml ./billing-service/pom.xml
COPY reporting-service/pom.xml ./reporting-service/pom.xml

RUN apt-get update && apt-get install -y maven && \
    mvn dependency:go-offline -pl api-gateway -am -q

COPY api-gateway/src ./api-gateway/src

RUN mvn clean package -pl api-gateway -am -DskipTests -q

# ---- Run stage ----
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/api-gateway/target/api-gateway-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
