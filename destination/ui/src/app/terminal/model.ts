/*
 * The terminal: a 24x80 3270 screen buffer driven by the maps of the legacy and by what the online programs send.
 *
 * No Angular here: the same file runs in the browser (TerminalComponent) and in Node, under destination/ui/check.sh,
 * which judges it. Node runs it with type stripping, so only erasable TypeScript is used (no enum, no namespace, no
 * parameter properties).
 *
 * The maps come from data/screens.json (copied unchanged to public/screens.json): position, length, attributes and
 * initial text of every field (data step, BMS sources). A field's position is its attribute byte; its data starts one
 * column after it (screens.py, the drawing convention).
 *
 * What a send does to the screen follows decision PC2 of decision-log.md and the program contract
 * (destination/shared-core/.../program/Reply.java): the sends of a reply are applied in order; ERASE or MAPONLY clears
 * the screen; a field the program left at LOW-VALUES (all U+0000) is not sent, the screen keeps what it shows; with the
 * map written (no DATAONLY) a named field without data shows its initial text, as BMS sends the map's default data.
 * Attributes are the map's: tags set at run time are not in the contract (PC2).
 */

export const ROWS = 24;
export const COLS = 80;
export const SIZE = ROWS * COLS;
export const NUL = '\u0000';

export interface FieldDef {
  name: string | null;
  row: number;
  col: number;
  length: number;
  attributes: string[];
  input: boolean;
  color: string | null;
  highlight: string | null;
  initial: string | null;
  justify: string | null;
}

export interface MapDef {
  map: string;
  mapset: string;
  rows: number;
  cols: number;
  fields: FieldDef[];
}

export interface MapSend {
  type: 'map';
  mapset: string;
  map: string;
  fields: Record<string, string>;
  cursor?: string | null;
  options: string[];
}

export interface TextSend {
  type: 'text';
  text: string;
  options: string[];
}

export type Send = MapSend | TextSend;

export const AIDS = ['ENTER', 'CLEAR', 'PA1', 'PA2', 'PA3',
  'PF1', 'PF2', 'PF3', 'PF4', 'PF5', 'PF6', 'PF7', 'PF8', 'PF9', 'PF10', 'PF11', 'PF12',
  'PF13', 'PF14', 'PF15', 'PF16', 'PF17', 'PF18', 'PF19', 'PF20', 'PF21', 'PF22', 'PF23', 'PF24'] as const;

export type Aid = (typeof AIDS)[number];

/** What the terminal sends with a key (KeyInput of destination/online/api.yaml, without the transaction). */
export interface KeyRead {
  aid: Aid;
  map?: string;
  fields: Record<string, string>;
}

/** The attribute byte of a field on the screen, as the map wrote it. */
export interface Attribute {
  field: FieldDef;
  map: string;
  protected: boolean;
  numeric: boolean;
  bright: boolean;
  dark: boolean;
  mdt: boolean;
}

/** One position of the screen as it is shown. */
export interface Cell {
  ch: string;
  attribute: boolean;
  field: Attribute | null;
}

/** The maps of the inventory by name; a map name appears once in the legacy (checked). */
export function mapsFrom(inventory: { mapsets: { mapset: string; maps: Omit<MapDef, 'mapset'>[] }[] }): Map<string, MapDef> {
  const out = new Map<string, MapDef>();
  for (const ms of inventory.mapsets) {
    for (const m of ms.maps) {
      if (out.has(m.map)) {
        throw new Error(`map ${m.map} is defined twice`);
      }
      out.set(m.map, { ...m, mapset: ms.mapset });
    }
  }
  return out;
}

/** The address of a field's attribute byte, from its BMS position (row and column from 1). */
export function attributeAddress(f: FieldDef): number {
  return ((f.row - 1) * COLS + (f.col - 1)) % SIZE;
}

/** The address of the n-th character of a field's data (one after the attribute byte, wrapping at the end). */
export function dataAddress(f: FieldDef, n = 0): number {
  return (attributeAddress(f) + 1 + n) % SIZE;
}

function isLowValues(v: string | null | undefined): boolean {
  return v == null || [...v].every((c) => c === NUL);
}

/** Placeholders for the fields of a map drawn without data: the convention of data/screens/<MAP>.txt. */
export interface Placeholders {
  input: string;
  output: string;
}

