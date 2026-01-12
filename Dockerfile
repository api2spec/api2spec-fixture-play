FROM sbtscala/scala-sbt:eclipse-temurin-21.0.1_12_1.9.8_3.3.1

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
