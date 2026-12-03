# TP7 – Système distribué asynchrone : JMS avec ActiveMQ

## Objectif

Mettre en œuvre une communication client/serveur **asynchrone** avec **JMS** (Java Message Service) et le broker **ActiveMQ** :
- démarrer le broker ActiveMQ directement depuis une application Java ;
- **produire** des messages sur un **Topic** ;
- **consommer** ces messages de manière asynchrone avec un **MessageListener**.

## Environnement

- JDK 21 (ActiveMQ 5.19 nécessite Java 11 ou plus)
- IntelliJ IDEA, projet **Maven**
- ActiveMQ 5.19.1 (téléchargé automatiquement par Maven)
- Git, GitHub

## Structure

```
TP7_JMS
 ├── pom.xml
 └── src/main/java/jms
       ├── EmbededActiveMQ.java   // broker ActiveMQ embarqué
       ├── JMSProducer.java       // producteur
       └── JMSConsumer.java       // consommateur
```

## Étape 2 : Configuration du projet Maven

Les dépendances ActiveMQ sont ajoutées dans `pom.xml` :

```xml
<dependency>
    <groupId>org.apache.activemq</groupId>
    <artifactId>activemq-client</artifactId>
    <version>5.19.1</version>
</dependency>
<dependency>
    <groupId>org.apache.activemq</groupId>
    <artifactId>activemq-broker</artifactId>
    <version>5.19.1</version>
</dependency>
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-simple</artifactId>
    <version>2.0.9</version>
</dependency>
```

Maven télécharge automatiquement les JARs et les ajoute au projet.

### Broker embarqué `EmbededActiveMQ`

```java
BrokerService broker = new BrokerService();     // a. objet broker
broker.addConnector("tcp://0.0.0.0:61616");     // b. connecteur TCP, toutes les interfaces
broker.start();                                 // c. démarrage
```

## Étape 3 : Producteur `JMSProducer`

1. `ActiveMQConnectionFactory` avec l'URL du broker : `tcp://localhost:61616`.
2. `createConnection()` puis `start()`.
3. Session **transactionnelle** avec `AUTO_ACKNOWLEDGE` : `createSession(true, Session.AUTO_ACKNOWLEDGE)`.
4. Destination de type **Topic** : `TP7.topic`.
5. `MessageProducer` en mode **non persistant** : `setDeliveryMode(DeliveryMode.NON_PERSISTENT)`.
6. Envoi d'un `TextMessage` : `"Hello World! From: [Nom]"`.
7. `session.commit()` : la session est transactionnelle, le message n'est envoyé qu'au moment du commit.
8. Fermeture de la session et de la connexion.

## Étape 4 : Consommateur `JMSConsumer`

1. `ActiveMQConnectionFactory` avec l'URL `tcp://localhost:61616`.
2. Création de la connexion et de la session.
3. Destination de type **Topic** (même nom que le producteur).
4. `MessageConsumer` associé à la destination.
5. **MessageListener** : chaque message est traité dès qu'il arrive (réception **asynchrone**).
6. `connection.start()` : le consommateur commence à recevoir.

```java
consumer.setMessageListener(message -> {
    System.out.println("Message reçu : " + ((TextMessage) message).getText());
});
```

## Étape 5 : Exécution

L'ordre est important : **broker → consommateur → producteur**.
Avec un Topic et des messages non persistants, seul un consommateur déjà connecté reçoit le message.

### 1. Broker

Exécuter `EmbededActiveMQ`.


### 2. Consommateur

Exécuter `JMSConsumer` : il attend les messages sur le topic `TP7.topic`.


### 3. Producteur

Exécuter `JMSProducer`, saisir le nom de l'expéditeur.


Le consommateur affiche immédiatement : `Message reçu : Hello World! From: [Nom]`.

## Synthèse

JMS permet une communication **asynchrone** : le producteur et le consommateur ne communiquent pas directement, mais passent par un **broker** (ActiveMQ) qui reçoit et distribue les messages.
Le producteur envoie son message sur un **Topic** puis se termine, sans attendre de réponse. Le consommateur, grâce au **MessageListener**, réagit automatiquement à chaque message dès son arrivée, sans boucle d'attente.
Avec un Topic (modèle publication/abonnement), un message est reçu par **tous** les consommateurs abonnés au moment de l'envoi. Comme les messages sont non persistants, il faut lancer le consommateur avant le producteur.
