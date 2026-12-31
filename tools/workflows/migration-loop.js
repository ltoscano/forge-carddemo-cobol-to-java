export const meta = {
  name: 'migration-loop',
  description: 'Run waves of the migration queue: open a wave, one agent per unit, review and merge, then the next wave, until a stop condition',
  whenToUse: 'After the skills next-wave, implement-issue-2-java and review-unit have been run by hand: to run one or more waves of the migration without a person starting each session. Args: {maxWaves, maxUnits, units, startedAt, model}.',
  phases: [
    { title: 'Open the wave', detail: 'the skill next-wave, unless the units are given' },
    { title: 'Implement', detail: 'one agent per unit, each in its own clone' },
    { title: 'Review', detail: 'the skill review-unit, one unit at a time, merges in the order of the plan' },
  ],
}

// The loop of decision M61. It decides nothing itself: every judgement is in a skill, run by an agent that reads
// the skill's file and follows it. What the script adds is the order, and the conditions that stop it:
//   - a review says the method must change (what judges the agents is never corrected by the loop);
//   - main is not green; a unit stopped that had already stopped once; nothing can be opened;
//   - the number of waves asked for is reached.
// There is no spending limit (removed by the user, decision M70): what a run spent is measured after each wave
// from the transcripts of its agents and reported, and stops nothing.
// Args (all optional): maxWaves (default 1), maxUnits per wave (default 4), perContext (default 1), startedAt (ISO time of the launch: agents started before it are not counted in the cost),
// model (default 'opus'),
// units: [{number, id}] to work as the first wave without running next-wave (issues already labelled ready).

const A = args || {}
const MAX_WAVES = A.maxWaves || 1
const MAX_UNITS = A.maxUnits || 4
// programs of one context that may be worked at the same time (decision M72: each program writes only files of its own)
const PER_CONTEXT = A.perContext || 1
// The agents run on the model the steps were measured with when a person started them (Claude Opus), not on the
// model of the session that launches the loop, so that their durations and costs compare with the waves done by hand.
const MODEL = A.model || 'opus'

const WAVE = {
  type: 'object',
  required: ['main_green', 'opened', 'stop'],
  properties: {
    main_green: { type: 'boolean' },
    opened: { type: 'array', items: { type: 'object', required: ['number', 'id'], properties: { number: { type: 'integer' }, id: { type: 'string' } } } },
    stop: { type: 'string', description: 'empty, or why no wave can be opened' },
    cost_usd: { type: 'number' },
    record: { type: 'string', description: 'path of issues/waves/<n>.md' },
  },
}
const DONE = {
  type: 'object',
  required: ['outcome', 'summary'],
  properties: {
    outcome: { type: 'string', enum: ['pull_request', 'stopped', 'failed'] },
    pull_request: { type: 'integer' },
    summary: { type: 'string', description: 'three lines at most: what was done, or why it stopped' },
    cost_usd: { type: 'number', description: 'from the metrics file of the run; 0 if none' },
    seconds: { type: 'number' },
  },
}
const VERDICT = {
  type: 'object',
  required: ['result', 'summary'],
  properties: {
    result: { type: 'string', enum: ['merged', 'sent_back', 'stop_method_change', 'stop_shared_part', 'stop_other', 'may_go_on'] },
    summary: { type: 'string', description: 'three lines at most' },
    decisions: { type: 'array', items: { type: 'string' }, description: 'ids of the rows written in decision-log.md' },
    owed: { type: 'string', description: 'what is owed before the unit, or others, can go on; empty if nothing' },
    cost_usd: { type: 'number' },
    main_green: { type: 'boolean' },
  },
}

const HOUSE = `You are one step of the migration loop (tools/workflows/migration-loop.js). Other agents work at the same time and you do not see them. `
  + `Follow the skill named below exactly, by reading its file first; where it says "tell the user", put that in your final answer instead. `
  + `Commit only the files you wrote, by name, and rebase before pushing (CLAUDE.md, "Several sessions write in this folder"). `
  + `You share your session with the other agents of this run, so put RUN_METRICS_TOKENS=later in front of every "python3 tools/run_metrics.py" command: `
  + `your metrics file then holds your duration and phases, and your tokens and cost are attached from your own transcript after the run; report 0 as your cost. `
  + `Do not write in the diary. Do not free Docker space, do not force anything, do not change what a skill forbids you to change. `

