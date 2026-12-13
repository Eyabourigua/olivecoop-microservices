package tn.epi.olivecoop.production.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ côté PRODUCTEUR.
 * <ul>
 *   <li>Déclare l'exchange de type "topic" olivecoop.exchange (créé dans RabbitMQ s'il n'existe pas).</li>
 *   <li>Convertit les événements Java en JSON (au lieu de la sérialisation Java binaire).</li>
 * </ul>
 * Le producteur ne connaît pas les files d'attente : il publie sur l'exchange avec une clé
 * de routage, et RabbitMQ distribue le message aux files liées (découplage total).
 */
@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange olivecoopExchange(@Value("${olivecoop.rabbit.exchange}") String exchange) {
        return new TopicExchange(exchange, true, false); // durable, non supprimé automatiquement
    }

    /** Spring Boot injecte automatiquement ce convertisseur dans le RabbitTemplate. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
