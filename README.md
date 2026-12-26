# WorkFlow Manager

Ho realizzato questo backend per il progetto finale di Backend Programming di EPICODE. Ho scelto la galvanica perché è il settore in cui lavoro. Volevo seguire un ordine di un cliente, dalle lavorazioni sui singoli articoli fino al controllo qualità, e poter preparare un preventivo tenendo conto del prezzo dei metalli.

Il progetto espone API REST. Per provarle uso la [collection Postman](./WorkFlow_Manager_Backend_API.postman_collection.json) inclusa nel repository.

## Avvio in locale

Servono Java JDK 21 e PostgreSQL. Il progetto include il Maven Wrapper. Per scaricare le dipendenze e interrogare le API esterne serve una connessione a Internet.

In PowerShell scarico il progetto e apro la sua cartella.

```powershell
git clone https://github.com/DDonoDD/workflow-manager.git
Set-Location workflow-manager
```

In pgAdmin o psql, con una connessione al database di servizio `postgres`, creo il database una sola volta.

```sql
CREATE DATABASE workflow_manager;
```

La configurazione in [application.properties](./src/main/resources/application.properties) usa PostgreSQL su `localhost:5432` con utente `postgres`. Se uso un altro utente o una porta diversa, adatto la configurazione. Hibernate crea e aggiorna le tabelle all'avvio con `ddl-auto=update`.

### Variabili d'ambiente

| Variabile | A cosa serve |
| --- | --- |
| `DB_PASSWORD` | Password dell'utente PostgreSQL |
| `JWT_SECRET` | Chiave in Base64 che il backend usa per firmare e verificare i token |

Nella cartella del progetto eseguo questi comandi in una sola finestra PowerShell. Inserisco la password di PostgreSQL quando richiesto. Lo script genera una chiave locale se la variabile non è già impostata.

```powershell
$dbPassword = Read-Host "Password PostgreSQL" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $dbPassword).Password
if (-not $env:JWT_SECRET) {
    $key = New-Object byte[] 64
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($key)
    $rng.Dispose()
    $env:JWT_SECRET = [Convert]::ToBase64String($key)
}
.\mvnw.cmd spring-boot:run
```

L'indirizzo di base è `http://localhost:8080`. Lascio aperto il terminale mentre uso Postman. Le variabili impostate così durano per la sessione PowerShell. Se cambio chiave devo rifare il login.

## Prima prova con Postman

Importo il JSON con **Import**. Le richieste sono divise per argomento e le invio singolarmente. Alcune eliminano dati e altre servono a mostrare come risponde il server a un errore.

### Creazione degli utenti di prova

1. Su un database di prova vuoto apro **Authentication** e invio una volta **Register**, **Register Manager** e **Register Admin**. Le password negli esempi servono solo per la dimostrazione locale.
2. Tutti e tre gli utenti nascono come `OPERATOR`. Per preparare gli altri due ruoli, mi collego al database locale `workflow_manager` e, solo per questi account appena creati, eseguo il seguente SQL.

```sql
UPDATE users SET role = 'ADMIN'
WHERE email = 'admin@test.it' AND role = 'OPERATOR';

UPDATE users SET role = 'MANAGER'
WHERE email = 'laura.manager@test.it' AND role = 'OPERATOR';

SELECT id, email, role FROM users
WHERE email IN ('admin@test.it', 'laura.manager@test.it', 'mario.rossi@test.it');
```

3. Invio **Login Admin** e controllo che la risposta riporti `ADMIN`. Per cambiare utente uso **Login Manager** o **Login Operator**. Se il database contiene già account di prova, adeguo le credenziali agli utenti esistenti.
4. Dopo il login Postman salva il JWT nella variabile del ruolo e in `active_token`. Le richieste protette usano automaticamente `Bearer {{active_token}}`. Il token dura un'ora. Per cambiare il ruolo di un altro utente posso usare **Change Role** come amministratore.

| Ruolo | Esempi di accesso |
| --- | --- |
| OPERATOR | Lavorazioni, materiali e materiali associati alle lavorazioni |
| MANAGER | Anche clienti, categorie, prodotti, ordini, righe e preventivi |
| ADMIN | Anche gestione degli utenti, cambio ruolo e caricamento della foto profilo |

