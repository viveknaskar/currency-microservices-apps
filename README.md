# currency-microservices-apps

Two microservices demos built with Java 11, Spring Boot 2.4 and Spring Cloud.

## Currency app

| Service | What it does | Port |
| --- | --- | --- |
| [naming-server](naming-server) | Eureka server. The other services find each other through it | 8761 |
| [currency-exchange-service](currency-exchange-service) | Returns the exchange rate from an H2 database | 8000 |
| [currency-conversion-service](currency-conversion-service) | Gets the rate from the exchange service and converts an amount | 8100 |
| [api-gateway](api-gateway) | Sends each request to the right service | 8765 |

### Run it with Docker

```
docker-compose up
```

This uses the ready-made images from Docker Hub. It also starts RabbitMQ and Zipkin.

### Run it with Maven

Start `naming-server` first, then the other three. Run this in each folder:

```
mvn spring-boot:run
```

## Config server demo

| Service | What it does | Port |
| --- | --- | --- |
| [spring-cloud-config-server](spring-cloud-config-server) | Holds the settings for the default, dev and qa profiles | 8888 |
| [microservice-limits-service](microservice-limits-service) | Reads its minimum and maximum limits from the config server | 8080 |

Start `spring-cloud-config-server` first, then `microservice-limits-service`. The Docker Compose file does not include these two.
