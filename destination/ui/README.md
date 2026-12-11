# The terminal of CardDemo

A 3270 terminal in the browser for the online programs of the destination (issue `ui-terminal`, decision I6 of
`decision-log.md`). It talks only to the HTTP API of the online region (`destination/online/api.yaml`), under
`/api/`, which nginx proxies to the `online` service (`nginx.conf`).

- `src/app/terminal/model.ts`: the screen buffer, with no Angular in it. It paints the maps of
  `public/screens.json`, which is an unchanged copy of `data/screens.json`: position, length, attributes and
  initial text of every field. It applies the sends of a reply in order (decision PC2), handles typing (protected,
  numeric and dark fields, the modified-data tag) and reads the fields an attention key sends.
- `src/app/terminal/terminal.ts`: draws the buffer and handles the keyboard. Enter = ENTER, Escape = CLEAR,
  F1-F12 = PF1-PF12, Shift+F1-F12 = PF13-PF24, Alt+1/2/3 = PA1/PA2/PA3, Tab and Shift+Tab, End = ERASE EOF,
  Ctrl+R = RESET; there is also a button for every key. On a clear screen, type a transaction (`CC00` signs on)
  and press ENTER.
- `src/app/terminal/region.ts`: the client of the region API.

Run it with the rest of the destination: `docker compose up -d --wait` in `destination/`, then open
http://localhost:8080/.

## The check

`./check.sh` (needs only Docker) builds the image, then judges `model.ts`:

1. `public/screens.json` is byte for byte `data/screens.json`. When the inventory changes, copy it again; never
   edit the copy.
2. (a) Each of the 21 maps, drawn with no data in the convention of the drawings, matches
   `data/screens/<MAP>.txt`.
3. (b) For each scenario of COSGN00C, COMEN01C and COUSR00C that states a screen, the terminal applies the sends of
   the translated program and must show what the scenario states. The sends come from running the scenario
   through the parity harness (`check/ReplyDump.java`). A program that is not translated yet is listed as not
   compared.
4. (c) The rules of a send and of a key, on constructed replies.

Parts (a) and (b) each carry a negative proof.