export class Screen {
  /** The character at each position; NUL where nothing was written. */
  readonly chars: string[] = new Array<string>(SIZE).fill(NUL);
  /** The attribute byte at each position, or null. */
  readonly attributes: (Attribute | null)[] = new Array<Attribute | null>(SIZE).fill(null);
  cursor = 0;
  /** The map shown (the last map sent), null on a clear screen or after a SEND TEXT. */
  map: string | null = null;
  /** The options of the last send applied, and whether it sounded the alarm. */
  lastOptions: string[] = [];
  alarm = false;
  keyboardLocked = false;
  /** Sends applied since the last key. */
  sendCount = 0;

  readonly maps: Map<string, MapDef>;

  constructor(maps: Map<string, MapDef>) {
    this.maps = maps;
  }

  clear(): void {
    this.chars.fill(NUL);
    this.attributes.fill(null);
    this.cursor = 0;
    this.map = null;
  }

  /** Whether the screen has fields (a map was written) or is unformatted. */
  formatted(): boolean {
    return this.attributes.some((a) => a !== null);
  }

  /** The attribute that governs a position: the nearest attribute byte before it, wrapping; null if unformatted. */
  governing(addr: number): Attribute | null {
    for (let i = 0; i < SIZE; i++) {
      const a = (addr - i + SIZE) % SIZE;
      if (this.attributes[a]) {
        return this.attributes[a];
      }
    }
    return null;
  }

  /** The data positions of the field whose attribute byte is at {@code addr}: up to the next attribute byte. */
  extent(addr: number): number[] {
    const out: number[] = [];
    for (let i = 1; i < SIZE; i++) {
      const p = (addr + i) % SIZE;
      if (this.attributes[p]) {
        break;
      }
      out.push(p);
    }
    return out;
  }

  /** Where the attribute byte of a named field of the map shown is, or -1. */
  fieldAddress(name: string): number {
    for (let a = 0; a < SIZE; a++) {
      const at = this.attributes[a];
      if (at && at.field.name === name) {
        return a;
      }
    }
    return -1;
  }

  /** The data of a named field as stored (NUL kept), over the length of the map field. */
  fieldData(name: string): string | null {
    const a = this.fieldAddress(name);
    if (a < 0) {
      return null;
    }
    const f = this.attributes[a]!.field;
    let s = '';
    for (let i = 0; i < f.length; i++) {
      s += this.chars[dataAddress(f, i)];
    }
    return s;
  }

  /** What a named field shows: its data with NUL shown as a blank. */
  fieldShown(name: string): string | null {
    const d = this.fieldData(name);
    return d === null ? null : d.replaceAll(NUL, ' ');
  }

  // ---------------------------------------------------------------------------------------------------------------
  // What the host writes

  /** A reply of the region: its sends in order. */
  applyAll(sends: Send[]): void {
    for (const s of sends) {
      this.apply(s);
    }
  }

  apply(send: Send): void {
    const options = new Set(send.options ?? []);
    if (send.type === 'text') {
      this.applyText(send);
    } else {
      this.applyMap(send, options);
    }
    this.lastOptions = [...options];
    this.alarm = options.has('ALARM');
    if (options.has('FREEKB')) {
      this.keyboardLocked = false;
    }
    this.sendCount++;
  }

  /** SEND TEXT: the text from the top left of a cleared, unformatted screen (PC2: any send but a map clears). */
  private applyText(send: TextSend): void {
    this.clear();
    const t = send.text ?? '';
    for (let i = 0; i < t.length && i < SIZE; i++) {
      this.chars[i] = t[i];
    }
  }

  private applyMap(send: MapSend, options: Set<string>): void {
    const def = this.maps.get(send.map);
    if (!def) {
      throw new Error(`map ${send.map} is not in the inventory of the screens`);
    }
    const dataOnly = options.has('DATAONLY');
    const mapOnly = options.has('MAPONLY');
    if (options.has('ERASE') || mapOnly) {
      this.clear();
    } else if (options.has('ERASEAUP')) {
      this.eraseUnprotected();
    }
    let ic = -1;
    for (const f of def.fields) {
      const value = f.name && !mapOnly ? send.fields?.[f.name] : undefined;
      if (!dataOnly) {
        this.writeAttribute(def, f);
        if (f.attributes.includes('IC')) {
          ic = dataAddress(f);
        }
      }
      if (!isLowValues(value)) {
        this.write(f, value!, true);
      } else if (!dataOnly && f.initial != null) {
        this.write(f, f.initial, false);
      }
    }
    this.map = send.map;
    const named = send.cursor ? def.fields.find((f) => f.name === send.cursor) : undefined;
    if (named) {
      this.cursor = dataAddress(named);
    } else if (ic >= 0) {
      this.cursor = ic;
    }
  }

