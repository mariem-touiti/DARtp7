package jms;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.DeliveryMode;
import javax.jms.MessageProducer;
import javax.jms.Session;
import javax.jms.TextMessage;
import javax.jms.Topic;
import java.util.Scanner;

public class JMSProducer {

    public static void main(String[] args) {
        try {
            Scanner clavier = new Scanner(System.in);
            System.out.print("Nom de l'expéditeur : ");
            String nom = clavier.nextLine().trim();

            // 2-4. ConnectionFactory avec l'URL du broker : protocole TCP, adresse IP et port
            //      (remplacer localhost par l'adresse IP de la machine du broker en réseau)
            ConnectionFactory connectionFactory =
                    new ActiveMQConnectionFactory("tcp://localhost:61616");

            // 5. Création et démarrage de la connexion
            Connection connection = connectionFactory.createConnection();
            connection.start();

            // 6. Session transactionnelle, accusé de réception AUTO_ACKNOWLEDGE
            Session session = connection.createSession(true, Session.AUTO_ACKNOWLEDGE);

            // 7. Destination de type Topic
            Topic destination = session.createTopic("TP7.topic");

            // 8. MessageProducer sur la destination, messages non persistants
            MessageProducer producer = session.createProducer(destination);
            producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);

            // 9. Création et envoi du message texte
            TextMessage message = session.createTextMessage("Hello World! From: " + nom);
            producer.send(message);

            // Session transactionnelle : le message n'est réellement envoyé qu'après commit()
            session.commit();
            System.out.println("Message envoyé : " + message.getText());

            // 10-11. Fermeture de la session et de la connexion
            session.close();
            connection.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}