# GitGuardian — Secret Scanning

**Strumento:** GitGuardian (GitHub App)  
**Tipo di analisi:** Rilevamento di segreti hardcoded (password, API key, token) nel codice sorgente e nella cronologia Git.  

## Indice
1. [Configurazione e Integrazione](#1-configurazione-e-integrazione)
2. [Processo di Scansione e Rilevamento](#2-processo-di-scansione-e-rilevamento)
3. [Vulnerabilità Rilevata e Prioritizzazione](#3-vulnerabilità-rilevata-e-prioritizzazione)
4. [Dettaglio della Vulnerabilità SEC-01](#4-dettaglio-della-vulnerabilità-sec-01)
5. [Processo di Remediation](#5-processo-di-remediation)
6. [Verifica](#6-verifica)

---

## 1. Configurazione e Integrazione
Il repository `salvo-sec/CinnamonStichesShop` è stato collegato alla dashboard di GitGuardian. Successivamente, il monitoraggio è stato reso automatico per ogni push e Pull Request.

- **Trigger:** Analisi automatica ad ogni push (Real-time monitoring).
- **Gestione Segreti:** I token e le password non sono mai presenti nel codice; vengono iniettati a runtime tramite variabili d'ambiente (file `.env` locale e GitHub Actions Secrets per la CI/CD).

Il sistema esegue una scansione ad ogni push, analizzando i nuovi commit e segnalando eventuali segreti introdotti.

## 2. Processo di Scansione e Rilevamento
Il processo di identificazione delle vulnerabilità si è svolto in tre fasi:

### Fase 1 — Scansione iniziale
La repository è stata collegata a GitGuardian e scansionata per la prima volta. Inizialmente, la dashboard ha mostrato `0 Open incidents`, ma un'analisi manuale del codice ha rivelato che nel file `context.xml` era presente una password in chiaro per il database MySQL (`password="root"`).

### Fase 2 — Test di verifica (opzionale)
Per verificare la reattività dello strumento, è stata effettuata una modifica temporanea con una password ad alta entropia. GitGuardian ha immediatamente generato un incidente, confermando l'efficacia del monitoraggio. 

### Fase 3 — Ripristino e remediation finale
La password è stata rimossa dal codice sorgente e sostituita con la variabile d'ambiente `${DB_PASSWORD}` nel file `context.xml`. Successivamente, i file `docker-compose.yml` e `.env` sono stati configurati per gestire le credenziali in modo sicuro.

## 3. Vulnerabilità Rilevata e Prioritizzazione
L'analisi del codice ha confermato la presenza di una credenziale hardcoded, classificata come segue:

| ID | Strumento | File | Categoria (CWE) | Severità (CVSS) | Priorità | Stato | Note |
|:---|:---|:---|:---|:---|:---|:---|:---|
| **SEC-01** | GitGuardian | `context.xml` | CWE-798: Use of Hard-coded Credentials | 9.8 (Critica) | **P0 — Immediata** | **Risolto** | Credenziale di accesso al DB MySQL esposta nel file di configurazione. |

**Prioritizzazione:** La vulnerabilità è classificata come **P0** perché una credenziale in chiaro fornisce accesso diretto al database, con impatto completo su riservatezza, integrità e disponibilità dei dati.

## 4. Dettaglio della Vulnerabilità SEC-01

**Descrizione:** La password dell'utente `root` del database MySQL era inserita in chiaro nel file `WebContent/META-INF/context.xml`.

**Categoria:** CWE-798: Use of Hard-coded Credentials (sotto-categoria CWE-259: Use of Hard-coded Password).

**Impatto:** Chiunque avesse accesso alla repository (o alla sua cronologia Git) avrebbe potuto leggere la password e ottenere accesso completo al database. Trattandosi di un'applicazione containerizzata, la password era visibile anche nel `docker-compose.yml`.

## 5. Processo di Remediation

1. **Rimozione dal codice sorgente:** La password è stata eliminata da `context.xml`.
2. **Esternalizzazione della configurazione:** Il codice Java/Tomcat legge la password tramite la variabile `${DB_PASSWORD}`.
3. **Configurazione locale sicura:** Creazione del file `.env` con `DB_PASSWORD` settata nel file.
4. **Configurazione CI/CD sicura:** I valori sono stati salvati come **GitHub Actions Secrets** (`DB_PASSWORD`, `DOCKERHUB_TOKEN`, ecc.) e iniettati nei job della pipeline.
5. **Rotazione della credenziale:** Il database locale/container è stato riavviato con le nuove variabili, rendendo sicuro l'accesso.

## 6. Verifica

- **Dashboard GitGuardian:** La repository risulta **Monitored** con `0 Open incidents` e `100% Real time monitoring` (come mostrato nello screenshot allegato).
- **Last scan:** `Successful`.
- **Test funzionale:** L'applicazione Docker si avvia correttamente e l'autenticazione al database funziona tramite le variabili d'ambiente esterne.

![img.png](img.png)