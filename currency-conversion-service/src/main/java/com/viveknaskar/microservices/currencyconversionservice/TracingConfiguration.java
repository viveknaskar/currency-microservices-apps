package com.viveknaskar.microservices.currencyconversionservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import zipkin2.reporter.BytesMessageSender;
import zipkin2.reporter.amqp.RabbitMQSender;

/**
 * Spring Boot reports traces to zipkin over HTTP by default.
 * This sender publishes them to the RabbitMQ queue that zipkin reads from instead.
 */
@Configuration
public class TracingConfiguration {

    @Bean
    public BytesMessageSender rabbitMQSender(
            @Value("${spring.rabbitmq.host:localhost}") String host,
            @Value("${spring.rabbitmq.port:5672}") int port) {
        return RabbitMQSender.newBuilder().addresses(host + ":" + port).build();
    }
}
