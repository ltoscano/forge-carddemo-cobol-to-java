*[Read this page in English](README.md)*

# CardDemo, da COBOL a Java: l'applicazione migrata e il metodo FORGE

[AWS CardDemo](https://github.com/aws-samples/aws-mainframe-modernization-carddemo) (COBOL, CICS, JCL, VSAM, con i
moduli DB2, IMS e MQ: 44 programmi) migrata a Java in container da agenti AI con FORGE, un metodo composto da skill di
Claude Code che si può riutilizzare su un'altra applicazione legacy.

Questo repository accompagna il paper [*Migrare un'applicazione mainframe con una fabbrica di agenti. Metodo, prove,
tempi e costi di un caso completo da COBOL a Java*](https://zenodo.org/records/25687773) (L. Toscano, versione 1.0,
dicembre 2026, in italiano) e contiene ciò che serve a terzi per ripetere l'esperimento: l'applicazione di partenza, il
metodo (skill, strumenti, regole), l'applicazione migrata con i test che la giudicano e la documentazione del lavoro
svolto citata nel paper (risultati e rapporto di ogni passo, registro delle decisioni, issue e pull request, misure di
tempi e costi), con gli script che ricalcolano le misure. I comandi riportati nel paper si riferiscono al commit
`6db57e9` (16 dicembre 2026); i commit successivi modificano soltanto la documentazione e i testi dei messaggi, non
l'applicazione, i test o le skill.

Questo è materiale di ricerca e dimostrazione, fornito senza garanzie: prima di usarne una parte in produzione leggere
"Esclusione di responsabilità" più avanti.

Si può cominciare in due modi:

- **Provare l'applicazione migrata**: vedere "Eseguire l'applicazione" più avanti e la sezione 4.1 del paper.
- **Migrare un'altra applicazione con FORGE**: preparare un nuovo repository, aprirvi Claude Code e digitare
  `/orchestration`. Vedere "Usare il metodo su un'altra applicazione" più avanti e le sezioni 2.5 e 4.4 del paper.

## Lo stack

Ogni versione indicata è fissata nei file riportati; le immagini sono fissate anche tramite digest.

