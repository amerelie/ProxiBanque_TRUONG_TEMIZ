# ProxiBanque — ProxiBanqueSI

Projet Java / Spring Boot réalisé par **TRUONG** et **TEMIZ**.

ProxiBanqueSI est le système d'information de la banque ProxiBanque. Il permet aux conseillers clientèle de gérer leurs clients, leurs comptes, leurs cartes bancaires et leurs virements. Il est exposé sous forme d'API REST.

---

## Stack technique

- Java 21+ / Spring Boot
- Spring Web, Spring Data JPA, Bean Validation
- Lombok
- Base H2 (en mémoire)
- Maven

## Lancer le projet

```bash
./mvnw spring-boot:run
```

Ou bien lancer `ProxiBanqueApplication` depuis IntelliJ.

L'API est disponible sur `http://localhost:8080/api`.
La console H2 est sur `http://localhost:8080/h2-console` (JDBC URL : `jdbc:h2:mem:proxibanque`).

Configuration minimale (`src/main/resources/application.properties`) :

```properties
spring.datasource.url=jdbc:h2:mem:proxibanque
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
server.error.include-stacktrace=never
```

---

## Architecture en couches

```
org.formation.proxibanque
├── controller      Routes REST, ne manipulent que des DTO
├── dto             Objets échangés avec l'API (records)
├── entity          Entités JPA (+ enums/)
├── exception       Exceptions métier + GlobalExceptionHandler
├── mapper          Conversion entités <-> DTO
├── repository      Accès aux données (Spring Data JPA)
└── service         Interfaces des services
    └── impl        Implémentations (logique métier, transactions)
```

Le flux d'un appel est le suivant : **Controller → Service (interface) → ServiceImpl → Repository → Entity**.

---

## Fonctionnalités

| Fonctionnalité | Statut |
|---|---|
| Organisation de l'agence | ✅ Implémentée |
| Gestion des clients | ✅ Implémentée |
| Comptes et cartes | ✅ Implémentée |
| Virements et historique | ✅ Implémentée |
| Simulation de crédits (conso et immobilier) | ❌ Non implémentée |

Toutes les fonctionnalités prévues ont été implémentées, **sauf la simulation de crédits** (consommation et immobilier).

