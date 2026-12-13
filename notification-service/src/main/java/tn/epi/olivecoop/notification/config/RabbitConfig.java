package tn.epi.olivecoop.notification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration RabbitMQ côté CONSOMMATEUR : déclaration de la topologie.
 * <pre>
 *  livraison-service --(livraison.enregistree)--+
 *                                               +--> [olivecoop.exchange] --> notification.livraison.queue
 *  production-service --(lot.produit)-----------+                       \--> notification.lot.queue
 * </pre>
 * Les files sont DURABLES : un message publié pendant que notification-service est arrêté
 * n'est pas perdu, il sera consommé au redémarrage.
 */
@Configuration
public class RabbitConfig {

    @Value("${olivecoop.rabbit.exchange}")
    private String exchange;
    @Value("${olivecoop.rabbit.queue-livraison}")
    private String queueLivraison;
    @Value("${olivecoop.rabbit.queue-lot}")
    private String queueLot;
    @Value("${olivecoop.rabbit.routing-key-livraison}")
    private String routingKeyLivraison;
    @Value("${olivecoop.rabbit.routing-key-lot}")
    private String routingKeyLot;

    @Bean
    public TopicExchange olivecoopExchange() {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue livraisonQueue() {
        return QueueBuilder.durable(queueLivraison).build();
    }

    @Bean
    public Queue lotQueue() {
        return QueueBuilder.durable(queueLot).build();
    }

    /** Liaison : les messages de clé "livraison.enregistree" vont dans la file des livraisons. */
    @Bean
    public Binding livraisonBinding() {
        return BindingBuilder.bind(livraisonQueue()).to(olivecoopExchange()).with(routingKeyLivraison);
    }

    @Bean
    public Binding lotBinding() {
        return BindingBuilder.bind(lotQueue()).to(olivecoopExchange()).with(routingKeyLot);
    }

    /** Désérialise le JSON reçu vers le type du paramètre de la méthode @RabbitListener. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
