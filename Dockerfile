# Étape 1 : build Maven
FROM maven:3.8.8-eclipse-temurin-8 AS build

WORKDIR /app
COPY pom.xml .
COPY src ./src

RUN mvn clean package

# Étape 2 : Tomcat
FROM tomcat:8-jre8

RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/target/crud-servlet-thymeleaf.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
