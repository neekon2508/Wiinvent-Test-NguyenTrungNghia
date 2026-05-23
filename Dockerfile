#stage 1
#Start with a base image containing Java runtime
FROM eclipse-temurin:17-jdk-alpine AS build

# Add Maintainer Info
LABEL maintainer="Nguyen Trung Nghia <nghia250803@gmail.com>"

# The application's jar file
ARG JAR_FILE=target/daily_checkin-0.0.1-SNAPSHOT.jar

# Add the application's jar to the container
COPY ${JAR_FILE} app.jar

#unpackage jar file
RUN mkdir -p target/dependency && (cd target/dependency; jar -xf /app.jar)                         

#stage 2                                                                  
FROM eclipse-temurin:17-jre-alpine AS final
#Add volume pointing to /tmp
VOLUME /tmp

#Copy unpackaged application to new container                             ❸
ARG DEPENDENCY=/target/dependency
COPY --from=build ${DEPENDENCY}/BOOT-INF/lib /app/lib
COPY --from=build ${DEPENDENCY}/META-INF /app/META-INF
COPY --from=build ${DEPENDENCY}/BOOT-INF/classes /app

#execute the application                                                  ❹
ENTRYPOINT ["java","-cp","app:app/lib/*","com.neekon.daily_checkin.DailyCheckinApplication"]