  private writeAttribute(def: MapDef, f: FieldDef): void {
    const a = attributeAddress(f);
    const at = f.attributes;
    this.attributes[a] = {
      field: f,
      map: def.map,
      // BMS: a field is unprotected only if ATTRB says UNPROT; without ASKIP, PROT or UNPROT it is ASKIP (the default
      // of DFHMDF). data/screens.json marks such a named field as input (30 fields, e.g. CACTVWA ACURBAL,
      // COACTVW.bms:159): the drawings draw it so, the terminal protects it.
      protected: !at.includes('UNPROT'),
      numeric: at.includes('NUM'),
      bright: at.includes('BRT'),
      dark: at.includes('DRK'),
      mdt: at.includes('FSET'),
    };
  }

  /**
   * Data written into a field: over its length; a shorter value leaves the rest as NUL when padded. A field longer
   * than the room before the next field runs under that field's attribute byte: the character is kept in the buffer
   * but never shown (CCRDSLA and CCRDUPA: ERRMSG, 80 long at row 23 column 1, ends on the attribute byte of FKEYS).
   */
  private write(f: FieldDef, value: string, pad: boolean): void {
    const n = pad ? f.length : Math.min(value.length, f.length);
    for (let i = 0; i < n; i++) {
      this.chars[dataAddress(f, i)] = i < value.length ? value[i] : NUL;
    }
  }

  private eraseUnprotected(): void {
    for (let a = 0; a < SIZE; a++) {
      const at = this.attributes[a];
      if (at && !at.protected) {
        for (const p of this.extent(a)) {
          this.chars[p] = NUL;
        }
        at.mdt = false;
      }
    }
  }

  /** The map painted with no data: for a drawing, named fields show their placeholders. */
  paint(map: string, placeholders?: Placeholders): void {
    this.apply({ type: 'map', mapset: '', map, fields: {}, options: ['ERASE'] });
    this.sendCount = 0;
    if (!placeholders) {
      return;
    }
    const def = this.maps.get(map)!;
    for (const f of def.fields) {
      if (f.name) {
        const fill = f.input ? placeholders.input : placeholders.output;
        const init = (f.initial ?? '').slice(0, f.length);
        this.write(f, init.padEnd(f.length, fill), false);
      }
    }
  }

  /**
   * The screen as 24 lines of 80 characters, NUL as a blank. As a 3270 shows it, an attribute byte is a blank and a
   * dark field shows blanks. In the convention of the drawings ({@code drawing}), attribute bytes are not drawn: a
   * position shows the last character written there, and a dark field shows its characters.
   */
  lines(drawing = false): string[] {
    const out: string[] = [];
    for (let r = 0; r < ROWS; r++) {
      let s = '';
      for (let c = 0; c < COLS; c++) {
        const p = r * COLS + c;
        s += drawing ? (this.chars[p] === NUL ? ' ' : this.chars[p]) : this.cell(p).ch;
      }
      out.push(s);
    }
    return out;
  }

  cell(p: number, hideDark = true): Cell {
    const at = this.attributes[p];
    if (at) {
      return { ch: ' ', attribute: true, field: at };
    }
    const g = this.governing(p);
    const ch = this.chars[p];
    const shown = ch === NUL || (hideDark && g?.dark) ? ' ' : ch;
    return { ch: shown, attribute: false, field: g };
  }

  // ---------------------------------------------------------------------------------------------------------------
  // What the operator does

  /** Whether the operator may type at a position (not an attribute byte, not a protected field). */
  writable(p: number): boolean {
    if (this.attributes[p]) {
      return false;
    }
    const g = this.governing(p);
    return g === null || !g.protected;
  }

  /** A character typed at the cursor: refused on a protected position, or not numeric in a NUM field. */
  type(ch: string): boolean {
    const p = this.cursor;
    if (this.keyboardLocked || !this.writable(p)) {
      return false;
    }
    const g = this.governing(p);
    if (g?.numeric && !/[0-9.\-]/.test(ch)) {
      return false;
    }
    this.chars[p] = ch;
    if (g) {
      g.mdt = true;
    }
    const next = (p + 1) % SIZE;
    this.cursor = this.attributes[next] ? this.nextField(next) : next;
    return true;
  }

  /** Delete the character at the cursor, shifting the rest of the field left. */
  deleteChar(): void {
    const p = this.cursor;
    if (this.keyboardLocked || !this.writable(p)) {
      return;
    }
    const g = this.governing(p);
    const positions = g ? this.extent(this.attributeOf(p)) : [...Array(SIZE).keys()];
    const i = positions.indexOf(p);
    for (let k = i; k < positions.length - 1; k++) {
      this.chars[positions[k]] = this.chars[positions[k + 1]];
    }
    this.chars[positions[positions.length - 1]] = NUL;
    if (g) {
      g.mdt = true;
    }
  }