const openWave = (n) => agent(
  HOUSE + `Skill: .claude/skills/next-wave/SKILL.md. Open wave ${n}, of at most ${MAX_UNITS} units, with at most ${PER_CONTEXT} program(s) of one context at a time: `
  + `give "--per-context ${PER_CONTEXT}" to "tools/queue.py next" and to "tools/queue.py open". `
  + `First run "gh run list --branch main --limit 1": if main is not green, open nothing and say so. `
  + `A pull request waiting for review that no agent of this run opened is reviewed by you first, as the skill says (skill review-unit). `
  + `Return every unit that is labelled ready when you end (issue number and unit id): those you opened, those you released with "May go on", and those that were ready already; `
  + `whether main is green; and in "stop" why nothing could be opened, if so.`,
  { label: `next-wave ${n}`, phase: 'Open the wave', schema: WAVE, model: MODEL })

const implement = (u) => agent(
  HOUSE + `Skill: .claude/skills/implement-issue-2-java/SKILL.md, for issue ${u.number} (unit ${u.id}). `
  + `It makes you work in your own clone under .agents/${u.id}/: do not edit anything outside it. `
  + `If the skill tells you to stop, stop as it says (comment on the issue, label, push) and return outcome "stopped" with the reason: a stop is a result. `
  + `Return outcome "pull_request" with its number once it is open and its checks are green, and the duration and cost your metrics file reports.`,
  { label: `implement #${u.number} ${u.id}`, phase: 'Implement', schema: DONE, model: MODEL })

const review = (u) => agent(
  HOUSE + `Skill: .claude/skills/review-unit/SKILL.md, for issue ${u.number} (unit ${u.id}). `
  + `You did not write this unit: read it as a reviewer. If the skill says a change of the method is owed, describe it on the issue and in decision-log.md as the skill says, `
  + `do NOT make it, and return result "stop_method_change". Do not wait for the run of main after your merge: the loop checks main once, after the last review of the wave.`,
  { label: `review #${u.number} ${u.id}`, phase: 'Review', schema: VERDICT, model: MODEL })

const COST = { type: 'object', required: ['total_cost_usd', 'agents', 'complete'], properties: { total_cost_usd: { type: 'number' }, agents: { type: 'integer' }, complete: { type: 'boolean' } } }
// what the run has spent so far, measured from the transcripts of its agents (the agents cannot measure themselves)
const spent = (n) => agent(
  `Two steps, in this order. FIRST run this one command in the folder where you start and WAIT for its output; do not answer before you have read it. `
  + `python3 tools/run_metrics.py session-agents --json${A.startedAt ? ' --since ' + A.startedAt : ''} | python3 -c "import sys,json; d=json.load(sys.stdin); print(d['total_cost_usd'], len(d['agents']), d['complete'])"`
  + ` It prints three values: the total cost in USD, the number of agents, and True or False. THEN return exactly those three as total_cost_usd, agents, complete.`,
  { label: `cost after wave ${n}`, phase: 'Review', schema: COST, model: MODEL, effort: 'low' })

const MAIN = { type: 'object', required: ['green', 'run'], properties: { green: { type: 'boolean' }, run: { type: 'string' } } }
// main is checked once per wave, after the last merge: each merge used to wait twelve minutes for a run the next merge cancels
const mainGreen = (n) => agent(
  `Two steps, in this order. FIRST run "gh run list --branch main --limit 1 --json databaseId,status,conclusion,headSha"; if its status is not "completed", `
  + `run "gh run watch <databaseId> --exit-status" and wait for it to end, however long it takes (with several pull requests in the queue it can take half an hour: `
  + `if the command returns before the run has ended, run it again; never answer while the status is not "completed"), then run the first command again. `
  + `THEN return green (true only if conclusion is "success") and run (the databaseId and the first seven characters of headSha).`,
  { label: `main after wave ${n}`, phase: 'Review', schema: MAIN, model: MODEL, effort: 'low' })

