# ProxiBanque — TRUONG & TEMIZ

API REST Spring Boot qui gère le SI de la banque ProxiBanque : agences, conseillers, clients, comptes, cartes et virements.

**Lancer :** `./mvnw spring-boot:run`, puis l'API répond sur `http://localhost:8080/api` (base H2 en mémoire).

**Architecture :** controller → service (interfaces + `impl/`) → repository → entity, avec des DTO, des mappers et un `GlobalExceptionHandler`.

## Ce qu'on a fait
- **Agence** : création, affectation du gérant (1 par agence) et des conseillers, affectation des clients (10 max par conseiller)
- **Clients** : création avec ouverture automatique d'un compte courant, consultation, liste par conseiller, modification, suppression (refusée si un compte n'est pas à 0 ; sinon comptes supprimés et cartes désactivées)
- **Comptes / cartes** : ouverture d'un compte courant (découvert 1000 €) ou épargne (3 %), fermeture d'un compte soldé, association et désactivation d'une carte Visa Electron ou Premier
- **Virements** : de compte à compte (contrôle du solde et du découvert, transaction atomique), historique par compte et par client

**Pas fait :** la simulation de crédit (conso et immobilier).

## Tester
```bash
URL=http://localhost:8080/api; H='Content-Type: application/json'
curl -X POST $URL/conseillers -H "$H" -d '{"nom":"Durand","prenom":"Lea"}'
curl -X POST $URL/conseillers/1/clients -H "$H" -d '{"nom":"Dupont","prenom":"Marie","codePostal":"75001"}'
curl -X POST "$URL/clients/1/comptes?type=EPARGNE"
curl -X POST $URL/comptes/1/cartes -H "$H" -d '{"type":"VISA_PREMIER"}'
curl -X POST $URL/virements -H "$H" -d '{"compteDebitId":1,"compteCreditId":2,"montant":100}'
curl $URL/comptes/1/virements
curl -X DELETE $URL/comptes/2
```
Les erreurs renvoient 400 (données invalides), 404 (introuvable) ou 422 (règle métier non respectée).

Nous avons utilisé une IA générative (Claude) pour gagner en efficacité sur deux points :

- **Les tests** : les commandes `curl` et les scénarios de test de l'API ont été générés avec l'IA.
- **La structure du projet** : le découpage en couches a été proposé par l'IA, en particulier la séparation entre les interfaces de service et leurs implémentations, d'où le sous-package `service/impl/`.
- **La génération du README**
- **ExceptionHandler** : nous avons généré le fichier GlobalExceptionHandler pour pouvoir tout regrouper facilement.
- **Les serviceImplementations** : nous avons eu de l'aide de Claude pour avoir une base des fichiers.

La modélisation, les règles métier et la vérification du fonctionnement ont été faites et testées par l'équipe.