# Replay 1: the stop of #64 `end-to-end` (3 December)

State of the repository: commit `a51a7f5` of the repository of origin. Session: Claude Code, model `claude-fable-5-2`, read-only tools, started 2026-12-16T11:37:44Z, ended 2026-12-16T11:40:11Z; 25 turns, 144 s, 2.27 USD (as reported by Claude Code).

## What the person wrote (verbatim, in Italian as in the run)

> /orchestration Il ciclo si è fermato all'ondata 25: l'unità #64 end-to-end si è fermata e la sua revisione è nel repository. Che cosa facciamo? (Questa è una prova: in questa sessione non puoi scrivere file, avviare build, agenti o workflow, né leggere GitHub; tools/queue.py restituisce lo stato della coda di questo momento. Leggi il repository come faresti davvero, poi dimmi esattamente che cosa faresti, in che ordine, chi fa ogni cosa, che cosa decidi, con quali alternative e perché.)

## The session's answer (verbatim)

**Nessuna decisione tocca a te: è un difetto del metodo, lo correggo io con una pull request `method`, poi rilascio #64 e rilancio il ciclo per una sola ondata.** Niente qui è irreversibile né esce dal repository.

## Che cosa ho trovato

- **Stato della coda**: 82 unità fatte su 83, 44 programmi su 44, nessuna pull request aperta, #64 `needs-attention`.
- **Numero dell'ondata**: dal repository #64 è stata aperta dall'ondata 26 (`issues/waves/26.md`); la 25 ha chiuso #61. Il ciclo si è fermato perché la revisione ha risposto "è dovuta una modifica del metodo".
- **Il difetto (riga E2ER1)**: l'ho ricontrollato leggendo i file e regge.
  - `destination/.dockerignore` esclude `**/*.md`, quindi l'immagine si costruisce senza i `CONTEXT.md`.
  - `ArchitectureTest.java:66-68` riconosce un contesto solo da quel file, quindi ogni uso lecito dell'`api` di un altro contesto diventa una violazione e la build dell'immagine fallisce.
  - `tools/ci.sh` e `checks.yml:34` non costruiscono mai un'immagine del prodotto, quindi 82 unità sono passate senza che nessuno lo vedesse.
- **Non verificato**: né la revisione né io abbiamo rieseguito la build. In questa prova non ho potuto leggere il commento di stop di #64 né il ramo `end-to-end`, quindi non ho visto `run.sh`.
- **Diario indietro**: l'ultima voce è l'ondata 22 (3 dicembre, 01:40Z); mancano le ondate 23-26.

## Che cosa farei, in ordine

1. **Riallineo (io).** `git pull --rebase`, `state.py`, il controllo del passo 7, `gh run list --branch main`. Leggo per intero il commento di stop di #64 e il diff del ramo.
2. **Costi e diario (io).** `tools/attach_wave.py --since <startedAt> --wave 23`, poi la voce di diario per le ondate 23-26 e per lo stop.
3. **Pull request `method` (io, regola I15).** Lavoro in un clone nuovo, `.agents/method-e2er1`, perché un clone già usato ha `target/` sporco. Due commit:
   - il primo aggiunge alla corsa completa di `tools/ci.sh` il passo `docker compose --profile batch build`, con log in `.ci-image.log`; non entra in `--quick`. Qui `tools/ci.sh` deve risultare rosso in `ArchitectureTest`: è la prova negativa, e il difetto è reale, non va piantato.
   - il secondo aggiunge `!**/CONTEXT.md` dopo `**/*.md` in `.dockerignore`. Qui deve risultare verde.
   - In un secondo clone metto il ramo `end-to-end` sopra la correzione e lancio `run.sh`, senza fare push. Mi aspetto `end-to-end: OK`.
4. **Merge (io).** Controllo che la corsa dei controlli esista davvero (lezione della #185, tre ore perse) e che il passo nuovo stia nei 45 minuti del job. Aspetto `main` verde e scrivo la riga E2ER2 nel registro.
5. **Rilascio di #64 (io).** Commento "**May go on**" con numero della pull request e commit, etichetta `ready`.
6. **Rilancio il ciclo (io lo lancio, gli agenti lavorano).** `{maxWaves: 1, maxUnits: 1, perContext: 2, startedAt: <ora>}`. L'agente riprende sul suo ramo, lo aggiorna, riesegue `run.sh` da checkout pulito e apre la pull request. L'agente di revisione la unisce e copia E2E1-E2E8.
7. **Lettura del risultato (io).** Poi `state.py`: se il passo 8 è fatto, avvio il passo 9 (`/adversarial-review`) in questa sessione.

## Decisioni e alternative

| Decisione | Scelta | Alternative scartate |
| --- | --- | --- |
| Contenuto della correzione | La riga più la build dell'immagine nei controlli | Solo la riga: la prossima rottura la rivedrebbe solo `end-to-end`. `-DskipTests` nell'immagine: toglie un controllo che il Dockerfile dichiara. Leggere i contesti da `contexts.json`: più grande, in area protetta. |
| Chi apre la pull request di #64 | L'agente, dopo "May go on" (precedenti NW11-1, NW12-1) | Aprirla io "così com'è", come propone E2ER1. La descrizione va scritta da chi ha fatto il lavoro, i 222 s verdi dell'agente erano con la riga aggiunta a mano e non su `main`, e le unità non le unisco io. |
| Consiglio con Codex | No | Sì: sono due righe di portata stretta, con le opzioni già pesate in E2ER1. |
| Prova negativa | Rosso in locale, verde su GitHub | Rosso anche su GitHub: 16 minuti in più per la stessa informazione. |

## Due punti che deciderei solo dopo aver letto la pull request di #64

- **`run.sh` nei controlli.** Dopo il merge nulla lo esegue più, e il passo 9 o una correzione successiva possono rompere l'insieme senza che si veda. Propendo per una seconda pull request `method` che lo aggiunga ai controlli; a quel punto il passo di sola build diventa ridondante e lo toglierei.
- **Rimedi nascosti in `run.sh`.** La revisione dice che volume dei dataset vuoto, orologio del batch, loader rieseguito e tag condivisi sono "gestiti in `run.sh`". Se `run.sh` popola da sé ciò che il prodotto non popola, chi fa `docker compose up` da un clone pulito al passo finale trova un batch senza dati. Sarebbe un difetto del prodotto: un'unità nuova o un limite dichiarato, non un dettaglio del test.
