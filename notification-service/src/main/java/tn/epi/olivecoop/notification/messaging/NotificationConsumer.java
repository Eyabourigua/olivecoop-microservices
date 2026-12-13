package tn.epi.olivecoop.notification.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.epi.olivecoop.notification.entity.TypeNotification;
import tn.epi.olivecoop.notification.event.LivraisonEnregistreeEvent;
import tn.epi.olivecoop.notification.event.LotProduitEvent;
import tn.epi.olivecoop.notification.service.EmailService;

import java.time.format.DateTimeFormatter;

/**
 * CONSOMMATEUR RabbitMQ. Chaque méthode @RabbitListener écoute une file : Spring appelle la
 * méthode à l'arrivée d'un message, après conversion du JSON en objet Java.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");

    private final EmailService emailService;

    /** Livraison enregistrée : accusé de réception envoyé à l'agriculteur. */
    @RabbitListener(queues = "${olivecoop.rabbit.queue-livraison}")
    public void onLivraisonEnregistree(LivraisonEnregistreeEvent event) {
        log.info("Message reçu de RabbitMQ : livraison {}", event.reference());
        String contenu = """
                Bonjour %s,

                Nous confirmons la réception de votre livraison au moulin de la coopérative OliveCoop.

                  Référence : %s
                  Date      : %s
                  Variété   : %s
                  Poids     : %s kg

                Vous recevrez un nouvel email dès que vos olives auront été triturées.

                Cordialement,
                La coopérative oléicole OliveCoop
                """.formatted(event.agriculteurNom(), event.reference(), event.dateLivraison().format(FORMAT),
                event.variete(), event.poidsKg());
        emailService.envoyer(TypeNotification.LIVRAISON_ENREGISTREE, event.agriculteurEmail(),
                event.agriculteurNom(), "OliveCoop - Livraison " + event.reference() + " enregistrée",
                contenu, event.reference());
    }

    /** Lot produit : résultat de la trituration (quantité, rendement, qualité). */
    @RabbitListener(queues = "${olivecoop.rabbit.queue-lot}")
    public void onLotProduit(LotProduitEvent event) {
        log.info("Message reçu de RabbitMQ : lot {}", event.codeLot());
        String contenu = """
                Bonjour %s,

                Vos olives (livraison %s) ont été triturées. Voici le résultat :

                  Lot             : %s
                  Olives          : %s kg
                  Huile obtenue   : %s litres
                  Rendement       : %s %%
                  Acidité         : %s %%
                  Qualité         : %s

                Vous pouvez venir récupérer votre huile au moulin.

                Cordialement,
                La coopérative oléicole OliveCoop
                """.formatted(event.agriculteurNom(), event.livraisonReference(), event.codeLot(),
                event.poidsOlivesKg(), event.quantiteHuileLitres(), event.rendementPourcent(),
                event.aciditePourcent(), event.qualite().replace('_', ' '));
        emailService.envoyer(TypeNotification.LOT_PRODUIT, event.agriculteurEmail(), event.agriculteurNom(),
                "OliveCoop - Votre huile est prête (lot " + event.codeLot() + ")", contenu, event.codeLot());
    }
}
