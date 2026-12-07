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
| **Report Sicurezza (Docs)** | [`docs/README_GitGuardian.md`](docs/README_GitGuardian.md) · [`docs/README_SonarCloud.md`](docs/README_SonarCloud.md) · [`docs/README_Snyk.md`](docs/README_Snyk.md) |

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
   - [2.4 Struttura del Repository](#24-struttura-del-repository)
3. [API Reference & Mappatura Servlet](#3-api-reference--mappatura-servlet)
4. [Metodologia e Flusso DevSecOps](#4-metodologia-e-flusso-devsecops)
5. [Sicurezza e Strumenti di Analisi](#5-sicurezza-e-strumenti-di-analisi)
   - [5.1 GitGuardian — Secret Scanning](#51-gitguardian--secret-scanning)
   - [5.2 SonarCloud — Full-Stack SAST, Code Quality & Coverage](#52-sonarcloud--full-stack-sast-code-quality--coverage)
   - [5.3 Snyk — Software Composition Analysis & Container Scanning](#53-snyk--software-composition-analysis--container-scanning)
   - [5.4 Suite di Test di Sicurezza e Funzionali (JUnit 5 + H2)](#54-suite-di-test-di-sicurezza-e-funzionali-junit-5--h2)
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

* **Model (`src/model`):**
  * **Entity / Bean:** `Utente`, `Prodotto`, `Ordine`, `Carrello`, `ProdottoCarrello`, `Preferiti`;
  * **Data Access Object (DAO):** `UtenteDAO`, `ProdottoDAO`, `OrdineDAO`, `PreferitiDAO`;
  * **Infrastruttura e Sicurezza:** `MainContext` (configurazione e gestione delle connessioni JDBC), `Sanitizer` (sanitizzazione dell'input utente contro Cross-Site Scripting) e `Upload` (validazione e salvataggio sicuro dei file immagine caricati dall'amministratore).
* **Controller (`src/control`):**
  * **Filtri di Sicurezza (`control.general`):** `AdminFilter` e `UserFilter` per il controllo centralizzato degli accessi basato sui ruoli;
  * **Servlet Pubbliche e Carrello (`control.general`, `control.Prodotto`):** `IndexServlet`, `AboutServlet`, `LoginServlet`, `LogoutServlet`, `CarrelloServlet`, `VerificaCarrelloServlet`, `CatalogoServlet`, `ControllaDisponibilitàServlet`, `OrdinaElementiServlet`;
  * **Servlet Utente (`control.Utente`):** `AccountServlet`, `RedirectAccount`, `ModificaAccountServlet`, `RegistraUtenteServlet`, `RegistrazioneServlet`, `EffettuaOrdineServlet`, `OrdiniServlet`, `DettagliOrdineServlet`, `PreferitiServlet`;
  * **Servlet Amministrative (`control.Admin`):** `RedirAdminServlet`, `AdminOrdiniServlet`, `CercaOrdiniServlet`, `CercaOrdineIdServlet`, `AggiungiProdottoServlet`, `ModificaProdottoServlet`, `AggiornaProdottoServlet`.
* **View (`WebContent/view`):** 20 pagine JSP (`index.jsp`, `catalogo.jsp`, `carrelloView.jsp`, `login.jsp`, `registrazione.jsp`, `account.jsp`, `modificaAccount.jsp`, `ordini.jsp`, `dettagliOrdine.jsp`, `preferiti.jsp`, `aboutus.jsp`, `amministrazione.jsp`, `aggiungiProdotto.jsp`, `amministraProdotti.jsp`, `modificaProdotto.jsp`, `ordiniAmministratore.jsp`, `amministraUtenti.jsp`, `header.jsp`, `footer.jsp`, `error.jsp`) supportate dai fogli di stile in `WebContent/styles/` e dagli script di validazione in `WebContent/scripts/`.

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
