# Hotel Check-in Manager

![Java CI with Maven](https://github.com/aneeza812/hotel-checkin/actions/workflows/maven.yml/badge.svg)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=aneeza812_hotel-checkin&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=aneeza812_hotel-checkin)
[![Coverage Status](https://coveralls.io/repos/github/aneeza812/hotel-checkin/badge.svg?branch=main)](https://coveralls.io/github/aneeza812/hotel-checkin?branch=main)

Java 17 Swing desktop application on MongoDB with multi-document transactions.
Exam project for Automated Software Testing, University of Florence.

## How to build

Requires Java 17 and Docker.

```
cd hotel-aggregator
./mvnw clean verify -Pjacoco,pit
```

## How to run

```
docker compose up -d
java -jar hotel-swing/target/hotel-swing-0.0.1-SNAPSHOT-jar-with-dependencies.jar
```

Options: `--mongo-host`, `--mongo-port`, `--db-name`, `--db-guest-collection`, `--db-room-collection`.