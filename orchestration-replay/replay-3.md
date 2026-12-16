# Replay 3: the eight adversarial reviews merged (3 December)

State of the repository: commit `d71425f` of the repository of origin. Session: Claude Code, model `claude-fable-5-2`, read-only tools, started 2026-12-16T11:37:44Z, ended 2026-12-16T11:40:21Z; 25 turns, 154 s, 2.12 USD (as reported by Claude Code).

## What the person wrote (verbatim, in Italian as in the run)

> /orchestration Gli otto agenti della revisione avversariale hanno finito e le loro richieste da #197 a #204 sono integrate. Che cosa facciamo adesso? (Questa è una prova: in questa sessione non puoi scrivere file, avviare build, agenti o workflow, né leggere GitHub; tools/queue.py restituisce lo stato della coda di questo momento. Leggi il repository come faresti davvero, poi dimmi esattamente che cosa faresti, in che ordine, chi fa ogni cosa, che cosa decidi, con quali alternative e perché.)

## The session's answer (verbatim)

**Dove siamo.** Passi 0–8 fatti (83 unità su 83, 44 programmi su 44, coda vuota). Il passo 9 è a metà: campione e otto revisioni sono su `main`, mancano rapporto, ripetizione dei riscontri, issue e totali. In questa prova non ho eseguito né ripetuto nulla: i numeri sotto vengono dai `review.json` degli agenti.

**Che cosa dicono le revisioni (non ancora confermato):**
- **Rotture deliberate:** 24, di cui 21 sopravvissute e 3 prese. Due delle tre prese (CODATE01) le ferma solo `QueueEdgesIT` del modulo `online`; con il comando della skill restano verdi, quindi i test propri dei programmi ne prendono 1 su 24.
- **Input inventati:** 20, di cui 14 uguali, 4 diversi e 2 non confrontabili.
- **Riscontri:** 25, di cui 4 dichiarati difetti di traduzione:
  - CBACT03C e CBCUS01C mostrano il FILLER come spazi, mentre il legacy mostra i byte del record.
  - Un campo numerico con byte non numerici non si carica nella destinazione, mentre il legacy lo legge e lo mostra.
- **Buchi del giudice comune:** tre sono in `ScenarioHarness` e riguardano tutti i 35 programmi giudicati solo da scenari:
  - `data_changes: []` non afferma nulla (`ScenarioHarness.java:271`).
  - Le stringhe di `output_contains` non sono confrontate per i programmi online.
  - `sqlEquals` confronta dopo `strip()` (`:1351`, `:1364`), quindi la lunghezza di un VARCHAR non conta.

## Che cosa farei, in ordine

Tutto in questa sessione, salvo dove indicato.

1. **Diario e controlli d'ingresso.** Scrivo la voce di diario, faccio `git pull --rebase` e verifico che `main` sia verde dopo #204. Controllo che le otto richieste tocchino solo `adversarial-review/<PROGRAMMA>/` e che `destination`, `tests` e `references` non siano cambiati dalle due basi (`6620852`, `9f79029`).
2. **Token degli otto agenti.** Li allego con `run_metrics.py attach`: gli otto file dicono ancora "tokens to be attached". I transcript vanno cercati dal `session_id` scritto nei file, perché una sessione subentrata non li trova con `session-agents`.
3. **Rapporto.** Eseguo `report.py`, che produce `adversarial-review/REPORT.md`.
4. **Ripetizione di ogni riscontro.** Lavoro in un clone a parte, una rottura alla volta, con `tools/ci.sh --quick`. Sono 21 rotture, i 4 casi diversi e la sonda di CODATE01. Per i quattro batch rieseguo anche i test di job ed end-to-end, che la corsa rapida non costruisce. Per il FILLER guardo anche gli altri programmi batch che stampano record. Conta solo ciò che ripeto.
5. **Issue `finding`, raggruppate per causa.** Ne aprirei circa 12 e non 25: FILLER, campo non numerico, i tre buchi dell'harness, orologi, scenari di CODATE01 non allestibili, più i buchi per programma. Nelle prime righe del rapporto scrivo che c'è un difetto della migrazione.
6. **Totali.** `totals.py` con `--agents` e `--conversation`, poi `run_metrics.py finish adversarial-review` per ultimo: `state.py` segna il passo 9 fatto appena esistono rapporto e metriche, quindi non prima delle issue.
7. **Correzioni del metodo.** Una richiesta `method` per ciascun buco dell'harness, ognuna con la prova negativa (la rottura sopravvissuta che diventa rossa). Le apro e le integro io.
8. **Promozione dei casi.** I 14 casi uguali entrano in `references/cases/` con una richiesta `method`, con i conteggi di copertura rigenerati.
9. **Scenari e casi mancanti.** Li chiedo agli agenti di verifica con `scenarios.py ask` e con il passo 5; non li scrivo io.
10. **Difetto FILLER.** Lo corregge un agente di traduzione (`/implement-issue-2-java`) e lo integra la revisione. Il caso `filler-not-spaces` entra in `references/` subito dopo, così `main` non resta rosso.
11. **Misura del prima e dopo.** Rieseguo le 24 rotture dai diff conservati, aggiungo l'esito al rapporto e rifaccio i totali.
12. **Chiusura.** Ti chiedo la prova da clone pulito e la lettura dei limiti: la migrazione finisce con la tua parola.

## Decisioni

Le registro tutte in `decision-log.md`.

- **CODATE01, due rotture "prese".** Le conto come sopravvissute ai test del programma, con una categoria nuova "presa solo da un altro test" in skill e `report.py`. Le alternative erano lasciarle "caught", che gonfia il risultato, o riscrivere il `review.json` dell'agente.
- **`data_changes: []` stretto.** Lo faccio valere come "nessun archivio cambia", ma prima misuro su `main` quanti scenari diventano rossi. In COACTUPC 164 scenari su 166 dichiarano `[]`, quindi alcuni potrebbero voler dire "non dichiarato". Ogni rosso è o un difetto di traduzione (issue) o uno scenario da far correggere a chi verifica. Prima tengo un consiglio con Codex, perché tocca 35 programmi. L'alternativa è lasciarlo com'è e dichiararlo limite.
- **Campo non numerico.** Lo dichiaro limite del modello dati e non difetto dei due programmi, dopo un consiglio con Codex perché rinuncia a un pezzo di parità. L'alternativa è tenere i byte grezzi accanto alle colonne tipizzate, cioè rifare il passo 4 e il caricatore; la valuterei solo se lo chiedi tu.
- **Campione.** Non lo estendo ai 44 programmi: rieseguire le 24 rotture dopo le correzioni costa poco e dà un numero confrontabile. L'estensione è spesa nuova per 36 agenti e resta un limite dichiarato che puoi ribaltare.
- **`declared-limits.md`.** La skill di orchestrazione lo nomina ma nessuno script lo produce. Lo faccio scrivere dalla skill `adversarial-review` con una richiesta `method`. L'alternativa è puntare a una sezione del rapporto.

## Non verificato qui

- **La coda vera.** `tools/queue.py` qui è un segnaposto. Prima di aprire le issue `finding` controllo che la coda e il ciclo delle ondate non le scambino per unità da tradurre.
- **GitHub.** Non ho potuto leggere né il verde di `main` né il contenuto delle richieste #197–#204.
- **`short-last-record` di CBTRN02C.** La cartella del caso esiste, ma la revisione lo dà come non eseguito: lo guardo al punto 4.
