# 1단계: 빌드 (JDK) — bootJar 로 실행 가능한 jar 하나를 만든다
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
# 윈도우에서 줄바꿈이 CRLF 로 바뀌어도 리눅스에서 실행되게
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew dependencies -q > /dev/null
COPY src src
RUN ./gradlew bootJar -x test -q

# 2단계: 실행 (JRE) — jar 만 담는다
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