Per vedere la differenza tra i permessi provo **Get All Users** con un amministratore e poi con un operatore. Mi aspetto rispettivamente `200` e `403`. Una richiesta protetta senza token valido riceve `401`.

### Un esempio di ordine

1. Accedo come amministratore e creo un cliente, una categoria e un prodotto associato alla categoria.
2. Con **Create Work Order** indico il cliente, la data e i giorni lavorativi. Il backend usa il calendario delle festività italiane di Nager.Date per calcolare la consegna.
3. Con **Create Order Item** associo all'ordine un prodotto e una quantità. Il totale dipende dalle righe dell'ordine.
4. In **Work Items** posso aggiungere una lavorazione galvanica con metallo e spessore oppure un controllo qualità con esito e nome dell'ispettore. In **Materials** e **Work Item Materials** gestisco i materiali e le quantità associate.
5. In **Work Orders - Advanced Queries** posso filtrare per cliente, stato, date o importo, combinare stato e cliente, ordinare i risultati e vedere conteggi e totali.

Gli ID numerici sono esempi. Prima di inviare una richiesta controllo nell'URL, nei parametri e nel corpo che gli ID corrispondano ai dati creati. Per le prove su un singolo utente, **Create User** salva il suo ID in `test_user_id`.

### Un esempio di preventivo

1. Invio **Create Quote Draft** con un cliente esistente e una data di scadenza valida. Sono parametri nell'URL. Postman salva l'ID in `quote_id`.
2. Aggiungo almeno una riga. **Add Gold Item** usa la quotazione esterna dell'oro. **Add Catalog Material** richiede un materiale presente in catalogo con unità di misura `g`. L'ultima riga inserita viene salvata in `quote_item_id`.
3. Controllo il totale con **Get Quote After Item**. Posso cambiare il margine con **Recalculate Quote - 30% Margin** mentre il preventivo è in bozza.
4. Invio **Issue Quote**. Per accettare il preventivo inserisco il suo ID in `quote_id_to_accept` e uso **Accept Quote**. Per provare **Reject Quote** preparo un secondo preventivo emesso e imposto `quote_id_to_reject`.

Per oro e palladio il servizio salva il prezzo al grammo al momento della richiesta e applica una maggiorazione del **13%** al costo del metallo. Per i materiali di catalogo usa il costo registrato senza questa maggiorazione. Il costo industriale comprende anche manodopera, energia e costi aggiuntivi.

Il margine predefinito è il **25% sul prezzo di vendita**. Ad esempio, con un costo industriale di 75 € il prezzo finale è 75 / 0,75 = 100 €.

### Altre funzionalità

- **Notifications** permette di consultare le notifiche, filtrare quelle da leggere e segnarle come lette.
- **External APIs** contiene le richieste per festività, calcolo della consegna e quotazioni di oro e palladio.
- **Profile Photo** permette all'amministratore di aggiornare la foto di un utente. Scelgo l'ID nell'URL e allego un JPG, PNG o WEBP nel campo `file` di **Body → form-data**. Uso un'immagine sotto i 5 MB perché anche la richiesta completa ha un limite di 5 MB. Il backend crea la cartella `uploads/profile-photos` al primo caricamento. Per vedere la foto aggiungo il percorso restituito all'indirizzo di base.

## Organizzazione del codice

Ho usato Spring Boot, Spring Data JPA, Hibernate e PostgreSQL. I controller ricevono le richieste, i service applicano le regole del gestionale e i repository accedono al database. I DTO definiscono i dati in ingresso e in uscita. Per la validazione uso Jakarta Validation. Il gestore centralizzato degli errori restituisce stato, descrizione, messaggio e data per gli errori gestiti, come dati non validi, risorse assenti e conflitti.

Ho usato l'ereditarietà JPA con strategia `JOINED`. La classe `WorkItem` contiene i dati comuni. `PlatingWorkItem` aggiunge metallo e spessore, mentre `QualityControlWorkItem` aggiunge esito, ispettore e note.

Spring Security gestisce l'accesso tramite JWT senza sessione sul server. Le password sono salvate come hash BCrypt.
