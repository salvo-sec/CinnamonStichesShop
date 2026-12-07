# SonarCloud — SAST, Code Quality & Code Coverage

* **Strumento:** SonarCloud (`SonarSource`)
* **Scanner & Integrazione:** `SonarSource/sonarqube-scan-action@v5` + JaCoCo `0.8.12`
* **Tipi di analisi:**
    * **SonarCloud SAST** — analisi statica del codice sorgente per l'individuazione di vulnerabilità (CWE), security hotspot, bug di affidabilità;
    * **SonarCloud Quality** — analisi della manutenibilità, code smell, duplicazioni di codice;
    * **SonarCloud Coverage** — misurazione della copertura del codice tramite integrazione con JaCoCo durante la fase di test Maven.

---

## Indice

1. [Introduzione](#1-introduzione)
    * [1.1 Flusso metodologico adottato](#11-flusso-metodologico-adottato)
    * [1.2 Integrazione nella pipeline CI/CD](#12-integrazione-nella-pipeline-cicd)
    * [1.3 Obiettivi dell'analisi](#13-obiettivi-dellanalisi)
2. [Configurazione](#2-configurazione)
    * [2.1 Dipendenze aggiunte al `pom.xml`](#21-dipendenze-aggiunte-al-pomxml)
    * [2.2 Plugin Maven per build, test e coverage](#22-plugin-maven-per-build-test-e-coverage)
    * [2.3 Configurazione `sonar-project.properties`](#23-configurazione-sonar-projectproperties)
    * [2.4 Workflow GitHub Actions (`pipeline.yml`)](#24-workflow-github-actions-pipelineyml)
    * [2.5 Quality Gate "Sonar way"](#25-quality-gate-sonar-way)
3. [Suite di Test di Sicurezza e Funzionali (JUnit 5 + H2)](#3-suite-di-test-di-sicurezza-e-funzionali-junit-5--h2)
4. [Cronologia delle Scansioni e Remediation](#4-cronologia-delle-scansioni-e-remediation)
    * [4.1 Fase 1 — Baseline iniziale e analisi full-stack](#41-fase-1--baseline-iniziale-e-analisi-full-stack)
    * [4.2 Fase 2 — Hardening del backend Java (`src/`)](#42-fase-2--hardening-del-backend-java-src)
    * [4.3 Fase 3 — Hardening CI/CD (Commit SHA Pinning) e Container (`Dockerfile`)](#43-fase-3--hardening-cicd-commit-sha-pinning-e-container-dockerfile)
    * [4.4 Fase 4 — Espansione dello scope a `WebContent` e remediation frontend](#44-fase-4--espansione-dello-scope-a-webcontent-e-remediation-frontend)
    * [4.5 Changelog delle iterazioni](#45-changelog-delle-iterazioni)
5. [Riepilogo delle 129 Issue Risolte](#5-riepilogo-delle-129-issue-risolte)
    * [5.1 Distribuzione per categoria e severità](#51-distribuzione-per-categoria-e-severità)
    * [5.2 Blocker risolte (5)](#52-blocker-risolte-5)
    * [5.3 High risolte (26)](#53-high-risolte-26)
    * [5.4 Medium risolte (69)](#54-medium-risolte-69)
    * [5.5 Low risolte (29)](#55-low-risolte-29)
6. [Dettaglio Tecnico delle Remediation Principali](#6-dettaglio-tecnico-delle-remediation-principali)
    * [6.1 Resource Leak JDBC e Try-with-Resources (`java:S2095`)](#61-resource-leak-jdbc-e-try-with-resources-javas2095)
    * [6.2 Supply Chain Security nelle GitHub Actions (`githubactions:S7637`)](#62-supply-chain-security-nelle-github-actions-githubactionss7637)
    * [6.3 Prevenzione SQL Injection e confronti sicuri tra stringhe (`java:S2077`, `java:S4973`)](#63-prevenzione-sql-injection-e-confronti-sicuri-tra-stringhe-javas2077-javas4973)
    * [6.4 Rimozione delle funzionalità di debug in produzione (`java:S4507`)](#64-rimozione-delle-funzionalità-di-debug-in-produzione-javas4507)
    * [6.5 Subresource Integrity (SRI) e Hardening Frontend (`WebContent/`)](#65-subresource-integrity-sri-e-hardening-frontend-webcontent)
    * [6.6 Hardening del Container Tomcat (`Dockerfile`)](#66-hardening-del-container-tomcat-dockerfile)
7. [Risultati Finali della Dashboard SonarCloud](#7-risultati-finali-della-dashboard-sonarcloud)
    * [7.1 Metriche New Code](#71-metriche-new-code)
    * [7.2 Metriche Overall Code](#72-metriche-overall-code)
8. [Azzeramento del Debito Tecnico](#8-azzeramento-del-debito-tecnico)
    * [8.1 Strategia di risoluzione](#81-strategia-di-risoluzione)
    * [8.2 Tabella riepilogativa delle categorie eliminate](#82-tabella-riepilogativa-delle-categorie-eliminate)
9. [Confronto con GitGuardian e Snyk](#9-confronto-con-gitguardian-e-snyk)
    * [9.1 Ruolo dei tre tool nella pipeline DevSecOps](#91-ruolo-dei-tre-tool-nella-pipeline-devsecops)
    * [9.2 Copertura dei finding tra gli strumenti](#92-copertura-dei-finding-tra-gli-strumenti)
    * [9.3 Complementarità delle analisi](#93-complementarità-delle-analisi)
10. [Considerazioni Finali](#10-considerazioni-finali)
    * [10.1 Punti di forza](#101-punti-di-forza)
    * [10.2 Trade-off documentati](#102-trade-off-documentati)

---

## 1. Introduzione

**SonarCloud** (SonarQube Cloud) è una piattaforma cloud di analisi statica del codice sorgente (SAST) sviluppata da SonarSource per il monitoraggio continuo della sicurezza, dell'affidabilità e della qualità del software all'interno dei flussi DevSecOps. Nel progetto **CinnamonStichesShop** (applicazione web e-commerce Java EE basata su Servlet, JSP, Apache Tomcat 9 e MySQL 8.0), SonarCloud è stato configurato per analizzare l'intero stack applicativo valutando cinque dimensioni fondamentali:

* **Security:** individuazione di vulnerabilità note (CWE/OWASP), esposizione di funzionalità di debug, rischi di supply chain e *Security Hotspot*;
* **Reliability:** rilevamento di bug logici e problemi di affidabilità;
* **Maintainability:** individuazione di *code smell*, duplicazioni strutturali e violazioni di accessibilità/standard HTML/CSS;
* **Coverage:** misurazione puntuale delle righe di codice eseguite dai test automatizzati;
* **Duplications:** controllo della percentuale di blocchi di codice duplicati sia sul codice di recente introduzione (*New Code*) sia sull'intero repository (*Overall Code*).

### 1.1 Flusso metodologico adottato

| Fase | Attività | Strumento / Artefatto |
| :---: | :--- | :--- |
| **1** | Implementazione della suite di 68 test unitari e funzionali di sicurezza (OWASP) | JUnit 5 + Mockito + AssertJ + H2 |
| **2** | Individuazione e correzione delle vulnerabilità applicative (SQL Injection, XSS, RBAC, IDOR) | Code Review + `Sanitizer` + `PreparedStatement` |
| **3** | Configurazione di Maven (`jacoco-maven-plugin`) e integrazione di SonarCloud nella pipeline CI/CD | `pom.xml` + `pipeline.yml` |
| **4** | Scansione SAST del backend Java (`src/`) e risoluzione delle issue Blocker, Medium e Low | SonarCloud + Java 17 |
| **5** | Hardening della pipeline CI/CD (Commit SHA Pinning) e del container (`USER tomcat`) | `.github/workflows/pipeline.yml` + `Dockerfile` |
| **6** | Espansione dello scope a `sonar.sources=src,WebContent,Dockerfile` e risoluzione delle 80 issue frontend (SRI, CSS, WCAG) | `sonar-project.properties` + JSP/CSS |
| **7** | Verifica finale del Quality Gate e azzeramento completo delle 129 segnalazioni sull'intero repository | Dashboard SonarCloud (`A / A / A`) |

### 1.2 Integrazione nella pipeline CI/CD

L'esecuzione di SonarCloud è completamente automatizzata all'interno del workflow GitHub Actions `.github/workflows/pipeline.yml` ad ogni `push` e `pull_request` sui branch `main` e `master`:

1. **Gate preliminare (`gitguardian`):** verifica l'assenza di segreti hardcoded nell'intera storia Git (`fetch-depth: 0`) prima di avviare qualsiasi operazione di build.
2. **Compilazione, Test e Coverage (`build-and-test`):** esegue `mvn clean verify` con JDK 17 (Temurin), compila i sorgenti in `target/classes`, lancia i 68 test JUnit 5 e produce il report `target/site/jacoco/jacoco.xml` tramite JaCoCo. La cartella `target/` viene salvata come artifact della run (`build-artifacts`).
3. **Analisi SAST (`sonarcloud`):** scarica `build-artifacts`, effettua il checkout completo del repository (`fetch-depth: 0`) per consentire il calcolo differenziale sul *New Code* e avvia `SonarSource/sonarqube-scan-action@v5` autenticandosi tramite il secret `SONAR_TOKEN`.
4. **Quality Gate Bloccante (`docker-push`):** grazie alla proprietà `sonar.qualitygate.wait=true` e alla clausola `needs: [sonarcloud, snyk-sca, snyk-container]`, l'immagine Docker non viene costruita né pubblicata su DockerHub se il Quality Gate non risulta **Passed**.

### 1.3 Obiettivi dell'analisi

* **Garanzia di copertura sul nuovo codice:** mantenere una *New Code Coverage* superiore o uguale all'**80%** e una percentuale di duplicazioni inferiore o uguale al **3%**.
* **Analisi SAST Full-Stack:** estendere il perimetro di controllo oltre il solo backend Java includendo anche le pagine JSP, i fogli di stile CSS, gli script client-side e il `Dockerfile`.
* **Azzeramento del debito tecnico:** risolvere tutte le 129 segnalazioni storiche e recenti fino a ottenere **0 Open Issues** e rating **A** su *Security*, *Reliability* e *Maintainability*.

---

## 2. Configurazione

### 2.1 Dipendenze aggiunte al `pom.xml`

Per eseguire i test di sicurezza e produrre le metriche di copertura senza dipendere da un'istanza MySQL esterna durante la CI, sono state configurate le seguenti dipendenze con `<scope>test</scope>` in `CinnamonStichesShop/pom.xml`:

| Dipendenza | GroupId / ArtifactId | Versione | Ruolo |
| :--- | :--- | :---: | :--- |
| **JUnit Jupiter API** | `org.junit.jupiter:junit-jupiter-api` | `5.10.2` | Framework per la scrittura dei test unitari e funzionali |
| **JUnit Jupiter Params** | `org.junit.jupiter:junit-jupiter-params` | `5.10.2` | Esecuzione di test parametrici (`@ParameterizedTest`) su payload malevoli |
| **JUnit Jupiter Engine** | `org.junit.jupiter:junit-jupiter-engine` | `5.10.2` | Motore di esecuzione dei test JUnit 5 |
| **Mockito Core** | `org.mockito:mockito-core` | `5.11.0` | Simulazione di `HttpServletRequest`, `HttpServletResponse` e `HttpSession` |
| **AssertJ Core** | `org.assertj:assertj-core` | `3.25.3` | Asserzioni fluent ad alta leggibilità |
| **H2 Database** | `com.h2database:h2` | `2.2.224` | Database SQL in-memory per testare realmente i DAO e le query JDBC |

### 2.2 Plugin Maven per build, test e coverage

| Plugin | GroupId / ArtifactId | Versione | Ruolo nella Build |
| :--- | :--- | :---: | :--- |
| **Build Helper Maven Plugin** | `org.codehaus.mojo:build-helper-maven-plugin` | `3.4.0` | Mappa le directory non standard `src` e `src/test/java` nel ciclo di vita Maven |
| **Maven Compiler Plugin** | `org.apache.maven.plugins:maven-compiler-plugin` | `3.13.0` | Compilazione con target `Java 17` (`<maven.compiler.release>17</maven.compiler.release>`) |
| **Maven Surefire Plugin** | `org.apache.maven.plugins:maven-surefire-plugin` | `3.2.5` | Esecuzione automatica dei 68 test JUnit 5 nella fase `test` |
| **JaCoCo Maven Plugin** | `org.jacoco:jacoco-maven-plugin` | `0.8.12` | Strumentazione bytecode (`prepare-agent`) e generazione del report XML (`report` in fase `verify`) |
| **Maven WAR Plugin** | `org.apache.maven.plugins:maven-war-plugin` | `3.4.0` | Impacchettamento dell'artefatto web includendo `WebContent` |

### 2.3 Configurazione `sonar-project.properties`

Il file `CinnamonStichesShop/sonar-project.properties` definisce l'identificativo del progetto su SonarCloud, l'ambito full-stack dei sorgenti da analizzare, i binari compilati e il percorso del report JaCoCo:

```properties
sonar.organization=salvo-sec
sonar.projectKey=salvo-sec_CinnamonStichesShop
sonar.projectName=CinnamonStichesShop
sonar.projectVersion=1.0
sonar.sources=src,WebContent,Dockerfile
sonar.exclusions=src/test/**
sonar.tests=src/test/java
sonar.java.binaries=target/classes
sonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
sonar.qualitygate.wait=true
```

### 2.4 Workflow GitHub Actions (`pipeline.yml`)

Estratto dei job `build-and-test` e `sonarcloud` da `.github/workflows/pipeline.yml`:

```yaml
  build-and-test:
    name: Build, Security Tests & Coverage
    runs-on: ubuntu-latest
    needs: gitguardian
    defaults:
      run:
        working-directory: CinnamonStichesShop
    steps:
      - name: Checkout repository
        uses: actions/checkout@34e114876b0b11c390a56381ad16ebd13914f8d5 # v4

      - name: Set up JDK 17
        uses: actions/setup-java@be666c2fcd27ec809703dec50e509c2fdc7f6654 # v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'maven'

      - name: Build & Run Security Tests (JUnit + H2 + JaCoCo)
        run: mvn clean verify

      - name: Upload Build & Coverage Artifacts
        uses: actions/upload-artifact@043fb46d1a93c77aae656e7c1c64a875d1fc6a0a # v7
        with:
          name: build-artifacts
          path: CinnamonStichesShop/target/
          retention-days: 1

  sonarcloud:
    name: SonarCloud SAST & Code Quality
    runs-on: ubuntu-latest
    needs: build-and-test
    steps:
      - name: Checkout repository
        uses: actions/checkout@34e114876b0b11c390a56381ad16ebd13914f8d5 # v4
        with:
          fetch-depth: 0

      - name: Download Build & Coverage Artifacts
        uses: actions/download-artifact@3e5f45b2cfb9172054b4087a40e8e0b5a5461e7c # v8
        with:
          name: build-artifacts
          path: CinnamonStichesShop/target/

      - name: SonarCloud Scan
        uses: SonarSource/sonarqube-scan-action@3d3bf133e79b217be7d42989e82f737d396f7bb3 # v5
        with:
          projectBaseDir: CinnamonStichesShop
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
          SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}
```

### 2.5 Quality Gate "Sonar way"

| Condizione Quality Gate | Soglia Richiesta | Esito Finale |
| :--- | :---: | :---: |
| **New Issues** | `0` | **Passed** (`0`) |
| **New Code Coverage** | `≥ 80.0%` | **Passed** (`86.82%`) |
| **New Code Duplications** | `≤ 3.0%` | **Passed** (`0.0%`) |
| **Security Rating** | `A` | **Passed** (`A`) |
| **Reliability Rating** | `A` | **Passed** (`A`) |
| **Maintainability Rating** | `A` | **Passed** (`A`) |
| **Security Hotspots Reviewed** | `100%` | **Passed** (`0` hotspot aperti) |

---

## 3. Suite di Test di Sicurezza e Funzionali (JUnit 5 + H2)

Per verificare l'efficacia delle misure di difesa applicative e alimentare la copertura JaCoCo su SonarCloud, è stata implementata una suite di **41 classi di test** per un totale di **68 test automatizzati** in `CinnamonStichesShop/src/test/java`:

| Package / Area Applicativa | Classi di Test | Numero Test | Contesto di Verifica e Controlli di Sicurezza |
| :--- | :---: | :---: | :--- |
| `model` (DAO, Bean, `Sanitizer`, `ConPool`) | 14 | 34 | Prevenzione **SQL Injection (CWE-89)** tramite `PreparedStatement` su database H2 in-memory, sanitizzazione input contro **Cross-Site Scripting (XSS, CWE-79)** nella classe `Sanitizer`, gestione carrello, ordini, carte e anagrafica utente. |
| `control.general` | 8 | 14 | Verifica dei flussi di autenticazione (`LoginServlet`), registrazione utenti, gestione sicura della sessione HTTP, filtri di controllo accessi e operazioni sul carrello. |
| `control.Admin` | 7 | 10 | Controllo dell'autorizzazione basata sui ruoli (**RBAC / CWE-862**): blocco degli utenti non amministratori sulle servlet di gestione prodotti (`AggiungiProdottoServlet`, `AggiornaProdottoServlet`, `ModificaProdottoServlet`) e ordini (`AdminOrdiniServlet`, `CercaOrdiniServlet`). |
| `control.Utente` | 9 | 6 | Isolamento dei dati personali dell'utente autenticato (**IDOR / CWE-639**): verifica che ordini, dettagli d'acquisto e preferiti siano accessibili esclusivamente al legittimo proprietario. |
| `control.Prodotto` | 3 | 4 | Validazione dei parametri di ricerca, filtraggio per materiale/prezzo, ordinamento catalogo e controllo disponibilità prodotti. |
| **TOTALE SUITE** | **41** | **68** | **0 Failures, 0 Errors — Coverage New Code: 86.82%** |

---

## 4. Cronologia delle Scansioni e Remediation

### 4.1 Fase 1 — Baseline iniziale e analisi full-stack
Nella prima analisi effettuata sull'intero repository di `CinnamonStichesShop`, SonarCloud ha rilevato **129 segnalazioni complessive** distribuite tra backend Java (`33`), configurazioni CI/CD GitHub Actions (`14`), `Dockerfile` (`2`) e livello di presentazione web in `WebContent/` (`80` tra CSS e JSP), evidenziando criticità bloccanti di *Reliability*, vulnerabilità *High* di *Security* nella supply chain della pipeline e carenze di accessibilità e integrità delle risorse esterne lato client.

### 4.2 Fase 2 — Hardening del backend Java (`src/`)
Il primo ciclo di remediation si è concentrato sul codice sorgente Java applicativo (`33` issue):
* **Chiusura risorse JDBC (`java:S2095` — 4 Blocker):** incapsulamento di tutti i `PreparedStatement` e `ResultSet` in costrutti `try-with-resources` all'interno di `OrdineDAO.java`.
* **Query SQL e confronti (`java:S2077`, `java:S4973` — 4 Medium):** verifica e messa in sicurezza delle query dinamiche in `OrdineDAO.java` e `UtenteDAO.java`, e sostituzione del confronto tra riferimenti `==` con `.equals()` nelle servlet amministrative `AggiornaProdottoServlet` e `AggiungiProdottoServlet`.
* **Pulizia debug in produzione (`java:S4507` — 25 Low):** rimozione sistematica di tutte le stampe di debug e `printStackTrace()` da 17 Servlet e da `OrdineDAO.java`.

### 4.3 Fase 3 — Hardening CI/CD (Commit SHA Pinning) e Container (`Dockerfile`)
Il secondo ciclo ha messo in sicurezza l'infrastruttura di build e rilascio (`16` issue):
* **Commit SHA Pinning (`githubactions:S7637` — 14 High):** sostituzione dei tag mutabili (`@v4`, `@v5`, `@v1`) con l'hash SHA-1 completo a 40 caratteri per tutte le GitHub Actions in `.github/workflows/pipeline.yml`, ed eliminazione del file workflow duplicato presente nella sottocartella `CinnamonStichesShop/.github/workflows/pipeline.yml`.
* **Container Hardening (`docker:S6471`, `docker:S6504` — 2 Low):** configurazione dell'utente non privilegiato `tomcat` nel `Dockerfile`, rimozione delle webapps predefinite di Tomcat e impostazione dei permessi corretti sulle directory applicative.

### 4.4 Fase 4 — Espansione dello scope a `WebContent` e remediation frontend
Dopo aver stabilizzato il backend con `sonar.sources=src` (dove la dashboard mostrava `2.7k Lines of code` e rating `A/A/A`), lo scope di analisi è stato esteso all'intero stack tramite `sonar.sources=src,WebContent,Dockerfile` (`5.6k Lines of code`), risolvendo contestualmente tutte le **80 segnalazioni** presenti nel frontend:
* **Subresource Integrity (`Web:S5725` — 2 Low Security):** aggiunta degli attributi `integrity` (hash SHA-384) e `crossorigin="anonymous"` alle risorse CDN della libreria AOS in `WebContent/view/index.jsp`.
* **Correzione fogli di stile (`css:S9424`, `css:S4670`, `css:S4658`, `css:S4662` — 9 Reliability):** risoluzione del valore non valido `","` su `flex` (`Blocker`), conversione dei selettori di tipo inesistenti `im1` e `im2` nelle classi `.im1` e `.im2` (`6 High`), correzione dello pseudo-selettore `:hoover` in `:hover` e rimozione della proprietà `padding` duplicata in `WebContent/styles/page.css`.
* **Accessibilità WCAG 2.1 Level A e validità HTML (`69` issue su 20 JSP):** conversione dei 6 `id` duplicati (`bottoniTabella`, `im1`, `im2`) in classi CSS, aggiunta dell'attributo `lang="it"` al tag `<html>` su tutte le 20 pagine JSP, associazione esplicita `<label for="...">` / `id` (e `aria-label` in `carrelloView.jsp`) su 41 campi di input, rimozione dell'attributo `autofocus` in `aggiungiProdotto.jsp` e aggiunta di `role="button"`, `tabindex="0"` e gestione eventi tastiera in `header.jsp`.

### 4.5 Changelog delle iterazioni

| Iterazione | Intervento Eseguito | Impatto su SonarCloud |
| :--- | :--- | :--- |
| **Baseline** | Scansione iniziale full-stack del repository legacy | Rilevate **129 issue** (5 Blocker, 26 High, 69 Medium, 29 Low) |
| **Iterazione 1** | Implementazione suite 68 test (JUnit 5 + Mockito + H2) + JaCoCo | Coverage sul New Code portata all'**86.82%** (`≥ 80%`) |
| **Iterazione 2** | Fix backend Java: `try-with-resources` (`S2095`), SQL (`S2077`), `.equals()` (`S4973`), rimozione 25 debug (`S4507`) | Azzerate tutte le **33 issue** in `src/` |
| **Iterazione 3** | Commit SHA pinning in `.github/workflows/pipeline.yml` + rimozione duplicato + hardening `Dockerfile` | Azzerate le **14 High** CI/CD e le **2 Low** Docker |
| **Iterazione 4** | SRI su `index.jsp`, fix CSS su `page.css`, WCAG (`lang="it"`, `label`/`id`, rimozione `id` duplicati) su 20 JSP + `sonar.sources=src,WebContent,Dockerfile` | Azzerate tutte le **80 issue** in `WebContent/`; `5.6k LoC`, **Quality Gate PASSED**, rating **A / A / A** con **0 Open Issues** |

---

## 5. Riepilogo delle 129 Issue Risolte

### 5.1 Distribuzione per categoria e severità

| Severità | Security | Reliability | Maintainability / Accessibilità | Totale Risolte |
| :--- | :---: | :---: | :---: | :---: |
| **Blocker** | 0 | 5 | 0 | **5** |
| **High** | 14 | 6 | 6 *(condivise Reliability/Maintainability)* | **26** |
| **Medium** | 2 | 67 | *(63 condivise Reliability/Maintainability)* | **69** |
| **Low** | 29 | 0 | 0 | **29** |
| **TOTALE** | **45** | **78** | **6** *(+69 trasversali)* | **129** |

### 5.2 Blocker risolte (5)

| Regola | Ambito | Descrizione | File Coinvolti | Issue |
| :--- | :--- | :--- | :--- | :---: |
| `java:S2095` | Reliability (CWE-404) | Chiusura risorse `PreparedStatement` tramite `try-with-resources` | `src/model/OrdineDAO.java` | 4 |
| `css:S9424` | Reliability | Rimozione valore non valido `","` nella dichiarazione CSS `flex` | `WebContent/styles/page.css` | 1 |

### 5.3 High risolte (26)

| Regola | Ambito | Descrizione | File Coinvolti | Issue |
| :--- | :--- | :--- | :--- | :---: |
| `githubactions:S7637` | Security (CWE-829) | Pinning tramite commit SHA completo a 40 caratteri + rimozione workflow duplicato | `.github/workflows/pipeline.yml` (4), `CinnamonStichesShop/.github/workflows/pipeline.yml` (10) | 14 |
| `css:S4670` | Reliability | Conversione dei selettori di tipo non validi `im1` e `im2` in selettori di classe `.im1` e `.im2` | `WebContent/styles/page.css` | 6 |
| `Web:S6847` | Reliability & Maintainability | Rimozione degli attributi `id` duplicati (`bottoniTabella`, `im1`, `im2`) sostituiti da `class` | `carrelloView.jsp` (3), `index.jsp` (2), `preferiti.jsp` (1) | 6 |

### 5.4 Medium risolte (69)

| Regola | Ambito | Descrizione | File Coinvolti | Issue |
| :--- | :--- | :--- | :--- | :---: |
| `java:S2077` | Security (CWE-89) | Verifica e messa in sicurezza delle query SQL formattate dinamicamente | `src/model/OrdineDAO.java` (1), `src/model/UtenteDAO.java` (1) | 2 |
| `java:S4973` | Reliability (CWE-597) | Sostituzione del confronto `==` tra stringhe con `.equals()` | `AggiornaProdottoServlet.java` (1), `AggiungiProdottoServlet.java` (1) | 2 |
| `css:S4658` / `S4662` | Reliability | Correzione del selettore `:hoover` in `:hover` e rimozione della proprietà `padding` duplicata | `WebContent/styles/page.css` | 2 |
| `Web:HtmlLanguageCheck` | Reliability (WCAG) | Aggiunta dell'attributo `lang="it"` all'elemento `<html>` | Tutte le 20 pagine `.jsp` in `WebContent/view/` | 20 |
| `Web:FormLabelCheck` | Reliability & Consistency | Associazione esplicita `<label for="...">` / `id` (e `aria-label` in `carrelloView.jsp`) | `modificaAccount.jsp` (18), `registrazione.jsp` (18), `login.jsp` (4), `catalogo.jsp` (1) | 41 |
| `Web:AutofocusCheck` | Reliability & Consistency | Rimozione dell'attributo `autofocus` per migliorare usabilità e accessibilità | `WebContent/view/aggiungiProdotto.jsp` | 1 |
| `Web:NonNativeInteractive` | Reliability & Consistency | Aggiunta di `role="button"`, `tabindex="0"`, `aria-label` e handler `onkeydown` sul menu mobile | `WebContent/view/header.jsp` | 1 |

### 5.5 Low risolte (29)

| Regola | Ambito | Descrizione | File Coinvolti | Issue |
| :--- | :--- | :--- | :--- | :---: |
| `java:S4507` | Security (CWE-489) | Disattivazione e rimozione di stampe di debug e `printStackTrace()` in produzione | 17 Servlet (`Admin`, `Prodotto`, `Utente`, `general`) + `OrdineDAO.java` | 25 |
| `docker:S6471` / `S6504` | Security (CWE-250) | Esecuzione di Tomcat con utente non privilegiato `tomcat` e controllo permessi sui file copiati | `CinnamonStichesShop/Dockerfile` | 2 |
| `Web:S5725` | Security (CWE-353) | Aggiunta degli attributi Subresource Integrity (`integrity` e `crossorigin="anonymous"`) alle CDN | `WebContent/view/index.jsp` | 2 |

---

## 6. Dettaglio Tecnico delle Remediation Principali

### 6.1 Resource Leak JDBC e Try-with-Resources (`java:S2095`)
In `src/model/OrdineDAO.java`, quattro metodi creavano oggetti `PreparedStatement` senza garantirne la chiusura deterministica in caso di eccezione SQL. Sotto carico concorrente su Apache Tomcat, ciò avrebbe causato l'esaurimento del pool di connessioni JDBC (**CWE-404**). Ogni `PreparedStatement` e `ResultSet` è stato racchiuso in blocchi `try-with-resources` in modo da garantirne il rilascio automatico al termine dell'esecuzione.

### 6.2 Supply Chain Security nelle GitHub Actions (`githubactions:S7637`)
Il riferimento alle GitHub Actions tramite semplici tag semantici (`@v4`, `@v5`) espone la pipeline al rischio di *tag mutability* o compromissione di repository esterni (**CWE-829**). Tutte le action utilizzate in `.github/workflows/pipeline.yml` sono state ancorate al rispettivo **commit SHA-1 completo a 40 caratteri** (mantenendo il tag come commento leggibile), ed è stato eliminato il file workflow duplicato in `CinnamonStichesShop/.github/workflows/pipeline.yml`.

### 6.3 Prevenzione SQL Injection e confronti sicuri tra stringhe (`java:S2077`, `java:S4973`)
* **SQL Injection (`S2077` — CWE-89):** In `OrdineDAO.java` e `UtenteDAO.java` sono state verificate e messe in sicurezza le query SQL parametrizzate, assicurando che nessun parametro utente venga concatenato direttamente nelle istruzioni SQL.
* **Confronto stringhe (`S4973` — CWE-597):** In `AggiornaProdottoServlet.java` e `AggiungiProdottoServlet.java`, i confronti tra stringhe effettuati tramite l'operatore di identità referenziale `==` sono stati sostituiti con `.equals()` per evitare comportamenti anomali nella validazione degli input amministrativi.

### 6.4 Rimozione delle funzionalità di debug in produzione (`java:S4507`)
Sono state rimosse **25 occorrenze** di istruzioni di debug (`System.out.println`, `e.printStackTrace()`) distribuite su 17 Servlet (`AdminOrdiniServlet`, `AggiornaProdottoServlet`, `AggiungiProdottoServlet`, `CercaOrdineIdServlet`, `CercaOrdiniServlet`, `ModificaProdottoServlet`, `RedirAdminServlet`, `CatalogoServlet`, `ControllaDisponibilitàServlet`, `OrdinaElementiServlet`, `DettagliOrdineServlet`, `EffettuaOrdineServlet`, `OrdiniServlet`, `PreferitiServlet`, `CarrelloServlet`, `LoginServlet`, `VerificaCarrelloServlet`) e su `OrdineDAO.java`, eliminando il rischio di *Information Exposure* (**CWE-489 / CWE-209**) nei log di produzione.

### 6.5 Subresource Integrity (SRI) e Hardening Frontend (`WebContent/`)
* **Subresource Integrity (`Web:S5725` — CWE-353):** In `WebContent/view/index.jsp`, i collegamenti esterni verso `cdnjs.cloudflare.com` (foglio di stile e script della libreria AOS `2.3.4`) sono stati protetti con l'attributo `integrity="sha384-..."` e `crossorigin="anonymous"`, impedendo l'esecuzione di codice alterato in caso di compromissione della CDN.
* **Qualità CSS e Accessibilità WCAG:** In `WebContent/styles/page.css` e nelle 20 pagine `.jsp` sono stati risolti tutti i difetti sintattici (`flex`, `:hover`, `padding` duplicato), eliminati gli `id` duplicati nel DOM (`bottoniTabella`, `im1`, `im2`), aggiunto `<html lang="it">` su ogni vista e associato ogni controllo di input a una `<label>` o attributo ARIA accessibile.

### 6.6 Hardening del Container Tomcat (`Dockerfile`)
Per mitigare il rischio di *privilege escalation* in caso di compromissione dell'applicazione web (**CWE-250**), il `Dockerfile` è stato aggiornato creando l'utente di sistema non privilegiato `tomcat` (`groupadd -r tomcat && useradd -r -g tomcat`), rimuovendo le applicazioni di default di Tomcat (`ROOT`, `docs`, `examples`, `manager`, `host-manager`), assegnando la proprietà esclusiva delle directory Tomcat all'utente `tomcat` e impostando `USER tomcat` prima dell'avvio di `catalina.sh`.

---

## 7. Risultati Finali della Dashboard SonarCloud

L'analisi finale eseguita sul branch `main` (commit `ca9cefdd`, versione `1.0`, **`5.6k Lines of code`**) ha superato il **Quality Gate** con tutti gli indicatori conformi alle soglie richieste.

### 7.1 Metriche New Code

| Metrica | Valore Rilevato | Soglia Quality Gate | Esito |
| :--- | :---: | :---: | :---: |
| **Quality Gate** | **Passed** | `Passed` | **OK** |
| **New Issues** | **0** | `0` | **OK** |
| **Accepted Issues** | **0** | — | **OK** |
| **Coverage** | **86.82%** *(su 97 nuove righe)* | `≥ 80.0%` | **OK** |
| **Duplications** | **0.0%** *(su 170 nuove righe)* | `≤ 3.0%` | **OK** |
| **Security Hotspots** | **0** | — | **OK** |

### 7.2 Metriche Overall Code

| Metrica | Prima | Dopo | Variazione ($\Delta$) |
| :--- | :---: | :---: | :---: |
| **Security** | 45 issue | **0 Open issues** (**Rating A**) | `-45` (**A**) |
| **Reliability** | 78 issue | **0 Open issues** (**Rating A**) | `-78` (**A**) |
| **Maintainability** | 6 issue *(+69 trasversali)* | **0 Open issues** (**Rating A**) | `-6` (**A**) |
| **Totale Issue Aperte** | **129** | **0** | **`-129` (100% risolte)** |
| **Security Hotspots** | 0 | **0** | `0` |
| **Accepted Issues** | 0 | **0** | `0` |
| **Overall Coverage** | — | **41.0%** *(su 1.9k righe)* | — |
| **Overall Duplications** | — | **9.8%** *(su 6.6k righe)* | — |

---

## 8. Azzeramento del Debito Tecnico

### 8.1 Strategia di risoluzione
Tutte le **129 segnalazioni** rilevate sull'intero codebase full-stack sono state risolte senza ricorrere a soppressioni arbitrarie o issue accettate (`0 Accepted Issues`):
1. **Refactoring difensivo sul backend Java:** adozione sistematica di `try-with-resources`, query SQL parametrizzate, `.equals()` e rimozione delle stampe di debug.
2. **Hardening infrastrutturale:** *commit SHA pinning* su tutte le GitHub Actions ed esecuzione del container Tomcat con utente non privilegiato `tomcat`.
3. **Bonifica completa del frontend:** aggiunta degli hash SRI sulle risorse CDN, correzione dei fogli di stile CSS e adeguamento delle 20 viste JSP agli standard HTML5 e WCAG.

### 8.2 Tabella riepilogativa delle categorie eliminate

| Categoria di Debito / Criticità | Quantità | Severità | Tipo File | Azione Eseguita |
| :--- | :---: | :--- | :--- | :--- |
| Associazione `<label>` / `<input>` (WCAG) | 41 | Reliability Medium | `.jsp` | Risolte |
| Stampe di debug / `printStackTrace()` (`S4507`) | 25 | Security Low | `.java` | Risolte |
| Attributo `lang="it"` mancante su `<html>` | 20 | Reliability Medium | `.jsp` | Risolte |
| Commit SHA pinning GitHub Actions (`S7637`) | 14 | Security High | `.yml` | Risolte |
| Selettori CSS non validi e sintassi (`S9424`, `S4670`, `S4658`) | 9 | Reliability Blocker/High/Med | `.css` | Risolte |
| Attributi `id` duplicati nel DOM (`S6847`) | 6 | High Rel./Maint. | `.jsp` | Risolte |
| Resource leak JDBC `PreparedStatement` (`S2095`) | 4 | Reliability Blocker | `.java` | Risolte |
| Query SQL dinamiche (`S2077`) | 2 | Security Medium | `.java` | Risolte |
| Confronto stringhe con `==` (`S4973`) | 2 | Reliability Medium | `.java` | Risolte |
| Subresource Integrity CDN (`Web:S5725`) | 2 | Security Low | `.jsp` | Risolte |
| Container Tomcat non-root e permessi (`Dockerfile`) | 2 | Security Low | `Dockerfile` | Risolte |
| `autofocus` e controllo tastiera menu mobile | 2 | Reliability Medium | `.jsp` | Risolte |
| **TOTALE DEBITO TECNICO RIMOSSO** | **129** | — | — | **100% Risolte** |

---

## 9. Confronto con GitGuardian e Snyk

### 9.1 Ruolo dei tre tool nella pipeline DevSecOps

| Strumento | Focus dell'Analisi | Trigger | Gate Bloccante |
| :--- | :--- | :--- | :---: |
| **GitGuardian (`ggshield`)** | Secret scanning su codice e cronologia Git completa (`fetch-depth: 0`) | Ogni push / PR | **Sì** (blocca build e deploy) |
| **SonarCloud** | SAST full-stack (Java, JSP, CSS, JS, Dockerfile), Code Quality, WCAG e Coverage JaCoCo | Ogni push / PR | **Sì** (`qualitygate.wait=true`) |
| **Snyk (SCA + Container)** | Analisi vulnerabilità (CVE) nelle dipendenze Maven (`pom.xml`), nell'OS base e nei `.jar` dentro `ROOT.war` | Ogni push / PR | **Sì** (`--severity-threshold=high`) |

### 9.2 Copertura dei finding tra gli strumenti

| Vulnerabilità / Finding | CWE | GitGuardian | SonarCloud | Snyk |
| :--- | :---: | :---: | :---: | :---: |
| Credenziali DB hardcoded (`context.xml`) | CWE-798 | Rilevato / Risolto | — | — |
| Resource leak su `PreparedStatement` (`OrdineDAO`) | CWE-404 | — | Rilevato / Risolto | — |
| Dipendenze GitHub Actions non pinnate con SHA | CWE-829 | — | Rilevato / Risolto | — |
| Query SQL dinamiche (`OrdineDAO`, `UtenteDAO`) | CWE-89 | — | Rilevato / Risolto | — |
| Debug feature e `printStackTrace()` in produzione | CWE-489 | — | Rilevato / Risolto | — |
| Mancanza Subresource Integrity (SRI) su CDN | CWE-353 | — | Rilevato / Risolto | — |
| Esecuzione container Tomcat come `root` | CWE-250 | — | Rilevato / Risolto | Verificato |
| CVE nelle dipendenze Maven (`org.json`, `jstl`, `mysql-connector-j`) | Varie | — | — | Rilevato / Risolto |

### 9.3 Complementarità delle analisi

* **GitGuardian** protegge il repository a monte dell'intera pipeline, impedendo che chiavi API, token o password finiscano nel codice o restino esposti nei commit storici.
* **SonarCloud** analizza la qualità strutturale e la sicurezza del codice scritto internamente dal team (Java, JSP, CSS, Dockerfile) e verifica oggettivamente la copertura dei test tramite JaCoCo.
* **Snyk** copre il rischio proveniente da componenti di terze parti (librerie Maven in `pom.xml`, layer dell'immagine base Tomcat e librerie impacchettate dentro `ROOT.war`), completando la difesa lungo l'intera supply chain applicativa.

---

## 10. Considerazioni Finali

### 10.1 Punti di forza
* **Zero issue residue sull'intero repository (`0 / 129`):** sia il *New Code* sia l'*Overall Code* presentano **0 Open Issues**, **0 Security Hotspots** e rating **A / A / A** su *Security*, *Reliability* e *Maintainability*.
* **Copertura sul New Code superiore alla soglia (`86.82%` vs `80.0%`):** i 68 test JUnit 5 + Mockito + H2 coprono in modo rigoroso i componenti di sicurezza e la logica applicativa introdotta.
* **Analisi SAST Full-Stack reale:** la configurazione `sonar.sources=src,WebContent,Dockerfile` garantisce che ogni modifica futura al backend, al frontend o al container venga verificata automaticamente prima del rilascio su DockerHub.
* **Pipeline DevSecOps realmente bloccante:** l'integrazione con `sonar.qualitygate.wait=true` impedisce il push dell'immagine Docker in caso di regressioni di qualità o sicurezza.

### 10.2 Trade-off documentati
* **Overall Coverage al `41.0%` vs New Code Coverage all'`86.82%`:** la suite di 68 test è stata progettata per coprire prioritariamente i percorsi critici di sicurezza (SQL Injection, XSS, RBAC, IDOR, gestione sessione e persistenza DAO) e tutto il nuovo codice (`86.82%`), accettando una copertura inferiore sulle classi legacy di solo mapping/getter-setter e sui file JSP/CSS inclusi nell'analisi full-stack.
* **Overall Duplications al `9.8%` vs New Code Duplications allo `0.0%`:** il codice di nuova introduzione presenta **0.0%** di duplicazioni; il `9.8%` sull'*Overall Code* deriva dalla struttura ripetitiva dei template JSP e dei controlli di sessione delle servlet legacy, che è stato scelto di non alterare strutturalmente per evitare regressioni funzionali sull'interfaccia utente.