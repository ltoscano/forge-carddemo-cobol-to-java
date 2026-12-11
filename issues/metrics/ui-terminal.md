# ui-terminal (issue #63): note of the work

- **Built**: the terminal in `destination/ui`. The screen buffer `src/app/terminal/model.ts` has no Angular in it; the
  Angular component draws it and handles the keyboard; a client talks to the region API. Also the check
  `destination/ui/check.sh`: a byte-for-byte copy of `data/screens.json`, then (a) 21 maps against their drawings,
  (b) the replies of the translated programs against the screens their scenarios state, (c) 10 rules on constructed
  replies, with a negative proof for (a) and (b).
- **Replies for (b)**: each scenario runs through the parity harness, via `check/ReplyDump.java`, compiled at check
  time in the harness package. No protected file changes.
- **Compared at hand-over**: COSGN00C 9 and COMEN01C 6 scenarios, all as stated. COUSR00C's 31 are not compared: the
  program is not translated (issue #20).
- **Mutations of the terminal, each caught by the check**: LOW-VALUES written, ERASE ignored, initial text not
  written, cursor ignored, alarm ignored, data on the attribute byte, sends reversed, tag ignored on read, protection
  ignored. 9 of 9.
- **Run by hand once**: the full Compose stack on a spare port (an override file outside the repository, because
  8080 was taken on the host). In a browser: CC00, sign on, menu, invalid option, PF3, PF3. As expected.
- **Not measured**: the time of each check part on its own. The acceptance run gives the total only.
