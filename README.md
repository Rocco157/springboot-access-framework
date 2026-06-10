# Keycloak User & Permission Framework

Backend Spring Boot per la gestione di anagrafiche, profili applicativi, tipi utente, permessi e integrazione con Keycloak, progettato come mini-framework estendibile per il controllo accessi applicativo.

## Obiettivo

Il progetto implementa una base tecnica concreta per separare in modo chiaro:

- `Anagrafica`: persona censita nel sistema
- `UserProfile`: accesso applicativo associato alla persona
- `TipoUtente`: categoria funzionale applicativa
- `Permesso`: capability atomica applicativa
- `TipoUtentePermesso`: relazione tra tipi utente e permessi

L’idea centrale è che **Keycloak gestisce identità e autenticazione**, mentre il backend **risolve autorizzazioni e permessi dal modello dati locale**.

## Architettura

Il progetto è organizzato con una struttura pulita e facilmente estendibile:

```text
com.example.accessframework
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
└── service
```

Scelte architetturali principali:

- separazione tra dati anagrafici e identità autenticata
- controller sottili e logica applicativa nei service
- permessi applicativi modellati su database, non hardcoded nei controller
- integrazione con Keycloak incapsulata in un servizio dedicato
- compensazione in caso di errore dopo la creazione dell’utente su Keycloak

## Tecnologie

- Java
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- OAuth2 Resource Server
- Keycloak Admin Client
- PostgreSQL
- Swagger / OpenAPI
- Lombok
- Docker

## Funzionalità implementate

- Creazione e gestione anagrafiche
- Abilitazione accesso applicativo a partire da un’anagrafica
- Creazione utente reale su Keycloak
- Assegnazione utente a gruppo Keycloak
- Persistenza locale del `UserProfile`
- Bootstrap iniziale di tipi utente e permessi
- Risoluzione dei permessi effettivi dal database locale
- Protezione endpoint tramite permessi applicativi
- Lettura profilo autenticato
- Lettura permessi effettivi dell’utente autenticato
- Gestione errori centralizzata

## Modello di dominio

### Entità principali

- `Anagrafica`
- `UserProfile`
- `TipoUtente`
- `Permesso`
- `TipoUtentePermesso`

### Regole di dominio

- una `Anagrafica` può esistere senza accesso applicativo
- una `Anagrafica` può avere al massimo un solo `UserProfile`
- il `UserProfile` collega il dato locale all’utente Keycloak tramite `keycloakUserId`
- i permessi vengono derivati dal `TipoUtente` tramite tabella di relazione
- gli endpoint protetti usano i permessi applicativi, non controlli rigidi sui ruoli iniziali

## Setup locale

### 1. Avvio Keycloak con Docker

```bash
docker run -d --name keycloak \
  -p 8080:8080 \
  -e KC_BOOTSTRAP_ADMIN_USERNAME=admin \
  -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin \
  quay.io/keycloak/keycloak:latest start-dev
```

### 2. Configurazione Keycloak

Creare nella console admin:

- Realm: `demo-test`
- Client: `demo-backend`
- Gruppi:
  - `ADMIN`
  - `MODERATORE`
  - `UTENTE`

Per il client `demo-backend`:

- Client type: `confidential`
- Service accounts enabled: attivo
- Direct access grants: facoltativo ma utile per i test

Salvare il `client-secret`.

### 3. Configurazione database

Creare un database PostgreSQL, ad esempio:

- database: `access_db`
- username: `postgres`
- password: `postgres`

### 4. Configurazione applicazione

Esempio `application.yml`:

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/access_db
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080/realms/demo-test

keycloak:
  server-url: http://localhost:8080
  realm: demo-test
  client-id: demo-backend
  client-secret: YOUR_SECRET
  admin-username: admin
  admin-password: admin
```

## Avvio progetto

```bash
mvn spring-boot:run
```

L’applicazione sarà disponibile su:

- Backend: `http://localhost:8081`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`

## Seed iniziale

All’avvio vengono inizializzati:

### Tipi utente

- `ADMIN`
- `MODERATORE`
- `UTENTE`

### Permessi

