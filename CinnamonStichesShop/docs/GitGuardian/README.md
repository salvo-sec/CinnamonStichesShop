# GitGuardian — Secret Scanning

* **Strumento:** GitGuardian (`ggshield` GitHub Action + GitHub App)
* **Tipo di analisi:** Rilevamento di segreti hardcoded (password, API key, token) nel codice sorgente e nell'intera cronologia Git (`fetch-depth: 0`).

---

## Indice

1. [Configurazione e Integrazione](#1-configurazione-e-integrazione)
2. [Processo di Scansione e Rilevamento](#2-processo-di-scansione-e-rilevamento)
3. [Vulnerabilità Rilevata e Prioritizzazione](#3-vulnerabilità-rilevata-e-prioritizzazione)
4. [Dettaglio della Vulnerabilità SEC-01](#4-dettaglio-della-vulnerabilità-sec-01)
5. [Processo di Remediation](#5-processo-di-remediation)
6. [Verifica](#6-verifica)

---

## 1. Configurazione e Integrazione

Il repository `salvo-sec/CinnamonStichesShop` è stato collegato alla dashboard di GitGuardian per il monitoraggio continuo ed è stato integrato direttamente nella pipeline CI/CD come primo gate di sicurezza:

* **Workflow CI/CD:** `.github/workflows/pipeline.yml` (job `gitguardian`)
* **Azione:** `GitGuardian/ggshield-action@v1` con checkout completo della storia Git (`fetch-depth: 0`)
* **Trigger:** Ogni `push` e `pull_request` verso i branch `main` e `master`
* **Autenticazione:** GitHub Actions Secret `GITGUARDIAN_API_KEY`
* **Policy di blocco:** I job successivi (`build-and-test`, `sonarcloud`, `snyk-sca`, `snyk-container`, `docker-push`) dipendono dall'esito positivo di `gitguardian`; in caso di segreto rilevato, la pipeline viene interrotta immediatamente.

---

## 2. Processo di Scansione e Rilevamento

Il processo di identificazione e messa in sicurezza delle credenziali si è articolato in tre fasi:

### Fase 1 — Scansione iniziale e code review manuale
Il repository è stato collegato a GitGuardian e sottoposto a scansione iniziale. La dashboard riportava `0 Open incidents`, ma una revisione manuale dei file di configurazione ha evidenziato che in `WebContent/META-INF/context.xml` era presente la password dell'utente `root` del database MySQL scritta in chiaro.

### Fase 2 — Test di verifica del rilevamento
Per validare l'effettiva reattività di GitGuardian nella pipeline, è stata committata temporaneamente una stringa ad alta entropia al posto della password in chiaro. GitGuardian ha generato immediatamente un incidente sulla dashboard e bloccato l'esecuzione, confermando il corretto funzionamento del rilevamento. L'incidente di prova è stato poi chiuso come credenziale di test.

### Fase 3 — Ripristino e remediation finale
La stringa di test è stata rimossa dalla cronologia attiva e la configurazione è stata resa sicura esternalizzando tutte le credenziali tramite variabili d'ambiente (`${DB_PASSWORD}` e `${MYSQL_ROOT_PASSWORD}`).

---

## 3. Vulnerabilità Rilevata e Prioritizzazione

| ID | Strumento   | File | Categoria (CWE) | Severità (CVSS) | Priorità | Stato | Note                                                     |
| :--- |:------------| :--- | :--- | :--- | :--- | :--- |:---------------------------------------------------------|
| **SEC-01** | GitGuardian | `WebContent/META-INF/context.xml` | CWE-798: Use of Hard-coded Credentials | 9.8 (Critica) | **P0 — Immediata** | Risolto | Credenziale `root` del database MySQL esposta in chiaro. |

**Prioritizzazione:** La vulnerabilità è classificata come **P0** perché l'esposizione delle credenziali dell'utente amministratore del database compromette integralmente riservatezza, integrità e disponibilità dei dati applicativi.

---

## 4. Dettaglio della Vulnerabilità SEC-01

* **Descrizione:** La password dell'utente `root` di MySQL era codificata in chiaro nell'attributo `password` dentro `WebContent/META-INF/context.xml`.
* **Categoria:** CWE-798 (*Use of Hard-coded Credentials*) / CWE-259 (*Use of Hard-coded Password*).
* **Impatto:** Chiunque avesse accesso al repository o all'artefatto `.war` compilato avrebbe potuto estrarre la password e ottenere accesso completo al database.
* **Nota tecnica sul rilevamento:** Il valore originale (`"root"`) è una stringa comune a bassa entropia che rientra nelle liste di esclusione predefinite di GitGuardian per evitare falsi positivi. La combinazione tra *code review* manuale e test ad alta entropia ha permesso di individuare e risolvere comunque la criticità.

---

## 5. Processo di Remediation

1. **Rimozione dal codice sorgente:** Eliminazione della password in chiaro da `WebContent/META-INF/context.xml` e sostituzione con il segnaposto `${DB_PASSWORD}`.
2. **Iniezione a runtime nel container Tomcat:** Configurazione di `docker-compose.yml` affinché passi la variabile al processo Tomcat tramite `CATALINA_OPTS=-DDB_PASSWORD=${DB_PASSWORD}` e al container MySQL tramite `MYSQL_ROOT_PASSWORD=${MYSQL_ROOT_PASSWORD}`, con `healthcheck` su `db` (`service_healthy`) prima dell'avvio dell'applicazione.
3. **Configurazione locale protetta:** Creazione del file locale `.env` per lo sviluppo e l'orchestrazione.
4. **Configurazione CI/CD sicura:** Salvataggio di tutti i token e delle credenziali (`GITGUARDIAN_API_KEY`, `SONAR_TOKEN`, `SNYK_TOKEN`, `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`) come *GitHub Actions Secrets*.
5. **Rotazione delle credenziali:** Ricreazione dei volumi Docker e re-inizializzazione del database con le nuove variabili d'ambiente.

---

## 6. Verifica

* **GitHub Actions:** Il job `GitGuardian Secret Scan` viene eseguito automaticamente ad ogni push e pull request e termina con `No secrets have been found.`
* **Dashboard GitGuardian:** Il repository `salvo-sec/CinnamonStichesShop` risulta **Monitored**, con `0 Open incidents` e `Last scan: Successful`.
* **Test end-to-end:** Avviando lo stack tramite `docker compose up -d --no-build`, Tomcat si connette al database `db:3306` risolvendo `${DB_PASSWORD}` a runtime senza alcuna credenziale nel codice.