const report = { waves: [], cost_usd: 0, stopped_because: '' }
const stoppedBefore = new Set()
let first = Array.isArray(A.units) && A.units.length ? A.units : null

for (let n = 1; n <= MAX_WAVES; n++) {
  let units
  if (first) {
    units = first.slice(0, MAX_UNITS); first = null
    if (A.units.length > MAX_UNITS) log(`${A.units.length - MAX_UNITS} of the units given are left out: the wave is capped at ${MAX_UNITS}`)
  } else {
    const w = await openWave(n)
    if (!w) { report.stopped_because = 'the agent that opens the wave did not answer'; break }
    report.cost_usd += w.cost_usd || 0
    if (!w.main_green) { report.stopped_because = 'main is not green'; break }
    if (!w.opened.length) { report.stopped_because = w.stop || 'nothing can be opened'; break }
    // the size asked for is a limit, not a wish: what is left out stays labelled ready and the next wave returns it
    units = w.opened.slice(0, MAX_UNITS)
    if (w.opened.length > MAX_UNITS) log(`${w.opened.length - MAX_UNITS} of the units returned are left out: the wave is capped at ${MAX_UNITS}`)
  }
  log(`wave ${n}: ${units.map(u => '#' + u.number + ' ' + u.id).join(', ')}`)

  // every unit is implemented at the same time; a barrier, because merges must then go one at a time in one order
  const done = await parallel(units.map(u => () => implement(u)))
  const wave = { n, units: [] }
  let halt = ''
  for (let i = 0; i < units.length; i++) {
    const u = units[i], d = done[i]
    const row = { number: u.number, id: u.id, implement: d ? d.outcome : 'no answer', summary: d ? d.summary : '' }
    report.cost_usd += (d && d.cost_usd) || 0
    if (!d || d.outcome === 'failed') { row.review = 'not reviewed'; wave.units.push(row); halt = halt || `#${u.number} ${u.id}: its agent failed`; continue }
    const v = await review(u)          // one at a time: each merge changes main for the next
    report.cost_usd += (v && v.cost_usd) || 0
    row.review = v ? v.result : 'no answer'; row.review_summary = v ? v.summary : ''; row.owed = v ? v.owed : ''
    wave.units.push(row)
    if (!v) { halt = halt || `#${u.number} ${u.id}: its review did not answer`; continue }
    if (v.result === 'stop_method_change') halt = halt || `#${u.number} ${u.id}: a change of the method is owed: ${v.owed}`
    if (v.result !== 'merged') {
      if (stoppedBefore.has(u.id)) halt = halt || `#${u.number} ${u.id} stopped twice`
      stoppedBefore.add(u.id)
    }
  }
  report.waves.push(wave)
  if (wave.units.some(r => r.review === 'merged')) {
    const g = await mainGreen(n)
    wave.main = g ? g.run + (g.green ? ' green' : ' NOT green') : 'not checked'
    if (!g || !g.green) halt = halt || `main is not green after wave ${n} (${wave.main})`
  }
  const c = await spent(n)
  // an answer with no agents counted is not a measure (seen in the first run: the agent answered before reading the output)
  if (c && c.agents > 0 && c.total_cost_usd > 0) { report.cost_usd = c.total_cost_usd; report.cost_complete = c.complete }
  else log('the cost of the run could not be measured after this wave: measure it afterwards with tools/run_metrics.py session-agents')
  log(`wave ${n}: ${wave.units.filter(r => r.review === 'merged').length} of ${units.length} merged; cost so far ${report.cost_usd.toFixed(2)} USD`)
  if (halt) { report.stopped_because = halt; break }
  if (n === MAX_WAVES) report.stopped_because = `${MAX_WAVES} wave(s) done, as asked`
}
return report