- `ADMIN_REPORT_READ`
- `MODERATION_PENDING_READ`
- `USER_PROFILE_READ`
- `PERMISSIONS_READ`

## Endpoint principali

### Anagrafiche

- `POST /anagrafiche`
- `GET /anagrafiche`
- `GET /anagrafiche/{id}`

### Abilitazione accesso

- `POST /anagrafiche/{id}/abilita-accesso`

Questo endpoint:

1. recupera l’anagrafica
2. verifica l’assenza di un `UserProfile` esistente
3. valida il `TipoUtente`
4. crea l’utente in Keycloak
5. assegna il gruppo Keycloak corrispondente
6. salva il `UserProfile` locale
7. in caso di errore, elimina l’utente Keycloak creato per compensazione

### Profilo e permessi

- `GET /user-profiles/me`
- `GET /permissions/me`

### Endpoint protetti

- `GET /admin/report`
- `GET /moderazione/pending`

## Esempi di test

### Crea anagrafica

```bash
curl -X POST http://localhost:8081/anagrafiche \
  -H "Content-Type: application/json" \
  -d '{
    "nome":"Mario",
    "cognome":"Rossi",
    "email":"mario.rossi@test.it",
    "codiceFiscale":"RSSMRA80A01H501Z"
  }'
```

### Abilita accesso

```bash
curl -X POST http://localhost:8081/anagrafiche/1/abilita-accesso \
  -H "Content-Type: application/json" \
  -d '{
    "username":"mrossi",
    "tipoUtenteCodice":"UTENTE"
  }'
```

### Ottieni token da Keycloak

```bash
curl -X POST "http://localhost:8080/realms/demo-test/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=demo-backend" \
  -d "client_secret=YOUR_SECRET" \
  -d "username=mrossi" \
  -d "password=PASSWORD_SCELTA" \
  -d "grant_type=password"
```

### Profilo autenticato

```bash
curl http://localhost:8081/user-profiles/me \
  -H "Authorization: Bearer TOKEN"
```

### Permessi effettivi

```bash
curl http://localhost:8081/permissions/me \
  -H "Authorization: Bearer TOKEN"
```

### Endpoint admin protetto

```bash
curl http://localhost:8081/admin/report \
  -H "Authorization: Bearer TOKEN"
```

## Sicurezza

Il backend è configurato come **OAuth2 Resource Server** e valida i token JWT emessi da Keycloak.

La sicurezza si basa su due livelli:

- autenticazione: demandata a Keycloak
- autorizzazione applicativa: risolta localmente tramite `UserProfile`, `TipoUtente` e `Permesso`

Questo approccio evita di legare la logica autorizzativa a ruoli hardcoded e rende il modello più estendibile.

## Gestione errori

È presente una gestione centralizzata degli errori per restituire risposte coerenti in caso di:

- risorsa non trovata
- conflitto logico
- accesso non consentito
- fallimento nella sincronizzazione con Keycloak

## Punti di forza del progetto

- chiara separazione del dominio
- integrazione reale con Keycloak
- modello autorizzativo estendibile
- permessi applicativi configurabili via database
- consistenza tra Keycloak e database locale tramite compensazione
- struttura backend facilmente difendibile in sede di colloquio tecnico

## Possibili estensioni

- gestione update/disabilitazione accesso applicativo
- sincronizzazione bidirezionale con Keycloak
- audit trail delle operazioni amministrative
- gestione permessi granulari per area/modulo
- test unitari e integration test
- migrazioni schema con Flyway o Liquibase
- paginazione e filtri sugli endpoint di consultazione

## Frasi chiave di presentazione

- “Sto separando identità autenticata, profilo applicativo e dati anagrafici.”
- “Anagrafica può esistere senza credenziali, quindi non coincide con l’utente autenticato.”
- “TipoUtente e Permesso sono dati configurabili del sistema, non enum rigidi nel codice.”
- “Keycloak gestisce identità e autenticazione, mentre il backend risolve i permessi applicativi dal database locale.”
- “In caso di errore dopo la creazione utente su Keycloak, applico una compensazione per mantenere consistenza.”

