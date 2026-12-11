// Walk the online application of the clean clone in headless Chrome and capture the terminal.
// Usage: node walk.js <base-url> <out-dir> <steps.json>
const fs = require('fs')
const path = require('path')
const puppeteer = require('puppeteer-core')

const [base, out, stepsFile] = process.argv.slice(2)
const steps = JSON.parse(fs.readFileSync(stepsFile, 'utf8'))
fs.mkdirSync(out, { recursive: true })

const sleep = (ms) => new Promise((r) => setTimeout(r, ms))

;(async () => {
  const browser = await puppeteer.launch({
    executablePath: '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
    headless: true,
    args: ['--no-first-run', '--no-default-browser-check'],
  })
  const page = await browser.newPage()
  await page.setViewport({ width: 900, height: 760, deviceScaleFactor: 2 })
  await page.goto(base, { waitUntil: 'networkidle0' })
  await page.waitForSelector('.terminal')
  await page.focus('.terminal')
  const screen = () => page.$eval('.screen', (e) => e.innerText)
  const idle = async () => {
    for (let i = 0; i < 100; i++) {
      const busy = await page.$eval('.oia', (e) => e.innerText.includes('X SYSTEM'))
      if (!busy) return
      await sleep(100)
    }
    throw new Error('terminal still busy')
  }
  const log = []
  for (const s of steps) {
    if (s.type !== undefined) await page.keyboard.type(s.type, { delay: 5 })
    if (s.key) {
      const keys = Array.isArray(s.key) ? s.key : [s.key]
      for (const k of keys) {
        if (k.includes('+')) {
          const [m, kk] = k.split('+')
          await page.keyboard.down(m); await page.keyboard.press(kk); await page.keyboard.up(m)
        } else await page.keyboard.press(k)
        await sleep(150)
        await idle()
      }
      await sleep(400)
    }
    if (s.wait) await sleep(s.wait)
    const text = await screen()
    log.push(`=== ${s.name || '-'}\n${text}`)
    if (s.shot) {
      const el = await page.$('.terminal')
      await el.screenshot({ path: path.join(out, s.shot + '.png') })
    }
  }
  fs.writeFileSync(path.join(out, 'walk.log'), log.join('\n'))
  await browser.close()
})().catch((e) => { console.error(e); process.exit(1) })
