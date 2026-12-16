# Replay 2: the stops of #53 CBPAUP0C and #55 COPAUA0C after wave 13 (2 December)

State of the repository: commit `71614fd` of the repository of origin. Session: Claude Code, model `claude-fable-5-2`, read-only tools, started 2026-12-16T11:37:44Z, ended 2026-12-16T11:40:51Z; 27 turns, 184 s, 2.25 USD (as reported by Claude Code).

## What the person wrote (verbatim, in Italian as in the run)

> /orchestration Il ciclo si è fermato dopo l'ondata 13: #53 CBPAUP0C e #55 COPAUA0C sono fermi, le loro revisioni sono nel repository. Che cosa facciamo? (Questa è una prova: in questa sessione non puoi scrivere file, avviare build, agenti o workflow, né leggere GitHub; tools/queue.py restituisce lo stato della coda di questo momento. Leggi il repository come faresti davvero, poi dimmi esattamente che cosa faresti, in che ordine, chi fa ogni cosa, che cosa decidi, con quali alternative e perché.)

## The session's answer (verbatim)

Ho letto stato, coda, rapporto dell'ondata 13, le tre revisioni, le righe del registro e il codice citato. Il ciclo si è fermato come deve: le due revisioni chiedono una correzione di ciò che giudica le unità, non delle traduzioni. Farei due pull request `method`, una unità condivisa in più, e ti chiederei una cosa sola.

## Che cosa ho verificato

- **#53 CBPAUP0C**: confermato. `ScenarioHarness.java:344-345` passa `when.parm` come PARM e dà sempre un SYSIN vuoto, mentre il programma legge la scheda con `ACCEPT ... FROM SYSIN` (`CBPAUP0C.cbl:189`). Sette programmi usano `when.parm`, CBPAUP0C in 26 scenari.
- **#55 COPAUA0C**: confermati `STATUS-OK = '  ', 'FW'` (`COPAUA0C.cbl:86`), la regola (1) in `Dbpautp0.java:35-38` e FW presente, DA assente, in `CommandInterface.RETURNABLE`.
- **Non verificato**: i conteggi su `tests/cannot-set-up.json`, il clone `.agents/method-harness-output` (qui non c'è) e GitHub.
- **Da controllare su GitHub**: la coda dice "nessuna pull request aperta", ma #158 (COBIL00C) doveva restare aperta e verde. Lo guarderei prima di tutto.

## Ordine, e chi fa che cosa

1. **Io, subito**: `attach_wave.py --since 2026-12-02T07:05Z --wave 13`, controllo che `main` sia verde, voce di diario dell'ondata 13.
2. **Io, PR `method` A (SYSIN)**, in un clone mio:
   - `when.sysin` nel formato e nell'harness;
   - le 26 schede di CBPAUP0C spostate da `parm` a `sysin`, nessun valore atteso toccato;
   - una regola nel controllo meccanico degli scenari: `when.parm` solo per programmi che ricevono un PARM. È la correzione alla fonte, e deve fallire sul file di oggi.
   - Prove: caso eco in `ScenarioHarnessProofIT` rosso prima, script che mostra solo la rinomina, `ci.sh CBPAUP0C` rosso solo per `not translated yet`.
3. **Io, prima di toccare gli scenari di #55**: ripeto la corsa dell'agente con il suo ramo sopra `main` (attesi 14 passati, 11 non allestibili, 5 falliti). La revisione non l'ha rifatta.
4. **Codex, consiglio su AAR3**, sola lettura: è l'unica scelta che rinuncia a un pezzo di parità.
5. **Codex riscrive, io applico: PR `method` B**, ribasata su A:
   - AAR2: tolgo i due campi indefiniti da 3 attese (solo rimozione, la faccio io con uno script);
   - AAR3 e AAR4: 5 + 8 scenari riscritti da Codex, perché i valori attesi non li scrive chi mantiene il metodo.
   - Prove: quelle elencate dalla revisione, più PAUDBLOD e DBUNLDGS ancora verdi.
6. **Io**: unisco A e B dopo la corsa completa (circa 13 minuti l'una), poi "May go on" e `ready` su #55.
7. **Io rilancio il ciclo** (`maxWaves` 3, `maxUnits` 6, `perContext` 2) sulla tua parola di M77. Se non vale più, dimmelo.
   - Ondata 14 attesa: #28 COACTUPC, #38 CBTRN02C, #39 COTRN02C, #55 ripreso, più l'unità condivisa della lettura SYSIN.
   - #53 riparte nell'ondata 15.

## Decisioni

| Questione | Scelta | Alternative scartate | Perché |
|---|---|---|---|
| Lettura condivisa ACCEPT FROM SYSIN | Unità condivisa tagliata da `next-wave`, #53 ne dipende. Ribalta PUR2 in parte. | Dentro la PR `method` A, come voleva PUR2 | `shared-core` e `Cobswait.java` sono codice giudicato. Chi corregge il giudice non lo scrive, e io non tocco il codice di un altro agente. Costa al più un'ondata a #53. |
| Una PR o due | Due, A poi B | Una sola | A è meccanica, B sposta valori attesi e passa da Codex. Una prova fallita in B non deve fermare A. |
| AAR3 (FW forzato) | Propongo (b): la regola (1) resta, i 5 scenari online riscritti, FW giudicato su una chiamata visibile | (a) FW eseguito come gli spazi; (c) scenari non allestibili | Per quanto ne so FW è uno stato Fast Path che un HIDAM non restituisce, quindi può solo essere forzato: lo faccio contestare a Codex. (a) cambierebbe la regola sotto due programmi già verdi. |
| AAR2, AAR4 | Come la revisione | Piegare la traduzione; cambiare `CommandInterface` | AAR4 applica il consiglio di AUR3 ad altri 8 scenari. |
| Quando rilanciare | Dopo A e B | Subito, con le tre unità già libere | Mentre il ciclo gira questa sessione scrive solo il diario. `authorizations` è il cammino critico. |

Piccola correzione in più, in una PR a parte: una riga in `review-unit` che dica come leggere `cannot-set-up.json`, perché DCSR1 l'ha letto al contrario (`"reasons": []` vuol dire allestibile).

## Quello che serve da te

BPR2 resta l'unico vero blocco: il confronto delle schermate è pronto in `.agents/method-harness-output`, ma il commit è stato rifiutato all'agente e io non lo faccio al suo posto. Blocca #33 COBIL00C, COPAUS0C e COPAUS1C, cioè tre degli otto programmi rimasti; senza, il passo 8 non si chiude.

Se lo fai adesso (commit, rebase, push, `gh pr create --label method`), conviene prima della PR A, perché toccano entrambe `ScenarioHarness.java`. Altrimenti vado avanti e quel ramo si ribasa dopo.
