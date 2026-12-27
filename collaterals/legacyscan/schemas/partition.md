# Schema `partition.json` (output of `legacyscan partition`)

| Key | Content |
|---|---|
| `params` | effective parameters (default + config + `--param`) |
| `scope_programs`, `orphans`, `optional_module_programs_out_of_scope` | perimeter (R0/R0b), programs without an entry point, programs outside the perimeter |
| `assignment` | `{program: {context, label, rule}}`; `rule` in R0b,R5,R7,R8,R8x,R9,R10,R11,R12 |
| `contexts` | `{label: {anchor, programs[], owned_entities[]}}` |
| `vsam_entities`, `absorbed`, `entity_owner`, `ref_votes`, `entity_writers`, `entity_readers`, `entity_copybook`, `key_fields` | data entities and ownership (R1-R6) |
| `shares` | read shares per program (R8) |
| `metrics` | `{label: {M_domain,M_total,in_domain,in_all,out_domain,out_all,programs}}` (R15) |
| `chosen_for_skeleton`, `chosen_anchor` | chosen context (min `M_domain`, then `programs`, then label) |
| `cross_edges` | `[kind, from_program, from_anchor, to, to_anchor, evidence file:line]`, kind in XCTL/CALL/DATA-R/DATA-W |
| `copybook_class` | `{copybook: {class: shared-kernel|context-local|system, contexts[]}}` (R13) |
| `contracts` | `{label: {consumes[], publishes[]}}` |
| `sensitivity` | `[{param,value,changes:{program:[from,to]}}]` |

`partition-report.md` contains the same information in readable form, with file:line evidence.