  backspace(): void {
    const prev = (this.cursor - 1 + SIZE) % SIZE;
    if (this.writable(prev)) {
      this.cursor = prev;
      this.deleteChar();
    }
  }

  /** Erase from the cursor to the end of the field (ERASE EOF). */
  eraseEof(): void {
    const p = this.cursor;
    if (this.keyboardLocked || !this.writable(p)) {
      return;
    }
    const g = this.governing(p);
    const positions = g ? this.extent(this.attributeOf(p)) : [...Array(SIZE).keys()];
    for (const q of positions.slice(positions.indexOf(p))) {
      this.chars[q] = NUL;
    }
    if (g) {
      g.mdt = true;
    }
  }

  private attributeOf(p: number): number {
    for (let i = 0; i < SIZE; i++) {
      const a = (p - i + SIZE) % SIZE;
      if (this.attributes[a]) {
        return a;
      }
    }
    return -1;
  }

  /** The first data position of the next unprotected field after a position (TAB); the position itself if none. */
  nextField(from: number): number {
    for (let i = 1; i <= SIZE; i++) {
      const a = (from + i) % SIZE;
      const at = this.attributes[a];
      if (at && !at.protected && !this.attributes[(a + 1) % SIZE]) {
        return (a + 1) % SIZE;
      }
    }
    return from;
  }

  /** BACKTAB: the start of the current unprotected field if the cursor is inside it, else of the previous one. */
  previousField(from: number): number {
    for (let i = 1; i <= SIZE; i++) {
      const a = (from - i + SIZE) % SIZE;
      const at = this.attributes[a];
      if (at && !at.protected && (a + 1) % SIZE !== from && !this.attributes[(a + 1) % SIZE]) {
        return (a + 1) % SIZE;
      }
    }
    return from;
  }

  home(): void {
    this.cursor = this.nextField(SIZE - 1);
  }

  moveCursor(delta: number): void {
    this.cursor = (this.cursor + delta + SIZE) % SIZE;
  }

  /** The value of a named field set as if typed (a scenario's given screen and typed fields): NUL kept, tag on. */
  setField(name: string, value: string): void {
    const a = this.fieldAddress(name);
    if (a < 0) {
      throw new Error(`field ${name} is not on the screen (map ${this.map})`);
    }
    const at = this.attributes[a]!;
    for (let i = 0; i < at.field.length; i++) {
      this.chars[dataAddress(at.field, i)] = i < value.length ? value[i] : NUL;
    }
    at.mdt = true;
  }

  /**
   * An attention key. CLEAR clears the screen and, like PA1-PA3, sends no field (a short read). Any other key sends
   * the fields whose modified-data tag is on (typed, or FSET in the map), by name, with the NUL characters removed as
   * the terminal does not transmit them, over the length of the map field. A field tagged but left empty sends no
   * data: the program receives it as LOW-VALUES with length zero, as for a field not sent (SymbolicMap.receive in
   * the shared core). The keyboard locks until the reply.
   */
  read(aid: Aid): KeyRead {
    const map = this.map ?? undefined;
    const fields: Record<string, string> = {};
    if (aid === 'CLEAR') {
      this.clear();
    } else if (!aid.startsWith('PA')) {
      for (let a = 0; a < SIZE; a++) {
        const at = this.attributes[a];
        if (at && at.mdt && at.field.name) {
          const data = this.extent(a).map((p) => this.chars[p]).join('').replaceAll(NUL, '');
          if (data) {
            fields[at.field.name] = data.slice(0, at.field.length);
          }
        }
      }
    }
    this.keyboardLocked = true;
    this.sendCount = 0;
    return aid === 'CLEAR' ? { aid, fields } : { aid, map, fields };
  }

  /**
   * The transaction typed when the terminal has none to run next: on a clear screen the first word typed; on a map,
   * the first word of the first field sent (CICS takes the transaction from the start of the data received).
   */
  typedTransaction(read: KeyRead): string | null {
    let text: string;
    if (!this.formatted()) {
      text = this.chars.join('').replaceAll(NUL, ' ');
    } else {
      text = Object.values(read.fields)[0] ?? '';
    }
    const word = text.trim().split(/\s+/)[0] ?? '';
    return word ? word.slice(0, 4) : null;
  }

  /** A message of the region (abend, unknown transaction): shown on a clear screen. */
  message(text: string): void {
    this.clear();
    for (let i = 0; i < text.length && i < SIZE; i++) {
      this.chars[i] = text[i];
    }
    this.keyboardLocked = false;
  }
}
