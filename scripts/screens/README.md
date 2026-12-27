# The screens of section 4.1 of the paper ("Provare l'applicazione migrata")

`walk.js` drives a headless Google Chrome along the online application of a running destination stack and
captures the terminal after the steps that name a `shot`; `steps.json` is the walk used for the paper.

```bash
npm install puppeteer-core@24        # in a scratch folder: no browser is downloaded, Chrome must be installed
node walk.js http://127.0.0.1:8080/ out steps.json
```

Each step types text (`type`) and presses keys (`key`, Puppeteer names: `Enter`, `Tab`, `F3`, ...); after every step
the text of the screen is appended to `out/walk.log`. A field filled to its length moves the cursor to the next
one, as on a 3270, so `USER0001PASSWORD` fills both fields of the sign-on screen.

How the figures of the paper were made (2026-12-11, clean clone of the repository, Compose
project `carddemo-zen`, ui published on 18080 because 8080 was taken on that machine):

- `s03-account-before.png`: a first walk (sign-on, option 1, account `00000000001`) right after `up`, before any
  batch job;
- then the sample datasets were copied, `--job=DEFGDGB` and `--schedule=posting --odate=20220610` were run
  (commands in section 4.1);
- the other six images come from `steps.json`, run after the batch. The walk ends on the user list of the
  administrator.

The path of Chrome is the macOS one, in `walk.js`; change it on another system.

`steps.json` is kept as it was run. Its step `cc00b` is superfluous: after F3 from the main menu the sign-on screen
is already shown, so `CC00` goes into the user field and the program answers "User not found"; the next step
signs on as `ADMIN001` normally. Drop it when the walk is run again.