| Componente | Versione | Dove è fissata |
| --- | --- | --- |
| Java | 25 (Eclipse Temurin 25.0.5.1, JDK per la compilazione, JRE per l'esecuzione) | `destination/pom.xml`, `destination/Dockerfile` |
| Build | Maven 3.10.2 | `destination/Dockerfile` |
| Framework | Spring Boot 4.2.0 (Spring Batch, Spring Web e il resto dalla sua gestione delle dipendenze) | `destination/pom.xml` |
| Base di dati | PostgreSQL 18.7, driver JDBC 42.7.15, schema gestito da Flyway | `destination/compose.yaml`, `destination/pom.xml` |
| Broker di messaggi | Apache ActiveMQ Artemis 2.57.0 | `destination/compose.yaml` |
| Interfaccia utente | Terminale 3270 nel browser: Angular 22.3.0, compilato con Node 26.13.1, servito da nginx-unprivileged 1.30.6 | `destination/ui/package.json`, `destination/ui/Dockerfile` |
| Compilatore di riferimento (solo per i test) | GnuCOBOL 3.2 su Debian trixie | `destination/tools/cobol-reference/Dockerfile` |
| Script della prova d'insieme | Python 3.15.2 | `destination/compose.yaml` |

Sulla macchina servono Docker con Compose, Git e Python 3.10 o successivo per `tools/ci.sh`. Non servono JDK, Maven, Node
o un compilatore COBOL. Per usare il metodo su un'altra applicazione, vedere gli ulteriori strumenti elencati nella
sezione dedicata.

## Eseguire l'applicazione

```bash
git clone https://github.com/ltoscano/forge-carddemo-cobol-to-java.git
cd forge-carddemo-cobol-to-java/destination
docker compose up -d --build --wait    # base di dati, broker, caricamento dei dati di esempio, servizi online, interfaccia
```

Aprire http://localhost:8080, digitare `CC00` e premere Invio, poi accedere come `USER0001` (o `ADMIN001`) con password
`PASSWORD`: sono gli utenti dei dati di esempio di CardDemo. Invio corrisponde a ENTER, Esc a CLEAR, i tasti da F1 a F12 a
PF1-PF12.

I job batch si eseguono su richiesta, uno alla volta, come sul mainframe. Copiare i file di esempio nel volume condiviso,
poi eseguire un job o una catena dello scheduler originale:

```bash
docker compose run --rm --no-deps -v "$PWD/../legacy/app/data/EBCDIC:/samples:ro" --entrypoint sh batch \
  -c 'cp /samples/AWS.M2.CARDDEMO.* /data/datasets/'
docker compose run --rm --no-deps batch --job=DEFGDGB
docker compose run --rm --no-deps batch --schedule=posting --odate=20220610
```

Il paper percorre le schermate e confronta il risultato della catena di registrazione dei movimenti con la registrazione
del programma COBOL (sezione 4.1), poi mostra i test che rilevano un difetto deliberato (sezione 4.2). Le password in
`compose.yaml` sono dimostrative. Per fermare e rimuovere tutto: `docker compose down -v`.

## Verificare l'applicazione

```bash
tools/ci.sh                                    # tutti i test, i controlli di conformità, i test di parità e il loro giudice, le immagini
tools/ci.sh --quick <module> <PROGRAM>         # i test di un modulo e i test di parità di un programma
```

Il workflow in `.github/workflows/checks.yml` esegue `tools/ci.sh` a ogni pull request.

## Che cosa si trova e dove

| Percorso | Contenuto | Passo |
| --- | --- | --- |
| `legacy/` | L'applicazione da migrare: AWS CardDemo al commit `59cc6c2fd7ebd7ef7925cad552a01a4b8b6e4d5e` (Apache-2.0), non modificata e in sola lettura | |
| `.claude/skills/` | Il metodo: una skill per ogni passo, con i relativi script e modelli | |
| `CLAUDE.md` | Le regole che ogni sessione del metodo legge | |
| `tools/`, `tools/workflows/` | Gli script condivisi dalle skill (metriche, censimento, coda, controlli, giudice dei test di parità, totali) e i due workflow | |
| `collaterals/` | Estrattori e strumenti di tentativi precedenti, riutilizzati dal passo 1 | |
| `suggested-destination-stack.md`, `pre-analysis/` | Censimento dell'applicazione di partenza e stack di destinazione | 0 |
| `program-cards/` | Una scheda per programma, il grafo delle dipendenze, chi legge e chi scrive ogni archivio di dati | 1 |
| `bounded-contexts/` | Contesti, interfacce, eccezioni decise | 2 |
| `foundation/` | Rapporto ed evidenze delle fondamenta del progetto | 3 |
| `destination/` | Il progetto Java: moduli, nucleo condiviso, caricamento dei dati, esecuzione dei batch, servizi online, interfaccia, container, controlli di conformità, test di parità, prova d'insieme | 3, 4, 8 |
| `data/` | Tracciati record, archivi di dati, tabelle, inventario delle schermate | 4 |
| `references/` | Registrazioni dei programmi batch COBOL, riprodotte byte per byte, e che cosa coprono | 5 |
| `tests/` | Scenari dei programmi che non si possono eseguire fuori dal mainframe, con i prompt e le risposte dell'altro modello | 6 |
| `issues/` | Piano, manifesto, rapporti delle ondate e delle revisioni, metriche di ogni unità | 7, 8 |
| `adversarial-review/` | Campione, difetti deliberati (`<PROGRAM>/review.json`), casi inventati, verifica | 9 |
| `evidence/github/` | Tutte le issue e le pull request del repository in cui si è svolto il lavoro, un file ciascuna, con `index.json` | |
| `decision-log.md`, `totals.md` | Ogni decisione con le sue alternative; totali di tempi e costi | tutti |
| `orchestration-replay/` | Tre situazioni del lavoro riproposte alla skill `orchestration` e confrontate con quanto era stato deciso (M127); le trascrizioni sono in italiano | |
| `scripts/` | Script del paper: `measures.py` (costo per tipo di unità, lavoro in parallelo), `agents.py` (agenti dei workflow, dai log della macchina), `screens/` (cattura delle schermate della sezione 4.1) | |

Ogni risultato di un passo è accompagnato da un file `<output>.metrics.json` (durata, token, costo ai prezzi di listino
delle API: un equivalente, non una fattura). `python3 tools/totals.py --root . --out totals.md` ne calcola la somma
(815.07 USD per i file; le altre due righe di `totals.md` provengono dai log della macchina, come spiega il paper), e
`python3 scripts/measures.py --root .` fornisce il costo per tipo di unità e gli agenti attivi nello stesso momento
(sezioni 3.5 e 4.2).

## Usare il metodo su un'altra applicazione

**1. Preparare un nuovo repository.** Non partire da una copia completa di questo: contiene i risultati del lavoro su
CardDemo, quindi `/orchestration` segnalerebbe i passi come già svolti. La sezione 4.4 del paper riporta i comandi. In
breve, il nuovo repository contiene l'applicazione da migrare in `legacy/`, in sola lettura, con `.claude/`, `tools/`,
`collaterals/`, `.github/` e `CLAUDE.md` copiati da qui, un `decision-log.md` vuoto (con il solo titolo) e un repository
remoto su GitHub. Sulla macchina, oltre agli strumenti indicati sopra, servono: Claude Code e la riga di comando di Codex,
entrambi con accesso effettuato; la riga di comando di GitHub (`gh`), con accesso effettuato; PyYAML (`pip install pyyaml`)
e ripgrep (`rg`) per gli estrattori.

**2. Avviare la sessione di orchestrazione.** Nella cartella del nuovo repository:

```bash
claude
```

poi, al prompt di Claude Code:

```
/orchestration
```

È l'unica skill da ricordare. La sessione resta aperta fino alla fine della migrazione. Controlla il materiale di
partenza, legge dal repository quale passo è stato svolto e quale viene dopo
(`.claude/skills/orchestration/scripts/state.py`) e indica la skill da digitare.

**3. Seguire le sue indicazioni.** Per ogni passo della preparazione, aprire una *nuova* sessione di Claude Code nella
stessa cartella e digitare la skill indicata, per esempio `/program-cards`. Quando quella sessione termina, tornare alla
sessione di orchestrazione e comunicarlo: questa ricontrolla il risultato, corregge il metodo dove il lavoro ne rivela un
difetto e indica la skill successiva. Se la sessione di orchestrazione va persa, aprirne una nuova e digitare di nuovo
`/orchestration`: lo stato è nel repository, non nella conversazione.

Una volta pubblicate le issue, il pilota e le prime ondate si avviano a mano, una skill alla volta. Dalla terza ondata la
sessione di orchestrazione può lanciare il ciclo che avvia gli agenti da solo. Chiede conferma una volta, prima del primo
lancio, perché il ciclo non ha un limite di spesa: concordarne uno e controllare il costo dopo ogni ondata.

Dove lo spiega il paper: sezione 2.2 (le sei fasi), sezione 2.5 e Figura 7 (come si conduce una migrazione e chi fa che
cosa), sezione 4.3 (come stimare tempi e costi prima di cominciare), sezione 4.4 (preparare il repository, le prime unità,
riprendere dopo un'interruzione).

La skill `orchestration` è stata scritta dopo il lavoro su CardDemo (decisione M126): durante quel lavoro il ruolo
derivava dalla conversazione con l'autore. In seguito la skill è stata provata soltanto sull'avvio di una migrazione e
sulla presa in carico di una già iniziata.

I passi, in ordine, ciascuno in una nuova sessione di Claude Code:

| Fase nel paper | Passo | Skill | Che cosa produce |
| --- | --- | --- | --- |
| A | 0 | `/pre-analysis-2-java` | Censimento dell'applicazione di partenza e stack di destinazione, componente per componente |
| A | 1 | `/program-cards` | Una scheda per programma, il grafo delle dipendenze, chi legge e chi scrive ogni archivio di dati |
| A | 2 | `/bounded-contexts` | Programmi raggruppati in base alla titolarità dei dati, interfacce, ordine del lavoro in parallelo |
| B | 3 | `/foundation-2-java` | Il progetto Java, i container, i controlli di conformità di cui è dimostrata la capacità di fallire, il nucleo condiviso |
| B | 4 | `/data-2-java` | Tracciati record, tabelle, un caricamento verificato con un percorso di andata e ritorno identico byte per byte |
| C | 5 | `/legacy-references` | I programmi batch eseguiti nel container di riferimento e i loro risultati registrati |
| C | 6 | `/parity-tests-2-java` | I test che la traduzione deve superare, scritti prima di essa |
| D | 7 | `/issues-2-java` | La migrazione come coda di issue su GitHub, con un manifesto che copre ogni file |
| E | 8 | `/implement-issue-2-java <n>` | Un agente, una issue, una pull request (con `/next-wave` e `/review-unit` per aprire e integrare) |
| F | 9 | `/adversarial-review` | Difetti deliberati su un campione di programmi e totali di tempi e costi |

`CLAUDE.md` contiene le regole su cui si basano le skill (un passo alla volta, `legacy/` mai modificata, un file di
metriche per ogni risultato, ogni scelta in `decision-log.md` con le sue alternative, chi decide). Le etichette usate dalla
coda e dal workflow vengono create dalle skill che ne hanno bisogno (il passo 7 crea quelle della coda e `method`, il passo
9 `finding`); se si preferisce, `tools/github_setup.sh OWNER/NAME` le crea tutte insieme in anticipo. Il passo 6 richiede la
riga di comando di Codex, con accesso effettuato.

## La documentazione del lavoro svolto

Il lavoro si è svolto in un altro repository, tramite issue e pull request; questo ne è la copia pubblicabile. Dove un
documento dice "#205" o "pull request #228", il file è `evidence/github/issues/205.md` o `evidence/github/pulls/228.md`;
gli identificativi dei commit citati in quei documenti appartengono al repository di origine. `experiment-03` è il nome che
il lavoro aveva mentre era in corso, e i documenti citano un diario della sessione di orchestrazione, che non è pubblicato.
Non sono pubblicate nemmeno le trascrizioni grezze della riga di comando dell'altro modello (`codex-run*.log` e
`pre-analysis/review/review-1.log`, 119 file, 50 MB): si conserva ciò che gli è stato chiesto e ciò che ha risposto
(`prompt.md`, `codex-answer.md`, `asked.json`), mentre token e tempi sono nei file delle metriche. I percorsi della
macchina su cui si è svolto il lavoro compaiono come `<repo>`, `<workspace>`, `<disk>`, `<home>`.

## Esclusione di responsabilità

Questo repository è materiale di ricerca e dimostrazione. L'applicazione, le skill e gli strumenti sono forniti "così come
sono", senza garanzie di alcun tipo, e gli autori non rispondono dei danni derivanti dal loro uso, nella misura e nei limiti
stabiliti dalle sezioni 7 e 8 della licenza Apache 2.0 (`LICENSE`).

L'applicazione migrata non è stata validata per la produzione. I dati, gli utenti e le password sono dimostrativi, e le
differenze note rispetto all'originale sono elencate in `adversarial-review/declared-limits.md`. Chi intende usare in
produzione una parte qualsiasi di questo repository deve prima verificarla, sotto la propria responsabilità.

## Licenza

Tutto il contenuto di questo repository è distribuito con licenza Apache 2.0 (`LICENSE`, `NOTICE`). `legacy/` è AWS
CardDemo, non modificata, copyright Amazon.com, Inc. o sue affiliate, con la stessa licenza (`legacy/LICENSE`,
`legacy/NOTICE`); l'applicazione Java e i dati registrati ne sono derivati. Le schermate dell'applicazione migrata mostrano
layout, testi, programmi e dati di esempio derivati da AWS CardDemo e per quel materiale restano soggette alla licenza
Apache-2.0. Il testo del paper non è in questo repository ed è distribuito separatamente con licenza CC BY-NC 4.0, salvo i
materiali e i marchi di terzi. Marchi, nomi commerciali e loghi di terzi restano dei rispettivi titolari, non sono concessi
in licenza con Apache-2.0 o CC BY-NC 4.0 e sono citati soltanto per identificare le tecnologie usate, senza implicare
sponsorizzazione o approvazione.
