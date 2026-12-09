# CinnamonStichesShop

<p align="center">
  <a href="https://www.unisa.it">
    <img src="logo_unisa.png" alt="Unisa">
  </a>
</p>

<h1 align="center">Cinnamon Stitches Shop</h1>
<p align="center"><em>E-commerce per la vendita di capi e creazioni artigianali lavorate a mano</em></p>

<p align="center">
  <strong>Università degli Studi di Salerno</strong><br>
  Corso di Laurea in Sicurezza Informatica e Tecnologie Cloud<br>
  Software Engineering for Secure Cloud Systems · A.A. 2025/2026
</p>

<p align="center">
  <a href="https://github.com/salvo-sec/CinnamonStichesShop/actions/workflows/pipeline.yml"><img src="https://github.com/salvo-sec/CinnamonStichesShop/actions/workflows/pipeline.yml/badge.svg?branch=main" alt="DevSecOps Pipeline"></a>
  <a href="https://hub.docker.com/r/salvatore01/cinnamon-stitches-shop"><img src="https://img.shields.io/badge/Docker%20Hub-salvatore01%2Fcinnamon--stitches--shop-2496ED?logo=docker&logoColor=white" alt="Docker Hub"></a>
  <a href="https://sonarcloud.io/project/overview?id=salvo-sec_CinnamonStichesShop"><img src="https://sonarcloud.io/api/project_badges/measure?project=salvo-sec_CinnamonStichesShop&metric=alert_status" alt="SonarCloud Quality Gate"></a>
  <a href="https://app.snyk.io"><img src="https://img.shields.io/badge/Snyk-0%20High%20%2F%20Critical-4C4A73?logo=snyk&logoColor=white" alt="Snyk Security"></a>
  <a href="https://dashboard.gitguardian.com"><img src="https://img.shields.io/badge/GitGuardian-0%20Secrets%20Leaked-FF6B6B?logo=gitguardian&logoColor=white" alt="GitGuardian"></a>
</p>

