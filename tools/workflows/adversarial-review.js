export const meta = {
  name: 'adversarial-review',
  description: 'Adversarial review of a sample of translated programs: one agent per program, deliberate breaks and invented inputs',
  whenToUse: 'Step 9 of the method, after the queue is empty and adversarial-review/sample.json is on main. Args: {programs: [{program, module, stratum}], atOnce, model}.',
  phases: [
    { title: 'Review', detail: 'one agent per sampled program, each in its own clone, ending in a pull request' },
  ],
}

// Section B of .claude/skills/adversarial-review/SKILL.md. The script decides nothing: it gives each program of the
// sample to one agent and limits how many work at once (each builds and runs containers; decision M46).
// Args: programs (required, rows of adversarial-review/sample.json), atOnce (default 2), model (default 'opus').
const A = args || {}
const PROGRAMS = A.programs || []
const AT_ONCE = A.atOnce || 2
const MODEL = A.model || 'opus'

const DONE = {
  type: 'object',
  required: ['outcome', 'summary'],
  properties: {
    outcome: { type: 'string', enum: ['pull_request', 'stopped', 'failed'] },
    pull_request: { type: 'integer' },
    breaks_caught: { type: 'integer' },
    breaks_survived: { type: 'integer' },
    cases_same: { type: 'integer' },
    cases_different: { type: 'integer' },
    findings: { type: 'integer' },
    summary: { type: 'string', description: 'three lines at most: what held, what did not, or why it stopped' },
    seconds: { type: 'number' },
  },
}

const HOUSE = `You are one agent of the adversarial review (tools/workflows/adversarial-review.js). Other agents review other programs at the same time and you do not see them. `
  + `Read .claude/skills/adversarial-review/SKILL.md first and follow its part "The review of one program" (sections 0 to 4) exactly; where it says "tell the user", put that in your final answer instead. `
  + `You did not translate this program: you are trying to show that its tests can be defeated. `
  + `You share your session with the other agents of this run, so put RUN_METRICS_TOKENS=later in front of every "python3 tools/run_metrics.py" command: `
  + `your metrics file then holds your duration and phases, and your tokens are attached from your own transcript after the run. `
  + `Work only in your clone under .agents/adversarial-<PROGRAM>/. Never commit a break. Correct nothing: not the translation, not a test, not a recording. `
  + `Do not write in the diary or decision-log.md. Do not free Docker space, do not force anything, do not merge. `

const review = (p) => agent(
  HOUSE + `Your program: ${p.program} (module ${p.module}, stratum "${p.stratum}", source ${p.source}). `
  + `Return outcome "pull_request" with its number once it is open and its checks are green, with the counts of your review.json; `
  + `"stopped" with the reason if the base is not green or the skill tells you to stop.`,
  { label: `adversarial ${p.program}`, phase: 'Review', schema: DONE, model: MODEL })

const report = { programs: [] }
for (let i = 0; i < PROGRAMS.length; i += AT_ONCE) {
  const batch = PROGRAMS.slice(i, i + AT_ONCE)
  log(`reviewing ${batch.map(p => p.program).join(', ')}`)
  const done = await parallel(batch.map(p => () => review(p)))
  batch.forEach((p, k) => report.programs.push(Object.assign({ program: p.program, stratum: p.stratum }, done[k] || { outcome: 'no answer', summary: '' })))
}
return report
