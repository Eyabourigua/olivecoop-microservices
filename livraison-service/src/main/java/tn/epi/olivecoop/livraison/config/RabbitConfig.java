package tn.epi.olivecoop.livraison.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ côté PRODUCTEUR : déclare l'exchange "topic" et convertit les événements en JSON.
 * Le producteur ne connaît pas les files : il publie sur l'exchange avec une clé de routage,
 * RabbitMQ distribue aux files liées (découplage total).
 */
@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange olivecoopExchange(@Value("${olivecoop.rabbit.exchange}") String exchange) {
        return new TopicExchange(exchange, true, false); // durable
    }

    /** Spring Boot injecte ce convertisseur JSON dans le RabbitTemplate. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}