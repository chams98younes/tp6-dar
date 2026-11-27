# TP 6 – Service Banque en CORBA

**Matière :** Développement d'Applications Réparties – LSI 3 – FSS 2026/2027
**Étudiant :** NomPrenom
**Environnement :** JDK 8 (idlj et tnameserv n'existent plus à partir de JDK 11), Eclipse / IntelliJ / VS Code

## Structure
```
TP6_CorbaBanque_Server/src/
├── Banque.idl
├── jndi.properties
├── service/BanqueImpl.java          (servant, hérite de IBanqueRemotePOA)
└── corbaServer/BanqueServer.java
TP6_CorbaBanque_Client/src/
├── Banque.idl            (copie)
├── jndi.properties       (copie)
└── corbaClient/BanqueClient.java
```
Le package `corbaBanque` (Compte, tabComptes, IBanqueRemote, Helper, Holder, POA, Stub, Operations…) est **généré par idlj** (étape 2.3 / 3.3), il n'est pas écrit à la main.

## Étape 1 : préparation
Répertoire `NomPrenom_LSI3_DevAppReparties`, IDE ouvert dessus, `java -version` = 1.8.
> 📷 *Capture : `java -version` et workspace.*

## Étape 2 : serveur
1. Projet `TP6_CorbaBanque_Server`.
2. `Banque.idl` : module `corbaBanque`, struct `Compte` (code: long, solde: float), typedef `tabComptes`, interface `IBanqueRemote` (creerCompte, verser, retirer, getCompte, getComptes, conversion).
3. Compilation IDL, dans le répertoire `src` du projet serveur :
   ```
   idlj -fall -v Banque.idl
   ```
   > 📷 *Capture : commande + dossier `corbaBanque` généré (après refresh).*
4. `service.BanqueImpl extends IBanqueRemotePOA` : code métier (HashMap de comptes ; conversion EUR → DT au taux 3,4).
5. `jndi.properties` :
   ```
   java.naming.factory.initial=com.sun.jndi.cosnaming.CNCtxFactory
   java.naming.provider.url=iiop://localhost:900
   ```
6. `corbaServer.BanqueServer` : init ORB → RootPOA + `activate()` du POAManager → contexte JNDI → servant → `servant_to_reference` + `rebind("BanqueService")` → `orb.run()`.

## Étape 3 : client
1. Projet `TP6_CorbaBanque_Client`.
2. Copier `Banque.idl` et `jndi.properties` dans `src`.
3. `idlj -fall -v Banque.idl` dans `src` du client.
4. `corbaClient.BanqueClient` : propriétés JNDI → `lookup("BanqueService")` → `IBanqueRemoteHelper.narrow(...)` → appel de chaque méthode via le Stub.

## Étape 4 : exécution (dans cet ordre)
1. Annuaire de noms : `tnameserv` (port 900 par défaut)
2. Exécuter `BanqueServer`
3. Exécuter `BanqueClient`

Sortie attendue côté client :
```
getCompte(1) -> code=1, solde=1250.0
Liste des comptes :
  code=1, solde=1250.0
  code=2, solde=400.0
conversion(500 EUR) = 1700.0 DT
```
> 📷 *Captures : tnameserv, serveur, client.*

## Synthèse
CORBA sépare la définition du service (IDL, indépendante du langage) de son implémentation. `idlj` génère le Stub (côté client) et le Skeleton/POA (côté serveur). Le serveur enregistre la référence de son servant dans le Naming Service ; le client la récupère via JNDI, la convertit en `IBanqueRemote` avec `narrow` et appelle les méthodes comme s'il s'agissait d'un objet local, l'ORB gérant la communication.

## Ligne de commande (JDK 8)
```bash
tnameserv                                   # terminal 1 (port 900)
cd TP6_CorbaBanque_Server/src && idlj -fall -v Banque.idl && cd ../..
cd TP6_CorbaBanque_Client/src && idlj -fall -v Banque.idl && cd ../..
mkdir -p srv_bin cli_bin
javac -d srv_bin $(find TP6_CorbaBanque_Server/src -name '*.java')
javac -d cli_bin $(find TP6_CorbaBanque_Client/src -name '*.java')
cp TP6_CorbaBanque_Server/src/jndi.properties srv_bin/
cp TP6_CorbaBanque_Client/src/jndi.properties cli_bin/
java -cp srv_bin corbaServer.BanqueServer   # terminal 2
java -cp cli_bin corbaClient.BanqueClient   # terminal 3
```
(Sous Windows, ne pas utiliser `$(find ...)` : compiler depuis l'IDE.)
