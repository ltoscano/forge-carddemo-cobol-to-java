# Template of `suggested-destination-stack.md`

Keep these sections and this order. Replace the guidance in italics. Tables may gain rows, not lose columns.

```markdown
# Suggested destination stack

*Status: suggestion, awaiting approval. Date. Legacy analysed: name, commit or archive hash if known.*

## 1. Summary

*Ten lines at most: what the legacy is, the proposed stack in one sentence, the choices that most need a
human decision, the main gap in tooling.*

## 2. Choices and who made them

*The preselection shown to the user, one line per point (Java side, data, messaging, UI, runtime, scope,
exclusions, adversarial review) with its reason from the census; then the user's answer, verbatim. For each
point, its status: required by the user / preselected, confirmed by the user / preselected, not confirmed.*

## 3. What is in the legacy

*From `pre-analysis/inventory.json`. A table of file kinds (files, lines), programs by family, and one table
of the technologies found with count and up to three `path:line` evidences. Then: unknown file types and what
they turned out to be; programs nobody runs or calls; system services and utilities referenced but not in
the tree. Command to reproduce at the top.*

## 4. Component map

| Legacy component | Found (count, evidence) | Java counterpart | Alternatives considered | Must preserve (not automatic) | Source of the choice | Confidence |
| --- | --- | --- | --- | --- | --- | --- |

*"Source of the choice" is one of: required by the user / preselected, confirmed by the user / preselected,
not confirmed. One row per
technology in section 3. Rows for things left out of scope say who decided it.*

## 5. Destination stack, containerized

### 5.1 Components and versions

| Service | Role | Image | Version (pinned) | Version verified on (source, date) |
| --- | --- | --- | --- | --- |

### 5.2 Topology

*Services, who talks to whom, ports, volumes, health checks, data loading, profiles. A small text diagram is
enough. How one starts everything from a clean clone.*

### 5.3 Build, test and tooling in containers

*Build images, test dependencies as real containers, analysis tools and the legacy execution environment as
images. Host prerequisites: container runtime and Git only; anything else is listed as an exception with the
reason.*

### 5.4 Baseline pieces left out, and what has no containerized or open equivalent

## 6. Collaterals: what was tried

| Tool | Command run | Result | Output | What it needs to work here |
| --- | --- | --- | --- | --- |

*Result is one of: ran and output inspected / ran with errors / did not run. "Not tried" is allowed, with the
reason.*

## 7. Tools to build

| Capability | Status | Tool (existing or proposed) | Inputs | Outputs and format | How its output is checked | Size |
| --- | --- | --- | --- | --- | --- | --- |

*Status: covered / partly covered / external candidate (tried or not tried) / to build. Dependency graphs
and executable references each have their own rows. End with the order in which the tools should be built
and why.*

## 8. Conformance rules for the next step

*One paragraph, then:*

~~~yaml
approved:
  - id: ...            # short stable id
    technology: ...
    version: ...
    check: ...         # how a command can verify it (dependency allow-list, base image, import, type)
forbidden:
  - id: ...
    technology: ...
    reason: ...
    check: ...
~~~

## 9. Risks and open questions

*Numbered. For each question: what decision is needed, who can take it, what is blocked until then.*

## 10. Notes for the next steps

*Observations useful later (candidate families, data ownership hints, programs that look hard). Not
decisions.*

## 11. Adversarial review

*Only if a review ran. Reviewer (model or agent, version), date, verdict, path of the full output.*

| # | Finding | Severity | Disposition (accepted / rejected with evidence / left to the user) | Where fixed |
| --- | --- | --- | --- | --- |

## Appendix: commands run

*Every command that produced a number or a result in this document, in order.*
```

(The inner block uses `~~~` only because it sits inside a fenced template; a normal fenced `yaml` block is fine in the real document.)
