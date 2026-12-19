# Order Management API

Backend REST sviluppato con **Java 25 e Spring Boot 4.1.1** per la gestione di utenti, ordini e documenti, con autenticazione JWT, autorizzazione basata sulla proprietà delle risorse e persistenza su database relazionale e NoSQL.

## Tecnologie utilizzate

| Tecnologia | Utilizzo |
|---|---|
| Java 25 | Linguaggio di programmazione |
| Spring Boot 4.1.1 | Framework applicativo |
| Spring Web MVC | Esposizione API REST |
| Spring Data JPA / Hibernate | Persistenza relazionale |
| PostgreSQL 16 | Database relazionale |
| MongoDB 8.0 | Database NoSQL |
| Docker Compose | Gestione dei servizi containerizzati |
| MapStruct | Mapping tra Entity e DTO |
| Bean Validation | Validazione dei dati |
| Flyway | Versionamento e migrazione dello schema database |
| RestClient | Comunicazione HTTP con servizi esterni |
| Spring Security | Autenticazione e autorizzazione |
| JWT | Autenticazione stateless |
| BCrypt | Hashing delle password |
| Springdoc OpenAPI | Documentazione API |
| JUnit 5 | Test automatici |
| Mockito | Mocking e unit testing |
| MockServer | Simulazione di servizi HTTP esterni |
| Testcontainers | Test di integrazione con container reali |

## Funzionalità principali

- Gestione degli utenti.
- Gestione degli ordini.
- Gestione dei documenti associati agli ordini.
- Gestione dei passaggi di stato dei documenti.
- Consultazione dello storico delle transizioni di stato.
- Autenticazione tramite JWT.
- Autorizzazione basata sulla proprietà degli ordini.
- Validazione dei dati in ingresso.
- Gestione centralizzata delle eccezioni.
- Integrazione con servizi esterni tramite HTTP.

## Architettura applicativa

Il progetto adotta un'architettura a livelli, separando le responsabilità applicative.

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
Database
```

I principali livelli sono:

- **Controller:** espongono gli endpoint REST e gestiscono le richieste HTTP.
- **Service:** implementano la logica di business.
- **Repository:** gestiscono l'accesso ai dati.
- **DTO:** definiscono i modelli di richiesta e risposta.
- **Mapper:** effettuano la conversione tra Entity e DTO tramite MapStruct.
- **Security:** gestisce autenticazione e autorizzazione.

## Persistenza dei dati

L'applicazione utilizza due sistemi di persistenza:

### PostgreSQL 16

Database relazionale utilizzato per la gestione dei dati strutturati e delle relazioni tra le entità applicative.

L'accesso ai dati avviene tramite Spring Data JPA e Hibernate.

Le modifiche allo schema vengono gestite attraverso Flyway, che consente di versionare ed eseguire le migrazioni del database.

### MongoDB 8.0

Database NoSQL utilizzato per la gestione dello storico documentale e delle transizioni di stato associate agli ordini.

## Sicurezza

La sicurezza degli endpoint REST è gestita tramite Spring Security.

Le funzionalità implementate comprendono:

- Autenticazione stateless tramite JWT.
- Hashing delle password tramite BCrypt.
- Protezione degli endpoint REST.
- Autorizzazione basata sulla proprietà delle risorse.
- Controllo degli accessi tramite `@PreAuthorize`.
- Gestione delle risposte HTTP di sicurezza.

### Controllo della proprietà degli ordini

L'accesso alle risorse viene verificato attraverso controlli personalizzati.

Esempio:

```java
@PreAuthorize("@ordineSecurity.isOwner(#id, authentication)")
@GetMapping("/{id}/storico")
public ResponseEntity<List<DocumentOrdineResponse>> storico(
        @PathVariable Long id) {

    List<DocumentOrdineResponse> documents = service.storico(id);
    return ResponseEntity.ok(documents);
}
```

L'accesso allo storico documentale viene consentito solamente all'utente proprietario dell'ordine.

## Storico documentale

Il sistema consente di tracciare i passaggi di stato dei documenti associati agli ordini.

Lo storico permette di consultare le transizioni di stato, mantenendo la tracciabilità delle modifiche nel tempo.

## Testing

La strategia di testing comprende:

- **JUnit 5:** test unitari.
- **Mockito:** simulazione delle dipendenze.
- **MockServer:** simulazione delle comunicazioni HTTP con servizi esterni.
- **Testcontainers:** test di integrazione con infrastruttura containerizzata.

## Docker Compose

I servizi infrastrutturali vengono gestiti tramite Docker Compose.

Sono previsti:

- PostgreSQL 16.
- MongoDB 8.0.

Avvio dei servizi:

```bash
docker compose up -d
```

Arresto dei servizi:

```bash
docker compose down
```

## Documentazione API

La documentazione degli endpoint REST è generata tramite Springdoc OpenAPI.

La Swagger UI consente di consultare gli endpoint disponibili e testare le richieste API.

## Avvio del progetto

1. Clonare il repository.
2. Avviare PostgreSQL e MongoDB tramite Docker Compose.
3. Configurare le proprietà applicative e le credenziali JWT.
4. Avviare l'applicazione Spring Boot.

Le migrazioni del database relazionale vengono gestite automaticamente da Flyway secondo la configurazione applicativa.

## Gestione degli errori

L'applicazione utilizza una gestione centralizzata delle eccezioni, con risposte JSON strutturate.

| Codice HTTP | Descrizione |
|---|---|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |
