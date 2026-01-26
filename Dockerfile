FROM sbtscala/scala-sbt:eclipse-temurin-21.0.8_9_1.12.0_3.3.7

WORKDIR /app

# Copy build files first for caching
COPY build.sbt ./
COPY project ./project
RUN sbt update

# Copy source
COPY . .
RUN sbt compile

EXPOSE 9000

CMD ["sbt", "run"]
