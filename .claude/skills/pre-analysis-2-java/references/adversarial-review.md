# Adversarial review of the document

Read this unless the user said no review in step 2.

The reviewer's job is to **falsify** the document, not to improve its prose. It must start from a clean
context: it gets the document, the evidence folder and read access to `legacy/` and `collaterals/`, and
nothing of this session's reasoning, because a reviewer that is told why a choice was made tends to agree
with it.

## Who reviews

Use the reviewer preselected in step 2, or the one the user named instead.

**A Claude model.** Launch a fresh subagent (not a fork of this session) with the model the user named, and
give it the prompt below as its whole task. If the session cannot start a subagent with that model, say so
and ask whether to use another model or skip; do not silently review with the same context that wrote the
document.

**Another coding agent (for example Codex CLI).** First check it is installed (`command -v codex`). If it is
not, tell the user and offer a Claude model instead. Run it non-interactively, read-only, from the working
directory, with standard input closed (without that some agents wait for input forever):

```bash
mkdir -p pre-analysis/review
codex exec -s read-only -o pre-analysis/review/review-1.md "$(cat pre-analysis/review/prompt.md)" < /dev/null \
  > pre-analysis/review/review-1.log 2>&1
```

Never give an external agent write access or a full-access sandbox for this: it only needs to read. For a
different agent, use its own read-only, non-interactive mode; if it has none, do not use it.

Sending the document and the legacy sources to another provider is the user's choice; if the user picked an
external agent, that choice is made. Do not send anything else (no session transcript, no user details).

## The prompt

Write it to `pre-analysis/review/prompt.md`, unchanged, so that the review can be repeated:

```
You are the adversarial reviewer of a pre-analysis for migrating a legacy application to a Java stack in
containers. You have no other context than this folder. Your mandate is to falsify the document
`suggested-destination-stack.md`, not to help it pass. Do not modify any file.

Material: the document; `pre-analysis/` (evidence: inventory.json, outputs of tools, commands);
`legacy/` (the legacy sources, read-only); `collaterals/` (earlier tools).

Check, in this order:
1. Facts. Take every count and every statement about the legacy and verify it on the sources, citing
   path:line. Rerun `python3 tools/inventory.py legacy` and compare.
   Report every number you could not reproduce.
2. Omissions. Find technologies, file types, programs, utilities, system services or data stores present in
   `legacy/` that have no row in the component map and no explicit out-of-scope decision.
3. Counterparts. For each row, look for legacy behaviour that the proposed Java piece does not preserve and
   that the "must preserve" column does not mention. Look for pieces included without a need shown by the
   evidence, and for needs left without a piece.
4. Containers and versions. Every component must have an image and a pinned version. Check that the
   versions exist and are compatible with each other; say which ones you could verify and how.
5. Tools. For each tool marked "covered", check that the evidence shows it actually ran here. For each
   capability, ask whether the migration can proceed without it; point out missing capabilities, in
   particular any family of programs that has no way to obtain an executable reference.
6. Conformance rules. For each rule, say whether a command could really check it, and how it could pass
   while the rule is violated.
7. Choices. Check that what the user required is respected, and that a choice the user never confirmed is
   not presented as confirmed or required.

Answer in English with: (a) a one-line verdict: SOUND, SOUND WITH RESERVATIONS, or NOT
SOUND; (b) a numbered list of findings, each with severity (blocking / important / minor), the evidence
(path:line or command and output) and the correction you ask for; (c) what you could not check and why.
No praise. Do not cite paths outside this folder.
```

## What to do with the findings

1. Save the reviewer's full output under `pre-analysis/review/` (one file per round). It is evidence: do not
   summarize it away.
2. Give every finding a disposition, written in the document:
   - **accepted**: correct the document (and the evidence, if a number was wrong);
   - **rejected**: only with evidence you verified on the sources, stated next to the finding. With equal
     doubt, the reviewer is right: you wrote the document, so you are not a neutral judge of it;
   - **left to the user**: when it is a decision, add it to the open questions.
3. If a finding shows a pattern (for example one uncounted file type), look for the same pattern in the whole
   document, not only where it was reported.
4. Add section "11. Adversarial review" to the document: who reviewed (model or agent, version if known),
   the verdict, a table finding / severity / disposition / where it was fixed, and the path of the full
   output.
5. One round is the default. Run a second, restricted to the findings of the first and to what changed, only
   if a blocking finding was accepted and the user agrees. Never more than two: beyond that, the remaining
   disagreement goes to the user as an open question.
