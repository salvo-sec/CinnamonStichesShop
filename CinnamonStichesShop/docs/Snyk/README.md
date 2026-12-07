# Snyk — Software Composition Analysis (SCA) & Container Scanning

* **Strumento:** Snyk (`Snyk Open Source` + `Snyk Container`)
* **Integrazione CI/CD:** `snyk/actions/maven` e `snyk/actions/docker` (pinnate tramite commit SHA completo)
* **Tipi di analisi:**
    * **Snyk Open Source (SCA)** — analisi delle dipendenze dirette e transitive dichiarate in `CinnamonStichesShop/pom.xml` per l'individuazione di vulnerabilità note (CVE/CWE) e rischi di licenza;
    * **Snyk Container** — analisi statica e dinamica dell'immagine Docker (`CinnamonStichesShop/Dockerfile` e immagine buildata `salvatore01/cinnamon-stitches-shop:scan`).

---

## Indice

1. [Introduzione](#1-introduzione)
    * [1.1 Integrazione nella pipeline CI/CD e monitoraggio continuo](#11-integrazione-nella-pipeline-cicd-e-monitoraggio-continuo)
    * [1.2 Obiettivi dell'analisi](#12-obiettivi-dellanalisi)
2. [Analisi delle Dipendenze Maven (`pom.xml` — Snyk Open Source)](#2-analisi-delle-dipendenze-maven-pomxml--snyk-open-source)
    * [2.1 Configurazione delle dipendenze applicative](#21-configurazione-delle-dipendenze-applicative)
    * [2.2 Vulnerabilità rilevata: `com.mysql:mysql-connector-j@9.2.0` (CWE-276)](#22-vulnerabilità-rilevata-commysqlmysql-connector-j920-cwe-276)
    * [2.3 Analisi del rischio e prioritizzazione](#23-analisi-del-rischio-e-prioritizzazione)
    * [2.4 Processo di remediation e verifica](#24-processo-di-remediation-e-verifica)
3. [Analisi del Container e del `Dockerfile` (Snyk Container)](#3-analisi-del-container-e-del-dockerfile-snyk-container)
    * [3.1 Configurazione e hardening del `Dockerfile`](#31-configurazione-e-hardening-del-dockerfile)
    * [3.2 Risultati della scansione sull'immagine container](#32-risultati-della-scansione-sullimmagine-container)
    * [3.3 Analisi delle 34 vulnerabilità residue (29 Medium, 5 Low) — Rischio accettato](#33-analisi-delle-34-vulnerabilità-residue-29-medium-5-low--rischio-accettato)
    * [3.4 Motivazioni tecniche dell'accettazione](#34-motivazioni-tecniche-dellaccettazione)
4. [Copertura SAST Complementare (Sinergia con SonarCloud)](#4-copertura-sast-complementare-sinergia-con-sonarcloud)
5. [Risultati Finali della Dashboard Snyk](#5-risultati-finali-della-dashboard-snyk)
6. [Confronto con GitGuardian e SonarCloud](#6-confronto-con-gitguardian-e-sonarcloud)

---

## 1. Introduzione

**Snyk** è una piattaforma di *Developer Security* progettata per individuare, prioritizzare e risolvere vulnerabilità note (CVE) nelle dipendenze open-source di terze parti e nelle immagini container prima che raggiungano l'ambiente di produzione. In un'applicazione Java EE containerizzata come **CinnamonStichesShop**, il rischio della *software supply chain* si articola su due livelli distinti:

1. **Livello applicativo (`pom.xml`):** librerie Java dichiarate nel progetto Maven (driver JDBC MySQL, parser JSON, librerie JSTL) e relative dipendenze transitive;
2. **Livello infrastrutturale (`Dockerfile` + `ROOT.war`):** pacchetti di sistema Linux, runtime Java 17 e binari di Apache Tomcat 9 presenti nell'immagine base, oltre agli artefatti compilati copiati nel container.

### 1.1 Integrazione nella pipeline CI/CD e monitoraggio continuo

Snyk è stato integrato nel progetto secondo due modalità complementari:

1. **Dashboard Web Snyk (`app.snyk.io` — organizzazione `salvo-sec`):** il repository GitHub `salvo-sec/CinnamonStichesShop` è stato importato su Snyk per il monitoraggio continuo dei manifest `CinnamonStichesShop/pom.xml` e `CinnamonStichesShop/Dockerfile`. Snyk esegue scansioni automatiche ad ogni push e confronta quotidianamente le dipendenze con il proprio database di vulnerabilità, segnalando tempestivamente eventuali CVE scoperte *a posteriori* anche in assenza di modifiche al codice.
2. **Gate bloccanti nella pipeline GitHub Actions (`.github/workflows/pipeline.yml`):** dopo la compilazione e l'esecuzione dei 68 test di sicurezza (`build-and-test`), la pipeline avvia in parallelo due job Snyk dedicati, entrambi configurati con soglia bloccante `--severity-threshold=high` e action pinnate tramite **commit SHA completo a 40 caratteri**:

```yaml
  # 3B. SOFTWARE COMPOSITION ANALYSIS SULLE DIPENDENZE MAVEN (parallelo)
  snyk-sca:
    name: Snyk SCA (pom.xml)
    needs: build-and-test
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Run Snyk Maven scan
        uses: snyk/actions/maven@11b673cfb4b0dc0d860a1323caa199d54950dcce
        env:
          SNYK_TOKEN: ${{ secrets.SNYK_TOKEN }}
        with:
          command: test --file=CinnamonStichesShop/pom.xml
          args: --severity-threshold=high

  # 3C. CONTAINER VULNERABILITY SCANNING SULL'IMMAGINE DOCKER (parallelo)
  snyk-container:
    name: Snyk Container (Dockerfile)
    needs: build-and-test
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Download WAR artifact
        uses: actions/download-artifact@v4
        with:
          name: build-artifacts
          path: CinnamonStichesShop/target

      - name: Build local Docker image for scanning
        run: docker build -t salvatore01/cinnamon-stitches-shop:scan -f ./CinnamonStichesShop/Dockerfile ./CinnamonStichesShop

      - name: Run Snyk Container scan
        uses: snyk/actions/docker@11b673cfb4b0dc0d860a1323caa199d54950dcce
        env:
          SNYK_TOKEN: ${{ secrets.SNYK_TOKEN }}
        with:
          image: salvatore01/cinnamon-stitches-shop:scan
          args: --file=CinnamonStichesShop/Dockerfile --severity-threshold=high
```

Il job finale `docker-push` dichiara `needs: [sonarcloud, snyk-sca, snyk-container]`: se Snyk rileva anche una sola vulnerabilità di severità **High** o **Critical** nel `pom.xml` oppure nell'immagine Docker appena costruita, la pipeline viene interrotta e l'immagine non viene pubblicata su DockerHub.

### 1.2 Obiettivi dell'analisi

* **Azzeramento delle vulnerabilità sulle dipendenze applicative (`pom.xml`):** eliminare tutte le CVE Critical, High, Medium e Low dalle librerie Maven controllate direttamente dal progetto.
* **Hardening del container runtime:** applicare il principio del *minimo privilegio* eseguendo Apache Tomcat con utente non-root (`tomcat`) e rimuovendo le applicazioni web di default.

---

## 2. Analisi delle Dipendenze Maven (`pom.xml` — Snyk Open Source)

### 2.1 Configurazione delle dipendenze applicative

Il file `CinnamonStichesShop/pom.xml` gestisce tutte le librerie runtime, *provided* (fornite da Tomcat 9) e di test dell'applicazione web:

| Libreria | Coordinate Maven (`groupId:artifactId`) | Versione Finale | Scope | Stato Snyk |
| :--- | :--- | :---: | :---: | :---: |
| **MySQL Connector/J** | `com.mysql:mysql-connector-j` | `9.3.0` | `compile` | **0 vulnerabilità** |
| **JSON in Java** | `org.json:json` | `20260719` | `compile` | **0 vulnerabilità** |
| **Apache Taglibs Spec** | `org.apache.taglibs:taglibs-standard-spec` | `1.2.5` | `compile` | **0 vulnerabilità** |
| **Apache Taglibs Impl** | `org.apache.taglibs:taglibs-standard-impl` | `1.2.5` | `compile` | **0 vulnerabilità** |
| **Java Servlet API** | `javax.servlet:javax.servlet-api` | `4.0.1` | `provided` | **0 vulnerabilità** |
| **JavaServer Pages API** | `javax.servlet.jsp:javax.servlet.jsp-api` | `2.3.3` | `provided` | **0 vulnerabilità** |

### 2.2 Vulnerabilità rilevata: `com.mysql:mysql-connector-j@9.2.0` (CWE-276)

Durante la scansione delle dipendenze Maven, Snyk Open Source ha individuato una vulnerabilità diretta di severità **High** sul driver JDBC MySQL utilizzato dall'applicazione per gestire il pool di connessioni verso il database:

| Campo | Dettaglio |
| :--- | :--- |
| **ID Interno** | `SEC-POM-01` |
| **Pacchetto vulnerabile** | `com.mysql:mysql-connector-j@9.2.0` *(dipendenza diretta)* |
| **Categoria (CWE)** | **CWE-276**: *Incorrect Default Permissions* |
| **Severità Snyk** | **High** |
| **CVSS v3 Score** | **7.7** |
| **Snyk Priority Score** | **599 / 1000** |
| **Fix disponibile (`Fixed in`)** | `com.mysql:mysql-connector-j@9.3.0` |
| **Stato attuale** | **Risolto** |

### 2.3 Analisi del rischio e prioritizzazione

* **Descrizione tecnica e impatto:** La vulnerabilità **CWE-276** (*Incorrect Default Permissions*) in `mysql-connector-j@9.2.0` riguarda l'assegnazione di permessi predefiniti eccessivamente permissivi su file o risorse gestite dal driver durante le operazioni di connessione/configurazione. Poiché `mysql-connector-j` è una dipendenza diretta core utilizzata in `ConPool.java` per ogni transazione verso MySQL 8.0, un utente locale o un processo con accesso al filesystem del container potrebbe leggere o alterare file temporanei/di configurazione sensibili.
* **Prioritizzazione (`P0 — Immediata`):**
    1. Severità **High** (CVSS `7.7`, Priority Score `599`), tale da attivare il blocco automatico del job CI/CD `snyk-sca` (`--severity-threshold=high`).
    2. Dipendenza diretta sotto il pieno controllo del `pom.xml` del progetto.
    3. Presenza di una versione correttiva ufficiale (`9.3.0`) retrocompatibile con Java 17 e MySQL 8.0, senza necessità di modificare il codice Java dei DAO.

### 2.4 Processo di remediation e verifica

1. **Aggiornamento del driver MySQL nel `pom.xml`:** la versione di `com.mysql:mysql-connector-j` è stata aggiornata da `9.2.0` a **`9.3.0`**:
   ```xml
   <dependency>
       <groupId>com.mysql</groupId>
       <artifactId>mysql-connector-j</artifactId>
       <version>9.3.0</version>
   </dependency>
   ```
2. **Allineamento delle altre dipendenze applicative:** sono state inoltre mantenute versioni aggiornate e prive di CVE note per il parsing JSON (`org.json:json` versione `20260719`) e per le JSTL (`org.apache.taglibs:taglibs-standard-spec` e `taglibs-standard-impl` versione `1.2.5`).
3. **Verifica CI/CD e Dashboard Snyk:**
    * Il job `Snyk SCA (pom.xml)` in GitHub Actions supera il controllo `snyk test --file=CinnamonStichesShop/pom.xml --severity-threshold=high` con esito **Success** (`0` vulnerabilità High/Critical).
    * La dashboard web di Snyk riporta per `CinnamonStichesShop/pom.xml`: **`0 Critical`, `0 High`, `0 Medium`, `0 Low`** (totale **0 issue**).

---

## 3. Analisi del Container e del `Dockerfile` (Snyk Container)

### 3.1 Configurazione e hardening del `Dockerfile`

Il container applicativo è definito in `CinnamonStichesShop/Dockerfile` e utilizza l'immagine ufficiale `tomcat:9.0-jdk17-temurin`. Prima di pubblicare l'immagine su DockerHub, sono state applicate misure specifiche di *container hardening*:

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

Principali misure di sicurezza implementate nel `Dockerfile`:
* **Esecuzione con utente non privilegiato (`USER tomcat`):** creazione di un gruppo e utente di sistema dedicati (`tomcat`), evitando che il processo JVM/Tomcat giri come `root` all'interno del container (**CWE-250**).
* **Riduzione della superficie d'attacco:** rimozione completa delle webapps predefinite di Apache Tomcat (`/usr/local/tomcat/webapps/*`: `docs`, `examples`, `manager`, `host-manager`), eliminando pannelli amministrativi non necessari.
* **Separazione dei permessi sul pacchetto applicativo:** `ROOT.war` viene copiato mantenendo la proprietà di `root` (sola lettura per `tomcat`), impedendo che un eventuale attaccante che comprometta l'applicazione possa sovrascrivere l'archivio `.war` a runtime.

### 3.2 Risultati della scansione sull'immagine container

Il job `snyk-container` costruisce l'immagine completa con il file `ROOT.war` compilato da Maven e la sottopone a scansione tramite `snyk/actions/docker`:

| Severità | Conteggio Rilevato | Soglia Bloccante CI/CD | Esito |
| :--- | :---: | :---: | :---: |
| **Critical** | **0** | Bloccante (`≥ High`) | **Passed** |
| **High** | **0** | Bloccante (`≥ High`) | **Passed** |
| **Medium** | **29** | Non bloccante *(monitorata)* | **Rischio Residuo Accettato** |
| **Low** | **5** | Non bloccante *(monitorata)* | **Rischio Residuo Accettato** |
| **TOTALE** | **34** | — | **0 Critical / 0 High** |


### 3.3 Analisi delle 34 vulnerabilità residue (29 Medium, 5 Low) — Rischio accettato

La dashboard web di Snyk per `CinnamonStichesShop/Dockerfile` mostra **0 vulnerabilità Critical** e **0 vulnerabilità High**, mentre segnala **34 vulnerabilità** di severità medio-bassa (**29 Medium** e **5 Low**) interamente localizzate nei pacchetti di sistema Linux dell'immagine base ufficiale `tomcat:9.0-jdk17-temurin`.

### 3.4 Motivazioni tecniche dell'accettazione

Le 34 segnalazioni residue (`29 Medium`, `5 Low`) sono state formalmente documentate e accettate come **rischio residuo controllato** sulla base di quattro criteri tecnici:

1. **Assenza totale di vulnerabilità Critical e High (`0 C`, `0 H`):** nessuna delle vulnerabilità presenti nell'immagine base raggiunge la soglia di criticità alta, consentendo il superamento pulito del gate `--severity-threshold=high`.
2. **Origine esclusivamente upstream (base image ufficiale):** tutte e 34 le segnalazioni provengono da librerie di sistema del layer OS sottostante dell'immagine ufficiale Eclipse Temurin / Apache Tomcat 9 (`tomcat:9.0-jdk17-temurin`), e non da componenti o librerie introdotte dal codice di **CinnamonStichesShop**.
3. **Vincolo architetturale su Tomcat 9 (`javax.servlet.*`):** l'applicazione è sviluppata sulle specifiche Java EE 8 (`javax.servlet-api 4.0.1` e `javax.servlet.jsp-api 2.3.3`), che richiedono Apache Tomcat 9 (Tomcat 10+ adotta il namespace incompatibile `jakarta.servlet.*`). L'immagine `tomcat:9.0-jdk17-temurin` rappresenta il tag ufficiale mantenuto per questa combinazione di Tomcat 9 e JDK 17.

---

## 4. Copertura SAST Complementare (Sinergia con SonarCloud)

A differenza di configurazioni che suddividono l'analisi statica del codice sorgente tra Snyk Code e SonarCloud, nell'architettura DevSecOps di **CinnamonStichesShop** i ruoli sono stati separati in modo netto per evitare duplicazioni di alert e sfruttare al meglio ciascuno strumento:

* **Snyk (`snyk-sca` + `snyk-container`):** presidia interamente la **Software Composition Analysis** (dipendenze Maven in `pom.xml`) e la **Container Security** (`Dockerfile` + artefatto `ROOT.war`).
* **SonarCloud (`sonarcloud`):** presidia l'**analisi statica del codice sorgente (SAST)** sull'intero stack applicativo (`sonar.sources=src,WebContent,Dockerfile`), dove sono state individuate e risolte tutte le **129 segnalazioni** (tra cui prevenzione SQL Injection `CWE-89`, chiusura risorse JDBC `CWE-404`, rimozione stampe di debug `CWE-489`, aggiunta Subresource Integrity `CWE-353`, commit SHA pinning `CWE-829` ed esecuzione container non-root `CWE-250`), raggiungendo **0 Open Issues** e rating **A / A / A**.

---

## 5. Risultati Finali della Dashboard Snyk

Riepilogo dello stato attuale rilevato dalla dashboard web Snyk (`app.snyk.io` — organizzazione `salvo-sec`, target `salvo-sec/CinnamonStichesShop`):

| Progetto Monitorato su Snyk | Tipo Analisi | Critical | High | Medium | Low | Totale | Esito Gate CI/CD (`≥ High`) |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `CinnamonStichesShop/pom.xml` | Snyk Open Source (SCA) | **0** | **0** | **0** | **0** | **0** | **Passed** |
| `CinnamonStichesShop/Dockerfile`  | Snyk Container | **0** | **0** | **29** | **5** | **34** | **Passed** *(solo Med/Low upstream)* |
| **TOTALE TARGET** | **SCA + Container** | **0** | **0** | **29** | **5** | **34** | **Passed — Deploy Autorizzato** |

---

## 6. Confronto con GitGuardian e SonarCloud

| Strumento | Ambito di Analisi | Job Pipeline (`pipeline.yml`) | Gate Bloccante | Risultato Finale |
| :--- | :--- | :--- | :---: | :--- |
| **GitGuardian** | Secret scanning su sorgenti e storia Git completa (`fetch-depth: 0`) | `gitguardian` *(fail-fast)* | **Sì** | `0` segreti rilevati (`0 Open incidents`) |
| **SonarCloud** | SAST full-stack (`src,WebContent,Dockerfile`), WCAG e Coverage JaCoCo | `sonarcloud` | **Sì** (`qualitygate.wait=true`) | **Quality Gate Passed**, `0` issue, rating **A/A/A**, Coverage New Code `86.82%` |
| **Snyk** | SCA su `pom.xml` e Container Scanning su `Dockerfile` + `ROOT.war` | `snyk-sca` & `snyk-container` | **Sì** (`--severity-threshold=high`) | `0` Critical, `0` High (`0` totali su `pom.xml`) |