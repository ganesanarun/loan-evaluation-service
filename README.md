# Loan Evaluation Service

Receives the loan application and evaluates it based on the provided information.

## Pre-requisites

- Java 21 or higher
- Gradle 9.4.0 or higher

## Building the Service

```shell
./gradlew build
```

## Running the Service

```shell
./gradlew bootRun
```

## OpenAPI Documentation

Once the service is running, you can access the OpenAPI
documentation [here](http://localhost:8080/swagger-ui/index.html).

## Actuator Endpoints

To check whether the service is up and running, you can access the
health [endpoint](http://localhost:8080/actuator/health). It should return a status of "UP".
