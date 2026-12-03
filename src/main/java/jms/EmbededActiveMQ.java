package jms;

import org.apache.activemq.broker.BrokerService;

// Démarre le Message Broker ActiveMQ directement depuis une application Java
public class EmbededActiveMQ {

    public static void main(String[] args) throws Exception {
        // a. Objet BrokerService qui représente le broker ActiveMQ
        BrokerService broker = new BrokerService();
        broker.setPersistent(false);   // pas de stockage des messages sur le disque

        // b. Connecteur TCP : écoute sur toutes les interfaces, port 61616
        broker.addConnector("tcp://0.0.0.0:61616");

        // c. Démarrage du broker
        broker.start();
        System.out.println("Broker ActiveMQ démarré sur tcp://0.0.0.0:61616");
        System.out.println("En attente des producteurs et des consommateurs...");

        // Le broker reste actif jusqu'à l'arrêt du programme
        broker.waitUntilStopped();
    }
}