package jms;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.Destination;
import javax.jms.JMSException;
import javax.jms.MessageConsumer;
import javax.jms.Session;
import javax.jms.TextMessage;

public class JMSConsumer {

    public static void main(String[] args) {
        try {
            // 4. ConnectionFactory avec l'URL du serveur JMS
            ConnectionFactory connectionFactory =
                    new ActiveMQConnectionFactory("tcp://localhost:61616");

            // 5. Création de la connexion
            Connection connection = connectionFactory.createConnection();

            // 6. Création de la session
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

            // 7. Destination de type Topic (même nom que celui du producteur)
            Destination destination = session.createTopic("TP7.topic");

            // 8. MessageConsumer associé à la destination
            MessageConsumer consumer = session.createConsumer(destination);

            // 10. JMS Listener : réception asynchrone des messages
            consumer.setMessageListener(message -> {
                try {
                    if (message instanceof TextMessage) {
                        System.out.println("Message reçu : " + ((TextMessage) message).getText());
                    }
                } catch (JMSException e) {
                    e.printStackTrace();
                }
            });

            // 9. Démarrage de la connexion : le consommateur commence à recevoir
            connection.start();
            System.out.println("Consommateur en écoute sur le topic TP7.topic...");
            System.out.println("(Appuyez sur Entrée pour arrêter)");

            // Le programme reste actif pour recevoir les messages
            System.in.read();

            session.close();
            connection.close();
            System.out.println("Consommateur arrêté.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}