### 1. Organisation de l'agence
- Créer une agence (identifiant de 5 caractères alphanumériques généré automatiquement, date de création)
- Affecter un gérant à une agence (un seul gérant par agence ; un gérant ne dirige qu'une seule agence)
- Affecter des conseillers à une agence
- Affecter un client à un conseiller (**10 clients maximum** par conseiller)
- Créer, lister et supprimer des gérants et des conseillers (un conseiller qui a encore des clients ne peut pas être supprimé)

### 2. Gestion des clients
- Créer un client et l'affecter à un conseiller : **un compte courant est ouvert automatiquement**
- Consulter un client
- Lister les clients d'un conseiller
- Modifier les informations d'un client
- Supprimer un client : ses comptes sont supprimés et ses cartes désactivées. La suppression est **refusée si un compte est créditeur ou débiteur**.

### 3. Comptes et cartes
- Ouvrir un compte courant (découvert autorisé de 1000 €) ou un compte épargne (taux de 3 %). Un seul compte de chaque type par client.
- Consulter les comptes d'un client
- Associer une carte (Visa Electron ou Visa Premier). Une carte ne peut être associée qu'à un compte courant.
- Désactiver une carte
- Fermer un compte sans supprimer le client. C'est **refusé si le compte n'est pas soldé** (solde différent de 0).

### 4. Virements
- Virement de compte à compte :
    - le montant doit être positif, avec 2 décimales maximum ;
    - les deux comptes doivent être différents ;
    - le solde disponible doit être suffisant (solde + découvert pour un compte courant, solde seul pour un compte épargne).
- L'opération est transactionnelle : le débit et le crédit sont faits en une seule fois, ou pas du tout. Les deux comptes sont verrouillés pendant le virement.
- Historique des virements par compte et par client. L'historique est conservé même après la fermeture d'un compte ou la suppression d'un client.

### Codes d'erreur

| Code | Cas |
|---|---|
| 400 | Données invalides (champ manquant, format, valeur d'enum inconnue) |
| 404 | Ressource introuvable |
| 422 | Règle métier non respectée (limite de 10 clients, solde insuffisant, compte non soldé…) |

---

## Routes de l'API

| Méthode | Route | Description |
|---|---|---|
| POST | `/api/agences` | Créer une agence |
| GET | `/api/agences`, `/api/agences/{id}` | Lister / consulter les agences |
| PUT | `/api/agences/{id}/gerant/{gerantId}` | Affecter le gérant |
| PUT | `/api/agences/{id}/conseillers/{conseillerId}` | Affecter un conseiller |
| POST / GET | `/api/gerants` | Créer / lister les gérants |
| DELETE | `/api/gerants/{id}` | Supprimer un gérant |
| POST / GET | `/api/conseillers` | Créer / lister les conseillers |
| GET / DELETE | `/api/conseillers/{id}` | Consulter / supprimer un conseiller |
| PUT | `/api/conseillers/{id}/clients/{clientId}` | Affecter un client à un conseiller |
| POST | `/api/conseillers/{id}/clients` | Créer un client (avec compte courant automatique) |
| GET | `/api/conseillers/{id}/clients` | Lister les clients d'un conseiller |
| GET / PUT / DELETE | `/api/clients/{id}` | Consulter / modifier / supprimer un client |
| POST | `/api/clients/{id}/comptes?type=COURANT\|EPARGNE` | Ouvrir un compte |
| GET | `/api/clients/{id}/comptes` | Comptes d'un client |
| GET / DELETE | `/api/comptes/{id}` | Consulter / fermer un compte |
| POST | `/api/comptes/{id}/cartes` | Associer une carte |
| GET | `/api/clients/{id}/cartes`, `/api/cartes/{id}` | Consulter les cartes |
| PUT | `/api/cartes/{id}/desactiver` | Désactiver une carte |
| POST | `/api/virements` | Effectuer un virement |
| GET | `/api/comptes/{id}/virements` | Historique d'un compte |
| GET | `/api/clients/{id}/virements` | Historique d'un client |

---

## Tester l'API (curl)

À lancer dans Git Bash, **sur une base vide** (redémarrer l'application avant). Les identifiants indiqués correspondent à l'ordre d'exécution ci-dessous. Il faut taper les variables à la main pour éviter des caractères parasites (`\r`).

```bash
URL=http://localhost:8080/api
H='Content-Type: application/json'
c() { curl -s -w "  [%{http_code}]\n" "$@"; }
```

### 1. Organisation de l'agence
```bash
c -X POST $URL/gerants -H "$H" -d '{"nom":"Martin","prenom":"Paul"}'          # gérant 1      [201]
c -X POST $URL/conseillers -H "$H" -d '{"nom":"Durand","prenom":"Lea"}'       # conseiller 1  [201]
c -X POST $URL/conseillers -H "$H" -d '{"nom":"Petit","prenom":"Hugo"}'       # conseiller 2  [201]

AG=$(curl -s -X POST $URL/agences | grep -o '"id":"[A-Z0-9]\{5\}"' | head -1 | cut -d'"' -f4 | tr -d '\r\n ')
echo "[$AG]"

c -X PUT $URL/agences/$AG/gerant/1                                             # [200]
c -X PUT $URL/agences/$AG/conseillers/1                                        # [200]
c -X PUT $URL/agences/$AG/conseillers/2                                        # [200]
c $URL/agences/$AG                                                             # gérant + 2 conseillers
```

### 2. Gestion des clients
```bash
c -X POST $URL/conseillers/1/clients -H "$H" -d '{"nom":"Dupont","prenom":"Marie","adresse":"12 rue de Rivoli","codePostal":"75001","ville":"Paris","telephone":"0612345678"}'   # client 1 + compte 1  [201]
c -X POST $URL/conseillers/1/clients -H "$H" -d '{"nom":"Leroy","prenom":"Tom","codePostal":"92100","ville":"Boulogne"}'                                                     # client 2 + compte 2  [201]

c $URL/clients/1                                                               # [200]
c $URL/conseillers/1/clients                                                   # 2 clients
c -X PUT $URL/clients/2 -H "$H" -d '{"nom":"Leroy","prenom":"Thomas","codePostal":"75016","ville":"Paris"}'   # [200]
c -X PUT $URL/conseillers/2/clients/2                                          # client 2 -> conseiller 2  [200]

c -X POST $URL/conseillers/1/clients -H "$H" -d '{"nom":"X","prenom":"Y","codePostal":"123"}'   # [400] code postal invalide
c $URL/clients/999                                                             # [404]
```

### 3. Comptes et cartes
```bash
c -X POST "$URL/clients/1/comptes?type=EPARGNE"                                # compte épargne 3  [201]
c $URL/clients/1/comptes

c -X POST $URL/comptes/1/cartes -H "$H" -d '{"type":"VISA_PREMIER"}'           # carte 1  [201]
c -X POST $URL/comptes/2/cartes -H "$H" -d '{"type":"VISA_ELECTRON"}'          # carte 2  [201]
c -X PUT $URL/cartes/2/desactiver                                              # active:false  [200]
c $URL/clients/1/cartes

c -X POST "$URL/clients/1/comptes?type=EPARGNE"                                # [422] épargne déjà ouvert
c -X POST "$URL/clients/1/comptes?type=LIVRET"                                 # [400] type invalide
c -X POST $URL/comptes/3/cartes -H "$H" -d '{"type":"VISA_ELECTRON"}'          # [422] carte sur un compte épargne
c -X POST $URL/comptes/1/cartes -H "$H" -d '{"type":"MASTERCARD"}'             # [400] type de carte invalide
```

### 4. Virements et historique
```bash
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":2,"montant":250.50,"libelle":"Loyer"}'   # [201]
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":3,"montant":100}'                        # [201]

c $URL/clients/1/comptes                       # compte 1 = -350.5, compte 3 = 100
c $URL/comptes/1/virements                     # historique du compte
c $URL/clients/1/virements                     # historique du client

c -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":2,"montant":700}'      # [422] découvert dépassé
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":3,"compteCreditId":1,"montant":150}'      # [422] épargne sans découvert
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":1,"montant":10}'       # [422] même compte
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":2,"montant":-5}'       # [400] montant négatif
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":2,"montant":10.555}'   # [400] 3 décimales
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":99,"montant":10}'      # [404]
```

### 5. Fermeture de compte et suppression de client
```bash
c -X DELETE $URL/clients/1                     # [422] compte débiteur
c -X DELETE $URL/comptes/3                     # [422] compte créditeur

c -X POST $URL/virements -H "$H" -d '{"compteDebitId":3,"compteCreditId":1,"montant":100}'
c -X POST $URL/virements -H "$H" -d '{"compteDebitId":2,"compteCreditId":1,"montant":250.50}'   # tous les comptes à 0

c -X DELETE $URL/comptes/3                     # [204] compte fermé, client conservé
c $URL/clients/1

c -X DELETE $URL/clients/1                     # [204]
c $URL/cartes/1                                # carte désactivée
c $URL/comptes/2/virements                     # historique conservé
```

### 6. Limite des 10 clients et suppression d'employés
```bash
for i in $(seq 1 11); do
  curl -s -o /dev/null -w "client $i -> %{http_code}\n" -X POST $URL/conseillers/1/clients -H "$H" \
    -d "{\"nom\":\"Test$i\",\"prenom\":\"Bob\"}"
done                                           # 1 à 10 -> 201, 11 -> 422

c -X DELETE $URL/conseillers/1                 # [422] le conseiller a encore des clients
c -X DELETE $URL/gerants/1                     # [204]
c $URL/agences/$AG                             # gerant: null
```

---

## Transparence sur l'usage de l'IA

Nous avons utilisé une IA générative (Claude) pour gagner en efficacité sur deux points :

- **Les tests** : les commandes `curl` et les scénarios de test de l'API ont été générés avec l'IA.
- **La structure du projet** : le découpage en couches a été proposé par l'IA, en particulier la séparation entre les interfaces de service et leurs implémentations, d'où le sous-package `service/impl/`.
- **La génération du README** 
- **ExceptionHandler** : nous avons généré le fichier GlobalExceptionHandler pour pouvoir tout regrouper facilement.
- **Les serviceImplementations** : nous avons eu de l'aide de Claude pour avoir une base des fichiers.

La modélisation, les règles métier et la vérification du fonctionnement ont été faites et testées par l'équipe.