# WorkFlow Manager

WorkFlow Manager è un'applicazione backend sviluppata con Spring Boot e PostgreSQL per la gestione di clienti, prodotti, materiali, ordini di lavorazione e preventivi all'interno di un'attività di lavorazione galvanica.

L'applicazione mette a disposizione REST API, un sistema di autenticazione basato su JWT, autorizzazioni differenziate in base ai ruoli degli utenti e calcoli automatici per la generazione dei preventivi.

## Technologies

- Java 21
- Spring Boot 4.2.1
- Spring Data JPA
- Hibernate
- PostgreSQL
- Spring Security
- JSON Web Token (JWT)
- Maven

## Main Features

### User Management and Security

- Registrazione e autenticazione degli utenti.
- Generazione e validazione dei token JWT.
- Crittografia delle password tramite BCrypt.
- Controllo degli accessi basato sui ruoli.
- Tre ruoli utente: ADMIN, MANAGER e OPERATOR.
- Gestione del profilo utente e caricamento della foto profilo.

### Customer Management

- Registrazione e gestione dei clienti.
- Ricerca dei clienti e controllo dei duplicati.

### Product and Material Management

- Gestione dei prodotti e delle categorie.
- Gestione del catalogo dei materiali.
- Validazione di SKU e categorie.

### Work Order Management

- Creazione, modifica ed eliminazione degli ordini di lavorazione.
- Associazione degli ordini ai clienti.
- Calcolo automatico delle date di consegna.
- Filtri per stato, cliente e data.
- Ordinamento dinamico dei risultati.
- Statistiche sugli ordini e calcolo degli importi totali.

### Quotation Management

- Creazione e gestione dei preventivi.
- Aggiunta e rimozione degli articoli dai preventivi.
- Calcolo automatico dei costi dei materiali, della manodopera e dei costi aggiuntivi.
- Margine di profitto configurabile.
- Applicazione automatica di una maggiorazione del 13% sui costi dei metalli preziosi.
- Emissione, accettazione e rifiuto dei preventivi.

### Additional Features

- Gestione delle notifiche.
- Gestione delle lavorazioni e del controllo qualità.
- Integrazione con API esterne per il recupero delle festività italiane e dei prezzi dei metalli preziosi.

## Database

L'applicazione utilizza PostgreSQL come database e Spring Data JPA per la gestione della persistenza dei dati.

Il database comprende entità dedicate a utenti, clienti, prodotti, categorie, materiali, ordini di lavorazione, preventivi, notifiche e lavorazioni.

Il modello delle lavorazioni implementa una struttura di ereditarietà utilizzando la strategia JOINED.

## Requirements

Prima di avviare l'applicazione, assicurarsi di avere installato:

- Java JDK 21.
- PostgreSQL.
- Git (opzionale).

## Database Configuration

Creare un database PostgreSQL denominato:

`workflow_manager`

Configurare le credenziali di accesso al database utilizzando le variabili d'ambiente.

L'applicazione richiede la seguente variabile:

`DB_PASSWORD`

La connessione al database è configurata nel file:

`src/main/resources/application.properties`

## Running the Application

Clonare il repository:

```bash
git clone https://github.com/DDonoDD/workflow-manager.git
```

Aprire la cartella del progetto:

```bash
cd workflow-manager
```

Impostare la variabile d'ambiente contenente la password del database.

PowerShell:

```powershell
$env:DB_PASSWORD="your_database_password"
```

Avviare l'applicazione utilizzando Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

Il backend sarà disponibile localmente all'indirizzo:

`http://localhost:8080`

## API Authentication

La maggior parte degli endpoint dell'applicazione richiede un token JWT valido.

Per accedere agli endpoint protetti:

1. Registrare un utente oppure effettuare il login.
2. Recuperare il token JWT.
3. Inserire il token nell'header Authorization della richiesta.

Esempio:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

I permessi di accesso dipendono dal ruolo assegnato all'utente.

## API Testing

Le REST API possono essere testate utilizzando Postman.

Le richieste devono includere l'HTTP method appropriato, l'endpoint, il request body e il token di autenticazione, quando richiesto.

## Project Structure

```text
workflow-manager/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── it/workflowmanager/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       └── integration/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── uploads/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Author

Progetto realizzato come lavoro finale del percorso di studi in Computer Engineering and Artificial Intelligence presso EPICODE.