| Risorsa | Link |
| :--- | :--- |
| **Repository GitHub** | [github.com/salvo-sec/CinnamonStichesShop](https://github.com/salvo-sec/CinnamonStichesShop) |
| **Docker Hub** | [hub.docker.com/r/salvatore01/cinnamon-stitches-shop](https://hub.docker.com/r/salvatore01/cinnamon-stitches-shop) |
| **Dashboard SonarCloud** | [sonarcloud.io/project/overview?id=salvo-sec_CinnamonStichesShop](https://sonarcloud.io/project/overview?id=salvo-sec_CinnamonStichesShop) |
| **Report Sicurezza (Docs)** | [`CinnamonStichesShop/docs/GitGuardian/README.md`](CinnamonStichesShop/docs/GitGuardian/README.md) · [`CinnamonStichesShop/docs/Snyk/README.md`](CinnamonStichesShop/docs/Snyk/README.md) · [`CinnamonStichesShop/docs/SonarCloud/README.md`](CinnamonStichesShop/docs/SonarCloud/README.md) |

<table align="center">
  <tr>
    <th>Studente</th>
    <th>Matricola</th>
  </tr>
  <tr>
    <td>Salvatore Colucci</td>
    <td>0522700024</td>
  </tr>
</table>

---

## Indice

1. [Descrizione dell'Applicazione, Stack Tecnologico e System Design](#1-descrizione-dellapplicazione-stack-tecnologico-e-system-design)
  - [1.1 Descrizione dell'Applicazione](#11-descrizione-dellapplicazione)
  - [1.2 Stack Tecnologico](#12-stack-tecnologico)
  - [1.3 System Design — Architettura MVC e Class Diagram](#13-system-design--architettura-mvc-e-class-diagram)
2. [Architettura e Ruoli](#2-architettura-e-ruoli)
  - [2.1 Architettura del Sistema](#21-architettura-del-sistema)
  - [2.2 Ruoli Applicativi](#22-ruoli-applicativi)
  - [2.3 Matrice di Accesso RBAC e Filtri](#23-matrice-di-accesso-rbac-e-filtri)
3. [API Reference](#3-api-reference)
4. [Metodologia e Flusso DevSecOps](#4-metodologia-e-flusso-devsecops)
5. [Sicurezza](#5-sicurezza)
  - [5.1 GitGuardian — Secret Scanning](#51-gitguardian--secret-scanning)
  - [5.2 Snyk — Software Composition Analysis (SCA) & Container Scanning](#52-snyk--software-composition-analysis-sca--container-scanning)
  - [5.3 Test di Sicurezza (JUnit 5 + Mockito + H2)](#53-test-di-sicurezza-junit-5--mockito--h2)
  - [5.4 SonarCloud — Full-Stack SAST, Code Quality & Coverage](#54-sonarcloud--full-stack-sast-code-quality--coverage)
6. [Pipeline CI/CD](#6-pipeline-cicd)
  - [6.1 Architettura e Ordine di Esecuzione](#61-architettura-e-ordine-di-esecuzione)
  - [6.2 Sicurezza della Supply Chain CI/CD](#62-sicurezza-della-supply-chain-cicd)
  - [6.3 Segreti e Variabili di Ambiente](#63-segreti-e-variabili-di-ambiente)
7. [Containerizzazione](#7-containerizzazione)
  - [7.1 Dockerfile Hardened](#71-dockerfile-hardened)
  - [7.2 Docker Compose & Isolamento di Rete](#72-docker-compose--isolamento-di-rete)
  - [7.3 Immagine Pubblicata su Docker Hub](#73-immagine-pubblicata-su-docker-hub)
8. [Conformità OWASP Top 10](#8-conformità-owasp-top-10)
9. [Riepilogo Finale](#9-riepilogo-finale)

---

## 1. Descrizione dell'Applicazione, Stack Tecnologico e System Design

### 1.1 Descrizione dell'Applicazione

**CinnamonStichesShop** (*Cinnamon Stitches — Handmade with love*) è un'applicazione web e-commerce Java EE dedicata alla vendita di capi e prodotti artigianali realizzati all'uncinetto e lavorati a mano. La piattaforma gestisce l'intero ciclo di vita dell'acquisto online, dalla consultazione del catalogo alla gestione della lista desideri, fino al carrello, al checkout e al pannello amministrativo di gestione ordini e inventario.

**Funzionalità principali:**

| Area Funzionale | Descrizione |
| :--- | :--- |
| **Vetrina & Catalogo** | Pagina iniziale con selezione dinamica dei prodotti (`IndexServlet`), catalogo completo (`CatalogoServlet`) con ordinamento per nome e prezzo (`OrdinaElementiServlet`) e verifica disponibilità in tempo reale (`ControllaDisponibilitàServlet`). |
| **Carrello** | Gestione del carrello in sessione (`CarrelloServlet`, `VerificaCarrelloServlet`) con aggiunta articoli, incremento/decremento quantità e svuotamento. |
| **Lista Preferiti** | Salvataggio e rimozione dei prodotti preferiti per l'utente (`PreferitiServlet`, `PreferitiDAO`) con trasferimento diretto nel carrello. |
| **Autenticazione & Profilo** | Registrazione nuovo utente (`RegistrazioneServlet`, `RegistraUtenteServlet`), login con gestione sessione (`LoginServlet`), logout (`LogoutServlet`) e aggiornamento dati anagrafici (`AccountServlet`, `ModificaAccountServlet`). |
| **Ordini & Checkout** | Finalizzazione dell'ordine dal carrello (`EffettuaOrdineServlet`), consultazione dello storico acquisti (`OrdiniServlet`) e dettaglio singolo ordine (`DettagliOrdineServlet`). |
| **Area Amministrativa** | Inserimento nuovi prodotti con upload immagine (`AggiungiProdottoServlet`, `Upload`), modifica catalogo e prezzi (`ModificaProdottoServlet`, `AggiornaProdottoServlet`), monitoraggio e ricerca ordini per utente o ID (`AdminOrdiniServlet`, `CercaOrdiniServlet`, `CercaOrdineIdServlet`). |

### 1.2 Stack Tecnologico

| Tecnologia | Versione | Ruolo nell'Architettura |
| :--- | :---: | :--- |
| **Java (Eclipse Temurin)** | `17` | Linguaggio applicativo e runtime JVM (`maven.compiler.release=17`) |
| **Java Servlet API** | `4.0.1` | Controller HTTP e filtri di autorizzazione (`javax.servlet-api`) |
| **JavaServer Pages (JSP)** | `2.3.3` | Livello di presentazione (`javax.servlet.jsp-api`) |
| **Apache Standard Taglib (JSTL)** | `1.2.5` | Tag library standard per le viste JSP |
| **org.json** | `20260719` | Serializzazione e parsing risposte JSON nelle chiamate asincrone |
| **MySQL Server** | `8.0` | Database relazionale per utenti, prodotti, ordini e preferiti |
| **MySQL Connector/J** | `9.3.0` | Driver JDBC (aggiornato da `9.2.0` per remediation CVE-276 su Snyk) |
| **Apache Tomcat** | `9.0` | Servlet Container (`tomcat:9.0-jdk17-temurin`) |
| **Apache Maven** | `3.9` | Build automation, packaging `.war` e gestione dipendenze |
| **JUnit Jupiter** | `5.10.2` | Framework per unit test, test parametrici e test funzionali |
| **Mockito** | `5.11.0` | Simulazione degli oggetti Servlet (`HttpServletRequest`, `HttpSession`, `FilterChain`) |
| **AssertJ** | `3.25.3` | Asserzioni fluent per i test di sicurezza |
| **H2 Database** | `2.2.224` | Database SQL in-memory per l'esecuzione dei test DAO e Servlet in CI |
| **JaCoCo** | `0.8.12` | Misurazione della code coverage e generazione report XML per SonarCloud |

### 1.3 System Design — Architettura MVC e Class Diagram

L'applicazione adotta il pattern architetturale **MVC (Model-View-Controller)** su tre livelli disaccoppiati:

- **Model (`src/model`):**
  - **Entity / Bean:** `Utente`, `Prodotto`, `Ordine`, `Carrello`, `ProdottoCarrello`, `Preferiti`;
  - **Data Access Object (DAO):** `UtenteDAO`, `ProdottoDAO`, `OrdineDAO`, `PreferitiDAO`;
  - **Infrastruttura e Sicurezza:** `MainContext` (configurazione e gestione delle connessioni JDBC), `Sanitizer` (sanitizzazione dell'input utente contro Cross-Site Scripting) e `Upload` (validazione e salvataggio sicuro dei file immagine caricati dall'amministratore).
- **Controller (`src/control`):**
  - **Filtri di Sicurezza (`control.general`):** `AdminFilter` e `UserFilter` per il controllo centralizzato degli accessi basato sui ruoli;
  - **Servlet Pubbliche e Carrello (`control.general`, `control.Prodotto`):** `IndexServlet`, `AboutServlet`, `LoginServlet`, `LogoutServlet`, `CarrelloServlet`, `VerificaCarrelloServlet`, `CatalogoServlet`, `ControllaDisponibilitàServlet`, `OrdinaElementiServlet`;
  - **Servlet Utente (`control.Utente`):** `AccountServlet`, `RedirectAccount`, `ModificaAccountServlet`, `RegistraUtenteServlet`, `RegistrazioneServlet`, `EffettuaOrdineServlet`, `OrdiniServlet`, `DettagliOrdineServlet`, `PreferitiServlet`;
  - **Servlet Amministrative (`control.Admin`):** `RedirAdminServlet`, `AdminOrdiniServlet`, `CercaOrdiniServlet`, `CercaOrdineIdServlet`, `AggiungiProdottoServlet`, `ModificaProdottoServlet`, `AggiornaProdottoServlet`.
- **View (`WebContent/view`):** 20 pagine JSP (`index.jsp`, `catalogo.jsp`, `carrelloView.jsp`, `login.jsp`, `registrazione.jsp`, `account.jsp`, `modificaAccount.jsp`, `ordini.jsp`, `dettagliOrdine.jsp`, `preferiti.jsp`, `aboutus.jsp`, `amministrazione.jsp`, `aggiungiProdotto.jsp`, `amministraProdotti.jsp`, `modificaProdotto.jsp`, `ordiniAmministratore.jsp`, `amministraUtenti.jsp`, `header.jsp`, `footer.jsp`, `error.jsp`) supportate dai fogli di stile in `WebContent/styles/` e dagli script di validazione in `WebContent/scripts/`.

**Diagramma delle classi principali (Model & Data Access Layer):**

```text
┌──────────────────────┐       ┌──────────────────────┐       ┌──────────────────────┐
│       Utente         │       │      Prodotto        │       │       Ordine         │
├──────────────────────┤       ├──────────────────────┤       ├──────────────────────┤
│ - username: String   │       │ - codice: int        │       │ - id: int            │
│ - password: String   │       │ - nome: String       │       │ - utente: Utente     │
│ - email: String      │       │ - descrizione:String │       │ - data: Date         │
│ - nome: String       │       │ - costo: double      │       │ - totale: double     │
│ - cognome: String    │       │ - immagine: String   │       │ - prodotti: List     │
│ - via, cap, città    │       │ - isDisp: boolean    │       └──────────┬───────────┘
│ - isAdmin: boolean   │       └──────────┬───────────┘                  │
└──────────┬───────────┘                  │                              │
           │                              │                              │
           ▼                              ▼                              ▼
┌──────────────────────┐       ┌──────────────────────┐       ┌──────────────────────┐
│      UtenteDAO       │       │     ProdottoDAO      │       │      OrdineDAO       │
└──────────┬───────────┘       └──────────┬───────────┘       └──────────┬───────────┘
           │                              │                              │
           │         ┌────────────────────┴────────────────────┐         │
           │         ▼                                         ▼         │
           │  ┌──────────────────────┐               ┌──────────────────────┐
           │  │     Preferiti        │               │  ProdottoCarrello /  │
           │  │    PreferitiDAO      │               │       Carrello       │
           │  └──────────┬───────────┘               └──────────────────────┘
           │             │                                               │
           └─────────────┼───────────────────────┬───────────────────────┘
                         ▼                       ▼
              ┌──────────────────────┐  ┌──────────────────────┐
              │     MainContext      │  │      Sanitizer       │
              │  (JDBC / DataSource) │  │  (XSS Input Filter)  │
              └──────────┬───────────┘  └──────────────────────┘
                         ▼
              ┌──────────────────────┐
              │      MySQL 8.0       │
              └──────────────────────┘
```

**Pattern architetturali e difensivi adottati:**

| Pattern / Meccanismo | Componente | Motivazione |
| :--- | :--- | :--- |
| **DAO Pattern** | `UtenteDAO`, `ProdottoDAO`, `OrdineDAO`, `PreferitiDAO` | Disaccoppiamento completo tra logica HTTP delle Servlet e persistenza relazionale su MySQL. |
| **Intercepting Filter (RBAC)** | `AdminFilter`, `UserFilter` | Verifica centralizzata dell'autenticazione e dei privilegi prima di raggiungere le rotte protette (`/admin/*` e area utente). |
| **Input Sanitization** | `Sanitizer` | Bonifica preventiva dei parametri testuali in ingresso contro attacchi Cross-Site Scripting (XSS). |
| **Parameterized Queries** | Tutti i DAO | Utilizzo esclusivo di `PreparedStatement` con binding posizionale per neutralizzare SQL Injection (CWE-89). |
| **Try-with-Resources** | `OrdineDAO` e DAO | Rilascio deterministico di `Connection`, `PreparedStatement` e `ResultSet` per prevenire resource leak JDBC (CWE-404). |

## 2. Architettura e Ruoli

### 2.1 Architettura del Sistema

L'applicazione adotta un'architettura **multi-tier a tre livelli** basata sullo standard **Java EE (Servlet 4.0 + JSP 2.3)** ed eseguita in ambiente containerizzato:

1. **Presentation Layer (`WebContent/view/*.jsp` + Servlet):** gestisce il rendering delle pagine HTML5/CSS3/JS, l'interazione con l'utente e il routing delle richieste HTTP;
2. **Business Logic & Security Layer (`control.*` + `model.*`):** intercetta le richieste tramite filtri di sicurezza (`HttpHeaderSecurityFilter`, `AdminFilter`, `UserFilter`), valida e sanitizza gli input (`Sanitizer`, `Upload`) e orchestra la logica applicativa tramite Bean e DAO;
3. **Data Persistence Layer (`MySQL 8.0` + `MainContext`):** gestisce la persistenza transazionale dei dati relazionali su rete Docker isolata.

```text
                        Browser / Client
                               │
                               │ :8080 (HTTP)
                               ▼
              Apache Tomcat 9.0 (USER tomcat)
  ┌────────────────────────────────────────────────────────┐
  │  Filter Chain (web.xml)                                │
  │  ├─ HttpHeaderSecurityFilter (/* → Anti-Clickjacking)  │
  │  ├─ AdminFilter (/admin/* → verifica isAdmin == true)  │
  │  └─ UserFilter / Session Check (verifica isLogged)     │
  └────────────────────────────┬───────────────────────────┘
                               │
         ┌─────────────────────┼─────────────────────┐
         ▼                     ▼                     ▼
  Controller (Servlet)   Model (DAO + Bean)     View (JSP)
- control.general      - Utente / Ordine      - WebContent/view/
- control.Prodotto     - Prodotto / Carrello  - WebContent/styles/
- control.Utente       - Preferiti / Sanitizer- WebContent/scripts/
- control.Admin        - MainContext (JDBC)
                               │
                               │ JDBC (rete interna Docker)
                               ▼
                    MySQL 8.0 (:3306 interno)
```

**Componenti di sicurezza perimetrale e infrastrutturale (`web.xml` e `control.general`):**

| Componente | Classe / Configurazione | URL Pattern | Funzione di Sicurezza |
| :--- | :--- | :---: | :--- |
| **HTTP Header Security Filter** | `org.apache.catalina.filters.HttpHeaderSecurityFilter` | `/*` | Imposta automaticamente gli header di difesa browser: `X-Frame-Options: DENY` (`antiClickJackingEnabled=true`) contro Clickjacking e `X-XSS-Protection` (`xssProtectionEnabled=true`). |
| **Admin Authorization Filter** | `control.general.AdminFilter` | `/admin/*` | Verifica che esista una sessione valida con attributo `isAdmin == Boolean.TRUE`; in caso contrario blocca la richiesta e inoltra a `/view/error.jsp` con messaggio `"Non sei autorizzato."`. |
| **User Session Filter** | `control.general.UserFilter` | Area Utente | Verifica che `session != null && Boolean.TRUE.equals(session.getAttribute("isLogged"))` prima di consentire operazioni autenticate, inoltrando a `/view/error.jsp` gli accessi non autorizzati. |
| **Custom Error Pages** | `<error-page>` in `web.xml` | Errori `404` / `500` | Intercetta le eccezioni non gestite e le pagine inesistenti reindirizzando a `/view/error.jsp`, evitando la divulgazione di stack trace Tomcat al client (**CWE-209**). |

---

### 2.2 Ruoli Applicativi

Il sistema gestisce tre profili di utenza distinti tramite gli attributi di sessione `isLogged` e `isAdmin`:

| Ruolo | Stato Sessione | Privilegi e Capacità |
| :--- | :--- | :--- |
| **Anonimo (Guest)** | `isLogged == null` o `false` | Può navigare nella vetrina (`index.jsp`), sfogliare e ordinare il catalogo (`catalogo.jsp`), consultare la pagina `AboutUs`, aggiungere articoli al carrello in sessione, registrarsi o effettuare il login. Non può finalizzare ordini né accedere all'area profilo o amministrativa. |
| **Utente Autenticato** | `isLogged == true`, `isAdmin == false` | Possiede tutti i permessi dell'utente anonimo e in più può gestire la lista preferiti persistente, modificare i propri dati anagrafici, completare il checkout degli ordini e consultare esclusivamente lo storico e i dettagli dei propri acquisti. |
| **Amministratore (Admin)** | `isLogged == true`, `isAdmin == true` | Oltre alle funzionalità utente, accede all'area protetta `/admin/*` per aggiungere nuovi prodotti con upload immagini, aggiornare prezzi/descrizioni/disponibilità del catalogo e monitorare o ricercare tutti gli ordini dei clienti. |

---

### 2.3 Matrice di Accesso RBAC e Filtri

| Risorsa / Funzionalità | Endpoint / Pattern | Anonimo | Utente | Admin | Meccanismo di Controllo |
| :--- | :--- | :---: | :---: | :---: | :--- |
| Vetrina, Catalogo, Ordinamento, About | `/HomePage`, `/Catalogo`, `/OrdinaElementi`, `/AboutUs` | ✅ | ✅ | ✅ | Pubblico |
| Registrazione e Login | `/Login`, `/Registrazione`, `/RegistrazioneServlet` | ✅ | ✅ | ✅ | Pubblico |
| Carrello e Verifica Disponibilità | `/Carrello`, `/VerificaCarrelloServlet`, `/ControllaDisponibilitàServlet` | ✅ *(sessione)* | ✅ | ✅ | Sessione HTTP |
| Logout | `/Logout` | ❌ | ✅ | ✅ | Invalidazione sessione (`session.invalidate()`) |
| Profilo Utente e Modifica Dati | `/Account`, `/AccountManage`, `/ModificaAccount` | ❌ | ✅ | ✅ | Controllo sessione (`user != null` → altrimenti `/Login`) |
| Lista Preferiti | `/Preferiti` | ❌ | ✅ | ✅ | Controllo sessione (`user != null`) + isolamento per utente |
| Checkout e Storico Ordini Personali | `/EffettuaOrdine`, `/Ordini`, `/DettagliOrdine` | ❌ | ✅ | ✅ | Controllo sessione (`user != null` → `/Login`) + query filtrata su `user.getId()` (anti-IDOR) |
| Dashboard Amministratore | `/admin/PaginaAmministratore` | ❌ | ❌ | ✅ | `AdminFilter` (`/admin/*` → `isAdmin == true`, altrimenti `/view/error.jsp`) |
| Gestione Prodotti (Aggiunta / Modifica) | `/admin/AggiungiProdotto`, `/admin/ModificaProdotto`, `/admin/AggiornaProdotto` | ❌ | ❌ | ✅ | `AdminFilter` (`/admin/*`) |
| Gestione e Ricerca Ordini Globali | `/admin/Ordini`, `/admin/CercaByCliente`, `/admin/CercaByOrdine` | ❌ | ❌ | ✅ | `AdminFilter` (`/admin/*`) |

---

## 3. API Reference

Elenco completo delle **25 Servlet** dell'applicazione con metodo HTTP effettivo, endpoint mappato tramite `@WebServlet`, descrizione funzionale e livello di autenticazione richiesto.

### 3.1 Endpoint Pubblici, Autenticazione e Carrello

| Metodo | Endpoint | Servlet | Descrizione | Auth |
| :---: | :--- | :--- | :--- | :---: |
| `GET` / `POST` | `/HomePage` | `IndexServlet` | Carica la vetrina iniziale con i prodotti in evidenza (`index.jsp`). | Pubblico |
| `GET` / `POST` | `/AboutUs` | `AboutServlet` | Mostra la pagina informativa dedicata al progetto artigianale (`aboutus.jsp`). | Pubblico |
| `GET` / `POST` | `/Catalogo` | `CatalogoServlet` | Recupera l'intero catalogo prodotti da `ProdottoDAO` (`catalogo.jsp`). | Pubblico |
| `GET` | `/OrdinaElementi` | `OrdinaElementiServlet` | Endpoint asincrono (JSON) per l'ordinamento dinamico del catalogo (A-Z, Z-A, prezzo crescente/decrescente). | Pubblico |
| `GET` / `POST` | `/ControllaDisponibilitàServlet` | `ControllaDisponibilitàServlet` | Verifica in tempo reale la disponibilità a magazzino di un prodotto prima dell'aggiunta al carrello. | Pubblico |
| `GET` / `POST` | `/Carrello` | `CarrelloServlet` | Gestisce aggiunta, rimozione, aggiornamento quantità e svuotamento del carrello in sessione (`carrelloView.jsp`). | Pubblico |
| `GET` / `POST` | `/VerificaCarrelloServlet` | `VerificaCarrelloServlet` | Controlla la coerenza e la disponibilità degli articoli presenti nel carrello prima del checkout. | Pubblico |
| `GET` / `POST` | `/Login` | `LoginServlet` | Autentica l'utente tramite `UtenteDAO` impostando gli attributi di sessione (`user`, `isLogged`, `isAdmin`). | Pubblico |
| `GET` / `POST` | `/Logout` | `LogoutServlet` | Invalida la sessione HTTP corrente (`session.invalidate()`) e reindirizza alla home page. | Utente / Admin |
| `GET` / `POST` | `/Registrazione` | `RegistraUtenteServlet` | Valida e sanitizza i dati anagrafici (`Sanitizer`) completando la registrazione su `UtenteDAO`. | Pubblico |
| `GET` / `POST` | `/RegistrazioneServlet` | `RegistrazioneServlet` | Gestisce la navigazione e l'inoltro verso la vista di registrazione (`registrazione.jsp`). | Pubblico |

### 3.2 Endpoint Area Utente Autenticato

| Metodo | Endpoint | Servlet | Descrizione | Auth |
| :---: | :--- | :--- | :--- | :---: |
| `GET` / `POST` | `/Account` | `RedirectAccount` | Visualizza la pagina riepilogativa del profilo utente autenticato (`account.jsp`). | Utente / Admin |
| `POST` | `/AccountManage` | `AccountServlet` | Instrada al form di modifica dei dati del profilo utente (`modificaAccount.jsp`). | Utente / Admin |
| `GET` / `POST` | `/ModificaAccount` | `ModificaAccountServlet` | Aggiorna i dati anagrafici e le credenziali dell'utente autenticato tramite `UtenteDAO`. | Utente / Admin |
| `GET` / `POST` | `/Preferiti` | `PreferitiServlet` | Gestisce inserimento, rimozione e trasferimento nel carrello dei prodotti preferiti tramite `PreferitiDAO` (`preferiti.jsp`). | Utente / Admin |
| `POST` | `/EffettuaOrdine` | `EffettuaOrdineServlet` | Verifica `user != null` e `carrello != null`, salva l'ordine su `OrdineDAO` per `user.getId()`, azzera il carrello e inoltra a `/Ordini`. | Utente / Admin |
| `POST` | `/Ordini` | `OrdiniServlet` | Verifica `user != null` (altrimenti inoltra a `/Login`) e recupera esclusivamente gli ordini di `user.getId()` (`ordini.jsp`). | Utente / Admin |
| `GET` / `POST` | `/DettagliOrdine` | `DettagliOrdineServlet` | Mostra il dettaglio degli articoli acquistati per uno specifico ordine (`dettagliOrdine.jsp`). | Utente / Admin |

### 3.3 Endpoint Area Amministrativa (protetti da `AdminFilter` su `/admin/*`)

| Metodo | Endpoint | Servlet | Descrizione | Auth |
| :---: | :--- | :--- | :--- | :---: |
| `GET` | `/admin/PaginaAmministratore` | `RedirAdminServlet` | Instrada verso il pannello principale di amministrazione (`amministrazione.jsp`). | **Admin** |
| `GET` / `POST` | `/admin/AggiungiProdotto` | `AggiungiProdottoServlet` | Inserisce un nuovo articolo nel catalogo con validazione dei campi e upload controllato dell'immagine (`Upload`). | **Admin** |
| `GET` / `POST` | `/admin/ModificaProdotto` | `ModificaProdottoServlet` | Carica i dettagli di un prodotto esistente nel form di modifica amministrativa (`modificaProdotto.jsp`). | **Admin** |
| `GET` / `POST` | `/admin/AggiornaProdotto` | `AggiornaProdottoServlet` | Aggiorna nome, descrizione, prezzo e stato di disponibilità del prodotto su `ProdottoDAO`. | **Admin** |
| `GET` / `POST` | `/admin/Ordini` | `AdminOrdiniServlet` | Recupera e mostra l'elenco globale di tutti gli ordini effettuati sulla piattaforma (`ordiniAmministratore.jsp`). | **Admin** |
| `GET` / `POST` | `/admin/CercaByCliente` | `CercaOrdiniServlet` | Filtra e ricerca gli ordini amministrativi per cliente o intervallo di date. | **Admin** |
| `GET` / `POST` | `/admin/CercaByOrdine` | `CercaOrdineIdServlet` | Ricerca puntuale di un singolo ordine tramite identificativo numerico. | **Admin** |

---
## 4. Metodologia e Flusso DevSecOps

Il progetto ha seguito un **approccio incrementale guidato dagli strumenti di sicurezza (Shift-Left Security)**, strutturato in cinque fasi sequenziali e complementari. Ciascuna fase ha affrontato un livello specifico della superficie d'attacco dell'applicazione e della relativa supply chain, risolvendo le criticità emerse prima di procedere allo stadio successivo.

```text
FASE 1: GitGuardian          → Secret scanning su sorgenti e cronologia Git (credenziali DB hardcoded)
FASE 2: Snyk (SCA/Container) → Aggiornamento dipendenze Maven (mysql-connector-j 9.3.0) e hardening Dockerfile
FASE 3: Test di Sicurezza    → Suite di 68 test (JUnit 5 + Mockito + H2) per controlli OWASP (SQLi, XSS, RBAC, IDOR)
FASE 4: SonarCloud (SAST)    → Analisi statica full-stack (src,WebContent,Dockerfile), 129 issue risolte, rating A/A/A
FASE 5: Pipeline CI/CD       → Orchestrazione GitHub Actions con gate bloccanti, SHA pinning e deploy su DockerHub
```

| Fase | Strumento / Ambito | Attività Principale | Risultato Ottenuto |
| :---: | :--- | :--- | :--- |
| **1** | **GitGuardian** *(Secret Scanning)* | Scansione dell'intero repository e della cronologia Git; rimozione delle credenziali database hardcoded (`context.xml`) e migrazione verso variabili d'ambiente iniettate a runtime. | **0 Open incidents** (`0` segreti esposti) |
| **2** | **Snyk** *(SCA & Container)* | Analisi delle dipendenze Maven in `pom.xml` con aggiornamento di `com.mysql:mysql-connector-j` da `9.2.0` a `9.3.0` (CWE-276) e hardening del `Dockerfile` (`USER tomcat`, rimozione webapps di default). | `pom.xml`: **0 C / 0 H / 0 M / 0 L**; `Dockerfile`: **0 Critical / 0 High** |
| **3** | **Suite Test OWASP** *(JUnit 5 + H2)* | Implementazione di **22 classi di test (68 test totali)** su database H2 in-memory e Mockito per verificare query parametrizzate, sanitizzazione XSS, isolamento utente. | **68 / 68 test superati** (`0` errori), Coverage New Code **86.82%** |
| **4** | **SonarCloud** *(Full-Stack SAST)* | Analisi statica estesa a backend Java, JSP, CSS e Dockerfile (`5.6k LoC`); risoluzione di *resource leak* JDBC (`S2095`), SQLi (`S2077`), debug in produzione (`S4507`), SHA pinning CI/CD (`S7637`), SRI e accessibilità WCAG. | **129 issue risolte**, **0 Open Issues**, Quality Gate **PASSED** (`A / A / A`) |
| **5** | **GitHub Actions & Docker** *(CI/CD)* | Configurazione della pipeline `.github/workflows/pipeline.yml` con esecuzione *fail-fast* di GitGuardian, job paralleli bloccanti (`sonarcloud`, `snyk-sca`, `snyk-container`) e pubblicazione automatica su DockerHub. | Continuous Delivery sicura e automatizzata su `main` |

**Nota metodologica:** l'ordine delle fasi rispecchia la priorità del rischio operativo:

1. **Protezione delle credenziali a monte (Fase 1):** prima di compilare o testare il codice, occorre garantire che nessuna password o chiave API sia presente nel repository o nella storia Git.
2. **Sicurezza della supply chain e dell'ambiente runtime (Fase 2):** mettere in sicurezza le librerie di terze parti (`pom.xml`) e il container (`Dockerfile`) elimina vulnerabilità note exploitable dall'esterno prima dell'esecuzione applicativa.
3. **Verifica comportamentale a runtime (Fase 3):** i test funzionali con H2 in-memory verificano che i meccanismi difensivi (DAO parametrizzati, `Sanitizer`, filtri di autorizzazione e gestione sessione) funzionino realmente in esecuzione, aspetto non rilevabile dalla sola analisi statica.
4. **Hardening strutturale e qualità full-stack (Fase 4):** SonarCloud consolida l'intero codebase (`src`, `WebContent`, `Dockerfile`) azzerando il debito tecnico e imponendo una soglia minima di copertura dell'80% sul nuovo codice.
5. **Automazione bloccante (Fase 5):** la pipeline CI/CD trasforma tutti i controlli precedenti in gate automatici non aggirabili prima del rilascio dell'immagine su DockerHub.

## 5. Sicurezza

Il progetto integra **3 tool di sicurezza automatici** nella pipeline CI/CD e una **suite automatizzata di 68 test di sicurezza e funzionali** (JUnit 5 + Mockito + H2 in-memory). Ogni strumento presidia un livello specifico e complementare dell'applicazione e della sua supply chain.

### 5.1 GitGuardian — Secret Scanning

- **Tool:** GitGuardian (`ggshield-action`)
- **Tipo di analisi:** Secret Scanning su codice sorgente
- **Trigger:** ad ogni `push` e `pull_request` sui branch `main` / `master`
- **Risultato:** individuazione e rimozione delle credenziali database hardcoded (`context.xml` / riscrittura history Git) con esternalizzazione dei parametri sensibili tramite variabili d'ambiente iniettate a runtime.
- **Stato attuale:** `0 Open incidents` (`No secrets have been found`) ad ogni esecuzione della pipeline.

> 📄 **Report dettagliato:** [`CinnamonStichesShop/docs/GitGuardian/README.md`](CinnamonStichesShop/docs/GitGuardian/README.md)

---

### 5.2 Snyk — Software Composition Analysis (SCA) & Container Scanning

- **Tool:** Snyk (`Snyk Open Source` per Maven + `Snyk Container` per immagine Docker e `ROOT.war`)
- **Configurazione soglia:** `--severity-threshold=high` — qualsiasi vulnerabilità **High** o **Critical** interrompe automaticamente la pipeline prima del push su DockerHub.

**Risultati principali:**

| Categoria Analizzata | Prima | Dopo | Esito Finale |
| :--- | :---: | :---: | :--- |
| **Dipendenze Maven (`CinnamonStichesShop/pom.xml`)** | 1 High (CWE-276) | **0** (`0 C / 0 H / 0 M / 0 L`) | **Passed** |
| **Container Docker (`CinnamonStichesShop/Dockerfile` + `ROOT.war`)** | — | **0 Critical / 0 High** *(29 Med, 5 Low upstream)* | **Passed** |

- **Vulnerabilità risolte (`pom.xml`):** eliminata la vulnerabilità **High** **CWE-276** (*Incorrect Default Permissions*, CVSS `7.7`, Priority Score `599`) aggiornando `com.mysql:mysql-connector-j` dalla versione `9.2.0` alla **`9.3.0`** (con 0 CVE anche sugli artefatti `.jar` impacchettati dentro `ROOT.war`).
- **Hardening e rischio residuo (`Dockerfile`):** esecuzione di Apache Tomcat 9 con utente non privilegiato `USER tomcat`, rimozione delle webapps amministrative predefinite (`/usr/local/tomcat/webapps/*`) e accettazione documentata delle 34 CVE Medium/Low residue ereditate dai pacchetti OS upstream dell'immagine base ufficiale `tomcat:9.0-jdk17-temurin`.

> 📄 **Report dettagliato:** [`CinnamonStichesShop/docs/Snyk/README.md`](CinnamonStichesShop/docs/Snyk/README.md)

---

### 5.3 Test di Sicurezza (JUnit 5 + Mockito + H2)

- **Strategia:** [OWASP Testing Guide](https://owasp.org/www-project-web-security-testing-guide/) & [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- **Framework & Stack:** JUnit Jupiter `5.10.2` + Mockito `5.11.0` + AssertJ `3.25.3` + H2 Database `2.2.224` + JaCoCo `0.8.12`
- **Test totali eseguiti in CI:** **68 test** (**53** funzionali H2 su 19 classi + **15** unitari su 3 classi `model`) — **0 Failures, 0 Errors**
- **Coverage sul New Code (SonarCloud / JaCoCo):** **86.82%** (soglia Quality Gate: `≥ 80.0%`)

---

#### 5.3.1 Strategia, Organizzazione e Stack della Suite

Mentre l'analisi statica (SonarCloud) ispeziona la sintassi e i flussi strutturali del codice sorgente, la suite di test combina **test unitari puri** sulle classi del dominio (`model`) e **test funzionali end-to-end** su Servlet, Filtri (`AdminFilter`, `UserFilter`) e DAO (`UtenteDAO`, `ProdottoDAO`, `OrdineDAO`, `PreferitiDAO`) eseguiti contro un database **H2 in-memory** configurato in modalità compatibile MySQL. Questo approccio consente di verificare a runtime:

- che le query parametriche (`PreparedStatement`) neutralizzino effettivamente payload di **SQL Injection (CWE-89)**;
- che i meccanismi di sanitizzazione (`Sanitizer`) blocchino tentativi di **Cross-Site Scripting (XSS, CWE-79)**;
- che le rotte amministrative e utente rispettino le regole di **Access Control / RBAC (CWE-862)** e di isolamento dei dati (**IDOR, CWE-639**);
- che gli input malformati, nulli o fuori dominio vengano gestiti senza esporre errori interni o stack trace (**CWE-209**).

| Categoria / Area OWASP | Package (`src/test/java`) | Classi Test | Numero Test | Focus Principale |
| :--- | :--- | :---: | :---: | :--- |
| **Domain & Sanitization Unit Tests** | `model` | 3 | **15** | Logica carrello, totali, quantità e bonifica XSS in `Sanitizer` |
| **Authorization & Access Control (A01)** | `security.functional.authorization` | 7 | **20** | Filtri `AdminFilter` / `UserFilter`, controllo sessione e ruoli |
| **Business Logic & Flow Integrity (A04)** | `security.functional.businesslogic` | 4 | **10** | Flussi di checkout, carrello, ordinamento e verifica disponibilità |
| **DAO Integration & Anti-SQLi (A03)** | `security.functional.daointegration` | 4 | **14** | Operazioni CRUD reali su H2 e neutralizzazione SQL Injection |
| **Input Validation (A03)** | `security.functional.inputvalidation` | 3 | **7** | Payload XSS, SQLi e validazione campi form (CAP, prezzi, stringhe) |
| **Exception & Resilience Handling (A05)** | `security.functional.exceptions` | 1 | **2** | Resilienza delle Servlet in caso di `SQLException` / crash del DB |
| **TOTALE SUITE AUTOMATIZZATA** | — | **22** *(+2 base)* | **68** | **0 Failures, 0 Errors — Coverage New Code: `86.82%`** |

**Dipendenze di test (`pom.xml`):**

| Dipendenza / Plugin | Coordinate Maven | Versione | Ruolo |
| :--- | :--- | :---: | :--- |
| **JUnit Jupiter API & Engine** | `org.junit.jupiter:junit-jupiter-api` / `engine` | `5.10.2` | Motore di esecuzione dei test e lifecycle `@BeforeEach` / `@AfterEach` |
| **JUnit Jupiter Params** | `org.junit.jupiter:junit-jupiter-params` | `5.10.2` | Supporto per test parametrici su molteplici payload malevoli |
| **Mockito Core** | `org.mockito:mockito-core` | `5.11.0` | Simulazione di `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `FilterChain` e `DataSource` |
| **AssertJ Core** | `org.assertj:assertj-core` | `3.25.3` | Asserzioni fluent ad alta leggibilità sulle risposte e sullo stato del DB |
| **H2 Database** | `com.h2database:h2` | `2.2.224` | Motore SQL in-memory in modalità `MODE=MySQL;DATABASE_TO_LOWER=TRUE` |
| **JaCoCo Maven Plugin** | `org.jacoco:jacoco-maven-plugin` | `0.8.12` | Strumentazione bytecode e generazione report XML per SonarCloud |

---

#### 5.3.2 Infrastruttura H2 In-Memory e Pattern di Test

- **Ambiente Database H2 (`BaseH2Test.java`):** la classe astratta `security.functional.BaseH2Test` gestisce il ciclo di vita del database relazionale in-memory tramite la stringa di connessione:
  ```java
  protected static final String H2_URL =
          "jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
  ```
  Ad ogni `@BeforeEach`, `setUpDatabase()` esegue `DROP TABLE IF EXISTS` e ricrea da zero le **5 tabelle** dello schema applicativo (`utente`, `prodotto`, `ordine`, `contiene`, `preferiti`), garantendo isolamento deterministico tra i test.
- **Simulazione del Container Servlet (`BaseServletH2Test.java`):** estende `BaseH2Test` e configura i mock di `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `ServletContext`, `ServletConfig` e `RequestDispatcher`, associando `mockDataSource` a `servletContext.getAttribute("DataSource")`. In questo modo le Servlet istanziano i reali DAO di produzione ed eseguono query autentiche contro H2 senza richiedere l'avvio di Apache Tomcat.
- **Pattern adottati:**
  1. **Test Funzionali End-to-End (`Servlet + Mockito + H2`):** verificano l'intero flusso `Request → Filter/Servlet → DAO → H2 → Forward/Redirect`, controllando sia gli effetti sulle tabelle H2 sia la destinazione del `RequestDispatcher`.
  2. **Test di Integrazione DAO (`daointegration`):** istanziano direttamente i DAO con `mockDataSource` connesso ad H2 per validare query parametrizzate, filtri per ID cliente (anti-IDOR), ordinamenti e resistenze a SQL Injection.
  3. **Test di Documentazione Bug (`*_BugDocumentato`):** metodi nominati esplicitamente con il suffisso `_BugDocumentato` che cristallizzano e documentano anomalie specifiche emerse durante l'audit del codice legacy, fungendo da test di non-regressione.

---

#### 5.3.3 Test Unitari del Model (`model` — 3 classi, 15 test)

| Classe di Test | Classe Target | Numero Test | Contesto e Verifiche Principali |
| :--- | :--- | :---: | :--- |
| `SanitizerTest.java` | `model.Sanitizer` | **7** | Verifica della bonifica preventiva contro **XSS (CWE-79)** su tag `<script>`, gestori di eventi HTML (`onload`, `onerror`), apici, caratteri speciali e gestione sicura di stringhe nulle o vuote. |
| `CarrelloTest.java` | `model.Carrello` | **5** | Aggiunta articoli al carrello, incremento quantità su prodotti già presenti, rimozione singolo articolo, calcolo del totale complessivo e svuotamento del carrello. |
| `ProdottoCarrelloTest.java` | `model.ProdottoCarrello` | **3** | Incapsulamento del bean `Prodotto` con quantità selezionata, aggiornamento quantità e calcolo del subtotale per riga d'ordine. |

---

#### 5.3.4 Authorization & Access Control — A01 (`security.functional.authorization` — 7 classi, 20 test)

> **OWASP Top 10:** [A01 — Broken Access Control](https://owasp.org/Top10/A01_2021-Broken_Access_Control/)

Verifica che i filtri perimetrali (`AdminFilter`, `UserFilter`) e le singole Servlet protette impediscano l'accesso non autorizzato a risorse riservate agli utenti autenticati o agli amministratori (**CWE-862**):

| Classe di Test | Componenti Testati | Metodi di Test (`20`) | Esito / Comportamento Verificato |
| :--- | :--- | :--- | :--- |
| `AdminFilterH2Test` *(3)* | `AdminFilter` | `testSessioneNull()`, `testUtenteNonAdmin()`, `testUtenteAdmin()` | Blocca richieste con sessione assente o `isAdmin != true` inoltrando a `/view/error.jsp`; autorizza `chain.doFilter()` solo agli amministratori. |
| `UserFilterH2Test` *(3)* | `UserFilter` | `testSessioneNull()`, `testUtenteNonLoggato()`, `testUtenteLoggato()` | Blocca richieste non autenticate (`isLogged != true`) verso `/view/error.jsp`; consente il transito agli utenti autenticati. |
| `EffettuaOrdineServletH2Test` *(2)* | `EffettuaOrdineServlet` | `testUtenteNonLoggato()`, `testCarrelloNull()` | Impedisce il checkout in assenza di utente in sessione (forward a `/Login`) o con carrello nullo (forward a `/view/error.jsp`). |
| `LoginServletH2Test` *(3)* | `LoginServlet` | `testLoginXSS()`, `testLoginFallito()`, `testBypassSanitizer_BugDocumentato()` | Verifica il rifiuto di credenziali errate o malevole e documenta il comportamento di `Sanitizer` in fase di autenticazione. |
| `ModificaProdottoServletH2Test` *(3)* | `ModificaProdottoServlet` | `testAzioneDelete()`, `testAzioneUpdate()`, `testAzioneNull_BugDocumentato()` | Verifica i flussi amministrativi di eliminazione/aggiornamento prodotto e documenta il comportamento su parametro `azione == null`. |
| `RedirAdminServletH2Test` *(4)* | `RedirAdminServlet` | `testAzioneAdd()`, `testAzioneShowOrders()`, `testAzioneShowUsers()`, `testAzioneNull()` | Verifica il corretto instradamento verso le viste amministrative (`aggiungiProdotto.jsp`, `ordiniAmministratore.jsp`, `amministraUtenti.jsp`) e la gestione di `azione == null`. |
| `RegistraUtenteServletH2Test` *(2)* | `RegistraUtenteServlet` | `testRegistrazioneBloccataPerXSS()`, `testRegistrazioneSuccesso()` | Blocca la registrazione se i campi contengono payload HTML/XSS e conferma l'inserimento su H2 per dati validi. |

---

#### 5.3.5 Business Logic & Integrità dei Flussi — A04 (`security.functional.businesslogic` — 4 classi, 10 test)

> **OWASP Top 10:** [A04 — Insecure Design](https://owasp.org/Top10/A04_2021-Insecure_Design/)

Verifica la correttezza dei flussi operativi dell'e-commerce (gestione carrello, finalizzazione ordine, ordinamento catalogo e verifica giacenze):

| Classe di Test | Servlet Target | Metodi di Test (`10`) | Esito / Comportamento Verificato |
| :--- | :--- | :--- | :--- |
| `CarrelloServletH2Test` *(3)* | `CarrelloServlet` | `testSvuotaCarrello()`, `testAzioneSconosciuta()`, `testAddCodiceNonNumerico()` | Verifica lo svuotamento del carrello in sessione e la gestione robusta di azioni non riconosciute o codici prodotto non numerici (`NumberFormatException`). |
| `EffettuaOrdineServletH2Test` *(3)* | `EffettuaOrdineServlet` | `testUtenteNonLoggato()`, `testCarrelloNull()`, `testOrdineSuccesso()` | Verifica il ciclo completo di checkout: salvataggio ordine su H2, svuotamento carrello in sessione e inoltro a `/Ordini`. |
| `OrdinaElementiServletH2Test` *(2)* | `OrdinaElementiServlet` | `testOrdinaPrezzoCrescente()`, `testOrdineNonValido()` | Verifica l'ordinamento dinamico del catalogo su H2 e la gestione sicura di criteri di ordinamento non validi. |
| `VerificaCarrelloServletH2Test` *(2)* | `VerificaCarrelloServlet` | `testProdottiDisponibili()`, `testProdottoNonDisponibile()` | Verifica che il carrello venga validato rispetto allo stato `isDisponibile` dei prodotti sul database H2 prima dell'acquisto. |

---

#### 5.3.6 DAO Integration & Anti-SQL Injection — A03 (`security.functional.daointegration` — 4 classi, 14 test)

> **OWASP Top 10:** [A03 — Injection](https://owasp.org/Top10/A03_2021-Injection/)

Testa direttamente i quattro DAO dell'applicazione contro il database H2 in-memory per confermare che tutte le query utilizzino `PreparedStatement` parametrizzati (**CWE-89**) e rispettino l'isolamento dei dati per utente (**CWE-639**):

| Classe di Test | DAO Target | Metodi di Test (`14`) | Esito / Comportamento Verificato |
| :--- | :--- | :--- | :--- |
| `UtenteDAOH2Test` *(5)* | `UtenteDAO` | `testDoSave()`, `testDoRetrieveByUserPassword()`, `testSqlInjectionPrevenuta()`, `testCheckingUser()`, `testDoRetrieveAllOrdering()` | Verifica registrazione, autenticazione, controllo unicità utente/email, ordinamento e **neutralizzazione di payload SQL Injection (`' OR '1'='1`)** nel login. |
| `ProdottoDAOH2Test` *(3)* | `ProdottoDAO` | `testDoSave()`, `testDoRetrieveAll()`, `testDoDelete()` | Verifica persistenza, lettura completa del catalogo e cancellazione prodotti su tabelle relazionali H2. |
| `OrdineDAOH2Test` *(4)* | `OrdineDAO` | `testDoSaveOrdine()`, `testDoRetrieveByIdCliente()`, `testDoRetrieveAllOrdering()`, `testDoRetriveByCodiceAndDateRange()` | Verifica il salvataggio transazionale su `ordine` e `contiene`, il filtro stretto per `idCliente` (**anti-IDOR**) e la ricerca per codice/intervallo date. |
| `PreferitiDAOH2Test` *(2)* | `PreferitiDAO` | `testAddFavorite()`, `testRemoveFavorite()` | Verifica inserimento e rimozione sulla tabella associativa `preferiti` (`idUtente`, `idProdotto`). |

---

#### 5.3.7 Input Validation & Gestione Eccezioni — A03 / A05 (`inputvalidation` & `exceptions` — 4 classi, 9 test)

> **OWASP Top 10:** [A03 — Injection](https://owasp.org/Top10/A03_2021-Injection/) & [A05 — Security Misconfiguration](https://owasp.org/Top10/A05_2021-Security_Misconfiguration/)

| Package & Classe di Test | Componenti Testati | Metodi di Test (`9`) | Esito / Comportamento Verificato |
| :--- | :--- | :--- | :--- |
| `inputvalidation.LoginInputValidationTest` *(3)* | `LoginServlet`, `Sanitizer` | `testLoginXSS()`, `testBugLogicoSanitizer()`, `testSqlInjection()` | Testa payload XSS e SQL Injection nel form di autenticazione e documenta le interazioni logiche di `Sanitizer`. |
| `inputvalidation.RegistrazioneInputValidationTest` *(2)* | `RegistraUtenteServlet` | `testRegistrazioneXSS()`, `testCapNonValido()` | Blocca input contenenti script XSS nei campi anagrafici e valida il formato del CAP. |
| `inputvalidation.AggiungiProdottoInputValidationTest` *(2)* | `AggiungiProdottoServlet` | `testBloccoXSS()`, `testErroreBattitura_BugDocumentato()` | Verifica il blocco di payload XSS nella creazione prodotto e documenta il mismatch di un parametro nella Servlet. |
| `exceptions.DataAccessExceptionTest` *(2)* | `CatalogoServlet`, `LoginServlet` | `testDatabaseCrashCatalogo()`, `testDatabaseCrashLogin()` | Simula un'eccezione `SQLException` dal `DataSource` verificando che le Servlet intercettino il guasto e inoltrino a `/view/error.jsp` senza esporre stack trace (**CWE-209**). |

---

#### 5.3.8 Dettaglio dei Finding Verificati e Documentati a Runtime

L'esecuzione dei test funzionali H2 ha permesso di validare le difese implementate e di isolare **3 anomalie applicative** nel codice legacy, documentate tramite test dedicati (`*_BugDocumentato`) così da fungere da protezione contro le regressioni:

##### 1. Comportamento logico ed edge-case di `Sanitizer` nel Login (`SEC-IV-01` / `SEC-IV-02`)
- **Classi di Test:** `LoginServletH2Test.testBypassSanitizer_BugDocumentato()`, `LoginInputValidationTest.testBugLogicoSanitizer()`
- **Categoria:** **CWE-20** (*Improper Input Validation*) / **CWE-79** (*Cross-Site Scripting*)
- **Analisi Tecnica:** L'applicazione di `Sanitizer` direttamente sul campo password o su stringhe contenenti caratteri speciali può alterare l'input prima del confronto con il database oppure lasciare passare sequenze edge-case non previste dalle espressioni regolari di bonifica. I test documentano tale comportamento assicurando che le query verso `UtenteDAO` restino comunque protette da `PreparedStatement`.

##### 2. Mancato null-check sul parametro `azione` in `ModificaProdottoServlet` (`SEC-IV-03`)
- **Classe di Test:** `ModificaProdottoServletH2Test.testAzioneNull_BugDocumentato()`
- **Categoria:** **CWE-476** (*NULL Pointer Dereference*)
- **Analisi Tecnica:** Quando l'endpoint `/admin/ModificaProdotto` viene invocato senza valorizzare il parametro `azione` (`request.getParameter("azione") == null`), l'invocazione diretta di `.equals(...)` sulla variabile nulla genera una `NullPointerException` (intercettata a livello container dalla `<error-page>` `500` in `web.xml`, ma migliorabile con un controllo preventivo `if (azione == null)`).

##### 3. Errore di battitura / mismatch parametro in `AggiungiProdottoServlet` (`SEC-IV-04`)
- **Classe di Test:** `AggiungiProdottoInputValidationTest.testErroreBattitura_BugDocumentato()`
- **Categoria:** **CWE-20** (*Improper Input Validation*)
- **Analisi Tecnica:** Il test evidenzia un disallineamento nel nome di uno dei parametri recuperati tramite `request.getParameter(...)` rispetto all'attributo inviato dal form HTML di creazione prodotto (`aggiungiProdotto.jsp`), documentando l'esatto comportamento a runtime della Servlet.

##### Riepilogo complessivo dei controlli verificati e dei finding

| ID | Controllo / Finding | CWE | Area OWASP | Classe di Test | Stato |
| :--- | :--- | :---: | :---: | :--- | :---: |
| `SEC-AUTH-01` | Blocco utenti non admin su `/admin/*` | CWE-862 | A01 | `AdminFilterH2Test` | **Verificato / Protetto** |
| `SEC-AUTH-02` | Blocco sessioni non autenticate su area utente | CWE-862 | A01 | `UserFilterH2Test`, `EffettuaOrdineServletH2Test` | **Verificato / Protetto** |
| `SEC-AUTH-03` | Isolamento storico ordini per `idCliente` (anti-IDOR) | CWE-639 | A01 | `OrdineDAOH2Test` | **Verificato / Protetto** |
| `SEC-INJ-01` | Neutralizzazione SQL Injection nel login e nei DAO | CWE-89 | A03 | `UtenteDAOH2Test`, `LoginInputValidationTest` | **Verificato / Protetto** |
| `SEC-INJ-02` | Sanitizzazione payload XSS in registrazione e catalogo | CWE-79 | A03 | `SanitizerTest`, `RegistraUtenteServletH2Test`, `AggiungiProdottoInputValidationTest` | **Verificato / Protetto** |
| `SEC-ERR-01` | Gestione controllata `SQLException` senza leak stack trace | CWE-209 | A05 | `DataAccessExceptionTest` | **Verificato / Protetto** |
| `SEC-IV-01/02` | Edge-case logico di `Sanitizer` sui caratteri speciali nel login | CWE-20 | A03 | `LoginServletH2Test`, `LoginInputValidationTest` | **Documentato** |
| `SEC-IV-03` | `NullPointerException` se `azione == null` in `ModificaProdottoServlet` | CWE-476 | A03 | `ModificaProdottoServletH2Test` | **Documentato** |
| `SEC-IV-04` | Mismatch nome parametro nel form `AggiungiProdottoServlet` | CWE-20 | A03 | `AggiungiProdottoInputValidationTest` | **Documentato** |

---

### 5.4 SonarCloud — Full-Stack SAST, Code Quality & Coverage

- **Tool:** SonarQube Cloud
- **Ambito di analisi (`sonar-project.properties`):** full-stack `sonar.sources=src,WebContent,Dockerfile`
- **Quality Gate "Sonar way":** bloccante nella pipeline (`sonar.qualitygate.wait=true`), con soglia minima di copertura sul New Code pari all'**80.0%**.

**Risultato finale (New Code):**

| Metrica | Valore Rilevato | Soglia Quality Gate | Esito |
| :--- | :---: | :---: | :---: |
| **Quality Gate** | **Passed** | `Passed` | **OK** |
| **New Issues** | **0** | `0` | **OK** |
| **New Code Coverage** | **86.82%** | `≥ 80.0%` | **OK** |
| **New Code Duplications** | **0.0%** | `≤ 3.0%` | **OK** |
| **Security Rating** | **A** | `A` | **OK** |
| **Reliability Rating** | **A** | `A` | **OK** |
| **Maintainability Rating** | **A** | `A` | **OK** |

**Risultato Overall Code (azzeramento completo del debito tecnico):**

| Categoria | Prima | Dopo | Variazione ($\Delta$) | Rating Finale |
| :--- | :---: | :---: | :---: | :---: |
| **Security** | 45 | **0** | **`-45`** | **A** |
| **Reliability** | 78 | **0** | **`-78`** | **A** |
| **Maintainability** | 6 *(+69 trasversali)* | **0** | **`-6`** | **A** |
| **Totale Issue Aperte** | **129** | **0** | **`-129` (100% risolte)** | **A / A / A** |


> 📄 **Report dettagliato:** [`CinnamonStichesShop/docs/SonarCloud/README.md`](CinnamonStichesShop/docs/SonarCloud/README.md)

## 6. Pipeline CI/CD

L'intero ciclo di verifica, analisi statica, controllo delle dipendenze e rilascio continuo è automatizzato tramite GitHub Actions nel workflow [`.github/workflows/pipeline.yml`](.github/workflows/pipeline.yml) (**DevSecOps Pipeline**).

### 6.1 Architettura e Ordine di Esecuzione

La pipeline si attiva ad ogni `push` e `pull_request` sui branch `main` e `master` ed è strutturata come un **grafo a 4 stadi** con **6 job** e gate di sicurezza bloccanti:

```text
git push / pull_request (main, master)
                 │
                 ▼
  ┌─────────────────────────────┐
  │ 1. gitguardian              │ ──► Secret Scanning su full git history (fetch-depth: 0)
  └──────────────┬──────────────┘     [Fail-fast: blocca immediatamente se rileva segreti]
                 │
                 ▼
  ┌─────────────────────────────┐
  │ 2. build-and-test           │ ──► JDK 17 (Temurin) + mvn clean verify (68 test H2)
  └──────────────┬──────────────┘     [Genera ROOT.war + report JaCoCo → artifact]
                 │
       ┌─────────┼─────────┐
       ▼         ▼         ▼
  ┌─────────┐ ┌────────┐ ┌────────────────┐
  │ 3A.     │ │ 3B.    │ │ 3C.            │
  │ sonar-  │ │ snyk-  │ │ snyk-          │ ──► Gate paralleli bloccanti
  │ cloud   │ │ sca    │ │ container      │     (Quality Gate + Snyk High/Critical)
  └────┬────┘ └───┬────┘ └───────┬────────┘
       │          │              │
       └──────────┼──────────────┘
                  ▼  (solo push su main + tutti i gate verdi)
  ┌─────────────────────────────┐
  │ 4. docker-push              │ ──► Build & Push su Docker Hub
  └─────────────────────────────┘     (salvatore01/cinnamon-stitches-shop:latest)
```

| Job | Dipendenze (`needs`) | Strumento / Comando | Funzione e Criterio di Blocco (Gate) |
| :--- | :---: | :--- | :--- |
| **`gitguardian`** | — *(iniziale)* | `GitGuardian/ggshield-action` (`fetch-depth: 0`) | Scansiona i commit e la storia Git completa. **Fail-fast:** se rileva un segreto esposto interrompe la pipeline prima della compilazione. |
| **`build-and-test`** | `gitguardian` | JDK 17 Temurin + `mvn clean verify` | Compila il progetto, esegue i **68 test JUnit 5 + H2**, genera il pacchetto `.war` e il report XML di coverage **JaCoCo**, pubblicando `target/` come artefatto. |
| **`sonarcloud`** | `build-and-test` | `SonarSource/sonarqube-scan-action` | Scarica `build-artifacts` (riutilizzando i dati JaCoCo senza rieseguire i test) ed esegue l'analisi SAST full-stack (`src,WebContent,Dockerfile`). Blocca se il **Quality Gate** non è `PASSED`. |
| **`snyk-sca`** | `build-and-test` | `snyk/actions/maven` (`--severity-threshold=high`) | Analizza l'albero delle dipendenze in `CinnamonStichesShop/pom.xml` bloccando la pipeline in presenza di vulnerabilità **High** o **Critical**. |
| **`snyk-container`** | `build-and-test` | `docker build` + `snyk/actions/docker` | Scarica il `.war` appena compilato, costruisce un'immagine locale temporanea (`:scan`) dal `Dockerfile` e verifica assenza di vulnerabilità **High/Critical** nel container e nelle librerie impacchettate. |
| **`docker-push`** | `sonarcloud`, `snyk-sca`, `snyk-container` | `docker/login-action` + `docker/build-push-action` | Eseguito **esclusivamente su `push` verso `main`** dopo il superamento di tutti e tre i gate di sicurezza: pubblica l'immagine finale `salvatore01/cinnamon-stitches-shop:latest` su Docker Hub. |

**Vantaggi architetturali della pipeline:**
- **Fail-Fast Security:** il controllo `gitguardian` precede la compilazione e i test, evitando di processare o costruire artefatti su commit compromessi.
- **Build & Test Singoli con Riuso Artefatti:** Maven e la suite H2 vengono eseguiti una sola volta nel job `build-and-test`; il contenuto di `target/` (WAR + report JaCoCo) viene condiviso tramite `actions/upload-artifact` ai job `sonarcloud`, `snyk-container` e `docker-push`, garantendo che l'immagine pubblicata contenga esattamente l'artefatto verificato.
- **Esecuzione Parallela dei Gate:** `sonarcloud`, `snyk-sca` e `snyk-container` girano in parallelo riducendo i tempi complessivi di feedback sulle Pull Request.

---

### 6.2 Sicurezza della Supply Chain CI/CD

In linea con le best practice OWASP CI/CD Security e con le regole SonarCloud (`githubactions:S7637`), il workflow adotta misure specifiche contro la compromissione della supply chain:

| Meccanismo di Hardening | Implementazione in `.github/workflows/pipeline.yml` |
| :--- | :--- |
| **Gating Condizionale sul Deploy** | Il job `docker-push` include la condizione `if: github.ref == 'refs/heads/main' && github.event_name == 'push'`: le Pull Request eseguono tutti i controlli di sicurezza senza mai pubblicare immagini sul registry pubblico. |
| **Scansione Pre-Push dell'Immagine** | L'immagine Docker viene prima costruita localmente con tag `:scan` e analizzata da `snyk-container`; solo se l'esito è positivo viene ricostruita e pubblicata su Docker Hub. |
| **Zero Credenziali nel Repository** | Nessun token, username o password è presente nel file YAML; tutte le credenziali vengono iniettate a runtime tramite GitHub Encrypted Secrets e utilizzando un **Access Token** dedicato per Docker Hub. |

---

### 6.3 Segreti e Variabili di Ambiente

Per il corretto funzionamento della pipeline sono configurati i seguenti **GitHub Repository Secrets** (`Settings → Secrets and variables → Actions`):

| Nome Secret | Servizio | Job Utilizzatore | Scopo |
| :--- | :--- | :--- | :--- |
| `GITGUARDIAN_API_KEY` | GitGuardian | `gitguardian` | Autenticazione di `ggshield` verso la dashboard GitGuardian per il secret scanning. |
| `SONAR_TOKEN` | SonarCloud | `sonarcloud` | Autenticazione dello scanner SonarQube Cloud e invio dei report SAST e JaCoCo. |
| `SNYK_TOKEN` | Snyk | `snyk-sca`, `snyk-container` | Autenticazione della CLI Snyk per l'analisi delle dipendenze Maven e dell'immagine Docker. |
| `DOCKERHUB_USERNAME` | Docker Hub | `docker-push` | Identificativo dell'account Docker Hub (`salvatore01`) destinatario dell'immagine. |
| `DOCKERHUB_TOKEN` | Docker Hub | `docker-push` | Personal Access Token (PAT) con permessi di scrittura sul repository `cinnamon-stitches-shop`. |

## 7. Containerizzazione

L'intera architettura applicativa (Apache Tomcat 9 + MySQL 8.0) è containerizzata per garantire portabilità, riproducibilità dell'ambiente di esecuzione e separazione dei privilegi.

### 7.1 Dockerfile Hardened

Il container applicativo è definito in [`CinnamonStichesShop/Dockerfile`](CinnamonStichesShop/Dockerfile) a partire dall'immagine ufficiale `tomcat:9.0-jdk17-temurin`:

```dockerfile
# Usa un'immagine ufficiale di Tomcat con Java 17
FROM tomcat:9.0-jdk17-temurin

# Crea un utente non-root, rimuove le applicazioni di default e assegna i permessi alle directory
RUN groupadd -r tomcat && \
    useradd -r -g tomcat tomcat && \
    rm -rf /usr/local/tomcat/webapps/* && \
    chown -R tomcat:tomcat /usr/local/tomcat

# Copia il file .war mantenendolo di proprietà di root (sola lettura per l'utente tomcat)
COPY target/*.war /usr/local/tomcat/webapps/ROOT.war

# Esegue il container come utente non privilegiato
USER tomcat

# Espone la porta 8080
EXPOSE 8080

# Comando di avvio di Tomcat
CMD ["catalina.sh", "run"]
```

**Scelte di hardening implementate:**

| Scelta Tecnica | Beneficio di Sicurezza |
| :--- | :--- |
| **Utente non privilegiato (`USER tomcat`)** | Crea un utente e un gruppo di sistema dedicati (`useradd -r -g tomcat tomcat`) ed esegue Tomcat senza privilegi di `root`, limitando l'impatto di eventuali vulnerabilità applicative. |
| **Rimozione webapps predefinite** | `rm -rf /usr/local/tomcat/webapps/*` elimina le applicazioni di default (`manager`, `host-manager`, `docs`, `examples`), riducendo la superficie d'attacco ed evitando l'esposizione di console amministrative. |
| **Avvio in forma exec (`CMD ["catalina.sh", "run"]`)** | Avvia Tomcat direttamente, garantendo la corretta ricezione dei segnali per uno spegnimento ordinato del container. |
| **Zero credenziali nell'immagine** | Nessun segreto o password è presente nei layer dell'immagine; i parametri di connessione al database vengono iniettati a runtime tramite `CATALINA_OPTS`. |

---

### 7.2 Docker Compose & Isolamento di Rete

Il file [`CinnamonStichesShop/docker-compose.yml`](CinnamonStichesShop/docker-compose.yml) orchestra i due servizi (`db` e `app`) su una rete bridge dedicata creata automaticamente da Docker Compose, consentendo ai container di comunicare tramite DNS interno (`db:3306`) e persistendo i dati su volume nominato:

```yaml
version: '3.8'
services:
  db:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: CinnamonStichesShop
    volumes:
      - mysql_data:/var/lib/mysql
      - ./database/popolamento.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3307:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 5s
      timeout: 5s
      retries: 10

  app:
    image: salvatore01/cinnamon-stitches-shop:latest
    build: .
    ports:
      - "8080:8080"
    environment:
      - CATALINA_OPTS=-DDB_PASSWORD=${DB_PASSWORD}
    depends_on:
      db:
        condition: service_healthy

volumes:
  mysql_data:
```

**Configurazioni chiave dell'orchestrazione:**

| Componente / Direttiva | Funzione e Motivazione |
| :--- | :--- |
| **`healthcheck` + `depends_on`** | Il container `app` (Tomcat) avvia l'applicazione solo quando il container `db` (MySQL 8.0) ha superato il controllo `mysqladmin ping` (`condition: service_healthy`). |
| **Inizializzazione automatica schema (`popolamento.sql`)** | Monta `./database/popolamento.sql` in `/docker-entrypoint-initdb.d/init.sql` per creare automaticamente tabelle, vincoli e dati iniziali al primo avvio del volume `mysql_data`. |
| **Mappatura porte `3307:3306`** | Espone MySQL sull'host sulla porta `3307` per evitare conflitti con eventuali istanze MySQL locali sulla porta standard `3306`, mantenendo la porta interna `3306` sulla rete Docker. |
| **Iniezione esterna delle credenziali** | Le password (`${MYSQL_ROOT_PASSWORD}` e `${DB_PASSWORD}`) sono lette dal file `.env` locale o dall'ambiente dell'host e passate alla JVM tramite `CATALINA_OPTS=-DDB_PASSWORD=...`, senza mai essere salvate nel repository. |

**Avvio rapido in locale:**

```bash
# 1. Clona il repository
git clone [https://github.com/salvo-sec/CinnamonStichesShop.git](https://github.com/salvo-sec/CinnamonStichesShop.git)
cd CinnamonStichesShop

# 2. Configura le variabili d'ambiente richieste (es. in un file .env non tracciato da Git)
export MYSQL_ROOT_PASSWORD=<password_db>
export DB_PASSWORD=<password_db>

# 3. Avvia l'intero stack (MySQL 8.0 + Tomcat 9)
docker compose up -d

# L'applicazione sarà raggiungibile su: http://localhost:8080/
```

---

### 7.3 Immagine Pubblicata su Docker Hub

- **Repository Docker Hub:** [`salvatore01/cinnamon-stitches-shop`](https://hub.docker.com/r/salvatore01/cinnamon-stitches-shop)
- **Tag pubblicato:** `latest`
- **Politica di rilascio:** l'immagine viene costruita e pubblicata automaticamente dal job `docker-push` della pipeline CI/CD **esclusivamente** su `push` verso il branch `main` e solo dopo il superamento di tutti i gate di sicurezza (`gitguardian`, `build-and-test`, `sonarcloud`, `snyk-sca` e `snyk-container`).

```bash
# Scarica l'ultima immagine verificata dalla pipeline DevSecOps
docker pull salvatore01/cinnamon-stitches-shop:latest
```

## 8. Conformità OWASP Top 10

La postura di sicurezza di **CinnamonStichesShop** è valutata rispetto alle categorie dell'**OWASP Top 10 (2021)** combinando difese architetturali nel codice applicativo, controlli automatici nella pipeline DevSecOps (**GitGuardian**, **SonarCloud**, **Snyk**) e verifica comportamentale a runtime tramite la suite di **68 test (JUnit 5 + Mockito + H2)**.

| Categoria OWASP Top 10 (2021) | Stato | Verifiche & Suite di Test | Misure Implementate nel Progetto |
| :--- | :---: | :--- | :--- |
| **A01 — Broken Access Control** | **Protetto** | `AdminFilterH2Test`, `UserFilterH2Test`, `EffettuaOrdineServletH2Test`, `ModificaProdottoServletH2Test`, `RedirAdminServletH2Test`, `OrdineDAOH2Test` *(24 test)* | Controllo centralizzato dei ruoli tramite `AdminFilter` (`/admin/*`) e `UserFilter` (`CWE-862`); verifica sessione attiva prima del checkout; isolamento dello storico ordini per `idCliente` nei DAO per prevenire accessi **IDOR** (`CWE-639`). |
| **A02 — Cryptographic Failures** | **Protetto** | **GitGuardian** (`ggshield`), `UtenteDAOH2Test`, **SonarCloud** | Rimozione completa delle credenziali database hardcoded dal repository e dalla storia Git (`0 Open incidents`); iniezione delle password a runtime tramite variabili d'ambiente (`CATALINA_OPTS=-DDB_PASSWORD=...`, `MYSQL_ROOT_PASSWORD`). |
| **A03 — Injection** | **Protetto** | `SanitizerTest`, `UtenteDAOH2Test`, `ProdottoDAOH2Test`, `OrdineDAOH2Test`, `PreferitiDAOH2Test`, `LoginInputValidationTest`, `RegistrazioneInputValidationTest`, `AggiungiProdottoInputValidationTest` *(28 test)* + **SonarCloud** | Utilizzo sistematico di query parametriche `PreparedStatement` in tutti i DAO contro **SQL Injection** (`CWE-89`, regola `java:S2077`); bonifica preventiva degli input tramite `Sanitizer` contro **Cross-Site Scripting (XSS)** (`CWE-79`) e validazione dei campi dei form (CAP, parametri numerici e testuali). |
| **A04 — Insecure Design** | **Protetto** | `CarrelloTest`, `ProdottoCarrelloTest`, `CarrelloServletH2Test`, `EffettuaOrdineServletH2Test`, `OrdinaElementiServletH2Test`, `VerificaCarrelloServletH2Test` *(18 test)* | Validazione lato server della disponibilità reale degli articoli su database (`isDisponibile`) prima della finalizzazione dell'ordine; ricalcolo server-side dei totali e delle quantità del carrello; gestione atomica del salvataggio ordine/dettagli e svuotamento carrello post-acquisto. |
| **A05 — Security Misconfiguration** | **Protetto** | `DataAccessExceptionTest` *(2 test)*, **SonarCloud** (`129` issue risolte), **Snyk Container** | Hardening del `Dockerfile` (`USER tomcat` non-root, `ROOT.war` di sola lettura, rimozione delle webapps amministrative di default di Tomcat); gestione centralizzata delle pagine di errore (`web.xml` + `/view/error.jsp`) per evitare leak di stack trace (`CWE-209`); rimozione di 25 stampe di debug in produzione (`java:S4507`). |
| **A06 — Vulnerable and Outdated Components** | **Protetto** | **Snyk SCA** (`pom.xml`), **Snyk Container** (`Dockerfile` + `ROOT.war`) | Scansione continua delle dipendenze Maven e dei layer container con soglia bloccante `--severity-threshold=high`; aggiornamento di `com.mysql:mysql-connector-j` da `9.2.0` a **`9.3.0`** con risoluzione della vulnerabilità High **CWE-276** (`0` CVE High/Critical residue). |
| **A07 — Identification and Authentication Failures** | **Protetto** | `LoginServletH2Test`, `RegistraUtenteServletH2Test`, `UserFilterH2Test`, `AdminFilterH2Test`, `LoginInputValidationTest` *(14 test)* | Gestione controllata dello stato di autenticazione e dei privilegi (`isLogged`, `isAdmin`) su `HttpSession`; controllo unicità username/email in fase di registrazione e sanitizzazione/validazione dei parametri di login. |
| **A08 — Software and Data Integrity Failures** | **Protetto** | **SonarCloud** (`githubactions:S7637`, `Web:S5725`), `.github/workflows/pipeline.yml` | **Commit SHA-1 pinning** completo su tutte le GitHub Actions di terze parti per prevenire attacchi alla supply chain CI/CD; aggiunta di attributi **Subresource Integrity (`integrity` + `crossorigin`)** sulle risorse esterne nelle JSP; condivisione controllata degli artefatti compilati (`build-artifacts`) prima del deploy su Docker Hub. |
| **A09 — Security Logging and Monitoring Failures** | **Protetto** | `DataAccessExceptionTest`, **SonarCloud** (`java:S4507`, `java:S2095`), **GitHub Actions** | Eliminazione di output di debug non controllati su console; incapsulamento delle eccezioni SQL in `DataAccessException` con reindirizzamento sicuro verso `/view/error.jsp`; tracciabilità centralizzata di ogni esecuzione dei gate di sicurezza (GitGuardian, JaCoCo, SonarCloud, Snyk) nei log della pipeline CI/CD. |
| **A10 — Server-Side Request Forgery (SSRF)** | **Non Applicabile** | **SonarCloud SAST** (`0` Security issues) | L'applicazione non effettua richieste HTTP lato server verso URL forniti dall'utente né espone funzionalità di fetch remoto; l'intero codebase (`5.6k LoC`) è verificato staticamente con Security Rating **A**. |

## 9. Riepilogo Finale

| Metrica / Indicatore | Valore Raggiunto |
| :--- | :---: |
| **Test automatizzati totali** | **68** (`15` unitari `model` + `53` funzionali H2 — `0 Failures, 0 Errors`) |
| **Classi di test** | **22** *(+ 2 classi base astratte `BaseH2Test` e `BaseServletH2Test`)* |
| **Aree OWASP Top 10 presidiate** | **9 / 9 applicabili** *(A01–A09 protette; A10 SSRF non applicabile)* |
| **Secret Scanning (GitGuardian)** | **0 Open incidents** *(storia Git bonificata, credenziali esternalizzate)* |
| **Vulnerabilità Snyk SCA (`pom.xml`)** | **1 High (CWE-276) → 0** *(aggiornamento `mysql-connector-j:9.3.0`)* |
| **Vulnerabilità Snyk Container (`Dockerfile`)** | **0 Critical / 0 High** *(34 Med/Low upstream OS base image documentate)* |
| **Issue SonarCloud risolte (Overall Code)** | **129 → 0** (`-45` Security, `-78` Reliability, `-6` Maintainability) |
| **Quality Gate SonarCloud** | **PASSED** (`0` New Issues) |
| **Coverage New Code (JaCoCo)** | **86.82%** *(soglia Quality Gate: `≥ 80.0%`)* |
| **Duplicazioni New Code** | **0.0%** *(soglia Quality Gate: `≤ 3.0%`)* |
| **Rating SonarCloud (Security / Reliability / Maintainability)** | **A / A / A** |
| **Immagine Docker Hub** | Pubblica [`salvatore01/cinnamon-stitches-shop:latest`](https://hub.docker.com/r/salvatore01/cinnamon-stitches-shop) |
| **Pipeline DevSecOps CI/CD** | Completa [`.github/workflows/pipeline.yml`](.github/workflows/pipeline.yml) |
