# Totals of time and cost

From 255 metrics files, in the order the steps started. Costs are API list prices (`tools/pricing.json`): an equivalent, not an invoice.

| Step (where its metrics lie) | Files | Without tokens | Sum of durations | Requests | Output tokens | Cost USD |
| --- | --- | --- | --- | --- | --- | --- |
| pre-analysis | 1 | 0 | 0.6 h | 106 | 134115 | 8.33 (1 incomplete) |
| program-cards | 1 | 0 | 0.2 h | 54 | 57442 | 4.34 |
| bounded-contexts | 1 | 0 | 0.1 h | 18 | 18708 | 1.09 |
| foundation | 1 | 0 | 0.9 h | 109 | 257781 | 13.91 |
| data | 1 | 0 | 0.3 h | 77 | 90049 | 6.56 |
| references | 1 | 0 | 0.3 h | 69 | 79246 | 5.60 |
| tests | 4 | 0 | 3.1 h | 534 | 726639 | 51.51 (4 incomplete) |
| issues | 1 | 0 | 0.6 h | 80 | 113602 | 7.36 (1 incomplete) |
| implementation: units | 111 | 5 | 28.1 h | 5834 | 5208020 | 491.18 (1 incomplete) |
| implementation: reviews | 87 | 1 | 3.5 h | 1833 | 968516 | 90.73 |
| implementation: opening the waves | 28 | 2 | 4.4 h | 914 | 493960 | 47.44 |
| implementation: corrections of the method | 7 | 1 | 3.6 h | 550 | 370351 | 45.12 |
| adversarial-review | 11 | 0 | 4.7 h | 553 | 353766 | 41.92 |
| **All metrics files** | 255 | 9 | 50.3 h | | | **815.07** |

- Agents of the session with no metrics file: 99.76 USD (79 agents)
- Conversation of the orchestration session, outside the measured steps: 297.05 USD (1415 requests)
- **Everything measured: 1211.88 USD.**
- Calendar: from 2026-11-28T17:02:35+00:00 to 2026-12-03T20:15:44+00:00, 123.2 h (5.1 days). The sum of the durations counts agents that worked at the same time once each, and includes waiting for checks and for the user.

External agents (their tokens are reported by the steps; cost not priced):

- codex (gpt-6.1-sol): 8985431 tokens, 14.9 h
- codex-council (gpt-6.1-sol): 226366 tokens, 0.1 h

Not in these totals: what was done before the first step started its clock; the time of the person; the checks run by the continuous integration (minutes of hosted runners).
