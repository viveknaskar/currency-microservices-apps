# currency-microservices-apps

Two microservices demos built with Java 11, Spring Boot 2.4 and Spring Cloud.

## Currency app

| Service | What it does | Port |
| --- | --- | --- |
| [naming-server](naming-server) | Eureka server. The other services find each other through it | 8761 |
| [currency-exchange-service](currency-exchange-service) | Returns the exchange rate from an H2 database | 8000 |
| [currency-conversion-service](currency-conversion-service) | Gets the rate from the exchange service and converts an amount | 8100 |
| [api-gateway](api-gateway) | Sends each request to the right service | 8765 |

### How the services connect

**Request flow**

```mermaid
flowchart LR
    client(["Client"]) -->|"HTTP request"| gateway["api-gateway<br/>:8765"]
    gateway -->|"/currency-conversion/**"| conversion["currency-conversion-service<br/>:8100"]
    gateway -->|"/currency-exchange/**"| exchange["currency-exchange-service<br/>:8000"]
    conversion -->|"get rate"| exchange
    exchange -->|"read rate"| db[("H2 database")]
```

The gateway also sends `/currency-conversion-feign/**` to the conversion service. That path gets the rate with Feign, and the other one uses RestTemplate.

**Service discovery and tracing**

```mermaid
flowchart LR
    subgraph services["Services"]
        gateway["api-gateway"]
        conversion["currency-conversion-service"]
        exchange["currency-exchange-service"]
    end
    services -->|"register and find each other"| eureka["naming-server (Eureka)<br/>:8761"]
    services -->|"send traces"| rabbit[["RabbitMQ<br/>:5672"]]
    rabbit -->|"deliver traces"| zipkin["Zipkin<br/>:9411"]
```

For example, to convert 10 USD to INR through the gateway:

```
http://localhost:8765/currency-conversion-feign/from/USD/to/INR/quantity/10
```

1. The gateway sends the request to `currency-conversion-service`.
2. That service asks `currency-exchange-service` for the USD to INR rate.
3. The exchange service reads the rate from H2 and returns it.
4. The conversion service multiplies the rate by 10 and returns the total.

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

```mermaid
flowchart LR
    client(["Client"]) -->|"GET /limits"| limits["microservice-limits-service<br/>:8080"]
    limits -->|"load settings at startup<br/>(dev profile)"| config["spring-cloud-config-server<br/>:8888"]
    config -->|"read"| files[("config/limits-service<br/>default, dev, qa")]
```

Start `spring-cloud-config-server` first, then `microservice-limits-service`. The Docker Compose file does not include these two.
