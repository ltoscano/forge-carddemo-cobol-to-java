import { Component, ElementRef, OnDestroy, OnInit, computed, signal, viewChild } from '@angular/core';
import { AIDS, Aid, COLS, ROWS, Screen, mapsFrom } from './model';
import { RegionClient, TaskResult } from './region';

/** One position of the screen as drawn. */
interface CellView {
  p: number;
  ch: string;
  classes: string;
}

/**
 * The terminal on the screen: the 3270 buffer of model.ts drawn as 24 rows of 80 characters, the keyboard of a 3270
 * (ENTER, CLEAR, PF1-PF24, PA1-PA3, TAB, BACKTAB, ERASE EOF, RESET) and the status line. Each attention key runs one
 * task of the online region (region.ts) and applies its sends in order.
 *
 * Keys: Enter = ENTER; Escape = CLEAR; F1-F12 = PF1-PF12, Shift+F1-F12 = PF13-PF24; Alt+1/2/3 = PA1/PA2/PA3;
 * Tab / Shift+Tab = TAB / BACKTAB; End = ERASE EOF; Ctrl+R = RESET; arrows, Home, Backspace, Delete.
 */
@Component({
  selector: 'app-terminal',
  templateUrl: './terminal.html',
  styleUrl: './terminal.css',
})
export class TerminalComponent implements OnInit, OnDestroy {
  protected readonly aids = AIDS;
  protected readonly version = signal(0);
  protected readonly busy = signal(false);
  protected readonly status = signal('');
  protected readonly next = signal<string | null>(null);
  protected readonly ready = signal(false);
  private readonly display = viewChild<ElementRef<HTMLElement>>('display');
  private readonly region = new RegionClient();
  private screen: Screen | null = null;
  private terminalId: string | null = null;

  protected readonly rows = computed<CellView[][]>(() => {
    this.version();
    const s = this.screen;
    if (!s) {
      return [];
    }
    const out: CellView[][] = [];
    for (let r = 0; r < ROWS; r++) {
      const row: CellView[] = [];
      for (let c = 0; c < COLS; c++) {
        const p = r * COLS + c;
        const cell = s.cell(p);
        row.push({ p, ch: cell.ch, classes: this.classes(cell.field, p === s.cursor) });
      }
      out.push(row);
    }
    return out;
  });

  protected readonly position = computed(() => {
    this.version();
    const c = this.screen?.cursor ?? 0;
    return `${String(Math.floor(c / COLS) + 1).padStart(2, '0')}/${String((c % COLS) + 1).padStart(3, '0')}`;
  });

  protected readonly alarm = computed(() => {
    this.version();
    return this.screen?.alarm ?? false;
  });

  async ngOnInit(): Promise<void> {
    try {
      const inventory = await (await fetch('screens.json')).json();
      this.screen = new Screen(mapsFrom(inventory));
      this.terminalId = await this.region.openTerminal();
      this.ready.set(true);
      this.status.set('Clear screen: type a transaction (CC00 signs on) and press ENTER.');
    } catch (e) {
      this.status.set('The terminal could not start: ' + (e as Error).message);
    }
    this.refresh();
    this.display()?.nativeElement.focus();
  }

  ngOnDestroy(): void {
    if (this.terminalId) {
      void this.region.closeTerminal(this.terminalId);
    }
  }

  private refresh(): void {
    this.version.update((v) => v + 1);
  }

  private classes(field: { field: { color: string | null; highlight: string | null }; protected: boolean; bright: boolean } | null,
    cursor: boolean): string {
    const out: string[] = [];
    if (field) {
      out.push('c-' + this.colour(field));
      if (field.bright) {
        out.push('bright');
      }
      const h = field.field.highlight;
      if (h === 'UNDERLINE' || h === 'REVERSE' || h === 'BLINK') {
        out.push(h.toLowerCase());
      }
    } else {
      out.push('c-green');
    }
    if (cursor) {
      out.push('cursor');
    }
    return out.join(' ');
  }

  /** The colour of a field: the map's; without one (or DEFAULT), the base colours of a 3270 by protection and intensity. */
  private colour(f: { field: { color: string | null }; protected: boolean; bright: boolean }): string {
    const c = f.field.color;
    if (c && c !== 'DEFAULT') {
      return c === 'NEUTRAL' ? 'white' : c.toLowerCase();
    }
    if (f.protected) {
      return f.bright ? 'white' : 'blue';
    }
    return f.bright ? 'red' : 'green';
  }

  protected cursorAt(p: number): void {
    if (this.screen) {
      this.screen.cursor = p;
      this.refresh();
    }
  }

  protected keydown(e: KeyboardEvent): void {
    const s = this.screen;
    if (!s || !this.ready()) {
      return;
    }
    const aid = this.aidOf(e);
    if (aid) {
      e.preventDefault();
      void this.press(aid);
      return;
    }
    let handled = true;
    switch (e.key) {
      case 'Tab':
        s.cursor = e.shiftKey ? s.previousField(s.cursor) : s.nextField(s.cursor);
        break;
      case 'ArrowLeft':
        s.moveCursor(-1);
        break;
      case 'ArrowRight':
        s.moveCursor(1);
        break;
      case 'ArrowUp':
        s.moveCursor(-COLS);
        break;
      case 'ArrowDown':
        s.moveCursor(COLS);
        break;
      case 'Home':
        s.home();
        break;
      case 'Backspace':
        s.backspace();
        break;
      case 'Delete':
        s.deleteChar();
        break;
      case 'End':
        s.eraseEof();
        break;
      default:
        if (e.ctrlKey && e.key.toLowerCase() === 'r') {
          this.reset();
        } else if (e.key.length === 1 && !e.ctrlKey && !e.metaKey && !e.altKey) {
          s.type(e.key);
        } else {
          handled = false;
        }
    }
    if (handled) {
      e.preventDefault();
      this.refresh();
    }
  }

  private aidOf(e: KeyboardEvent): Aid | null {
    if (e.key === 'Enter') {
      return 'ENTER';
    }
    if (e.key === 'Escape') {
      return 'CLEAR';
    }
    const f = /^F(\d{1,2})$/.exec(e.key);
    if (f && +f[1] >= 1 && +f[1] <= 12) {
      return `PF${+f[1] + (e.shiftKey ? 12 : 0)}` as Aid;
    }
    if (e.altKey && ['1', '2', '3'].includes(e.key)) {
      return `PA${e.key}` as Aid;
    }
    return null;
  }

  /** RESET: unlocks the keyboard. */
  protected reset(): void {
    if (this.screen && !this.busy()) {
      this.screen.keyboardLocked = false;
      this.refresh();
    }
  }

  /** An attention key: one task of the region, its sends applied in order. */
  protected async press(aid: Aid): Promise<void> {
    const s = this.screen;
    if (!s || !this.terminalId || this.busy()) {
      return;
    }
    let transactionId: string | undefined;
    const read = s.read(aid);
    if (!this.next()) {
      transactionId = s.typedTransaction(read) ?? undefined;
      if (!transactionId) {
        s.keyboardLocked = false;   // nothing to run: CICS starts no task
        this.refresh();
        return;
      }
    }
    this.busy.set(true);
    this.status.set('');
    this.refresh();
    let result: TaskResult | null = null;
    try {
      result = await this.region.press(this.terminalId, { ...read, ...(transactionId ? { transactionId } : {}) });
    } catch (e) {
      this.status.set('The region did not answer: ' + (e as Error).message);
    }
    if (result) {
      try {
        s.applyAll(result.sends);
      } catch (e) {
        this.status.set('A send could not be shown: ' + (e as Error).message);
      }
      if (result.end.kind === 'RETURN') {
        this.next.set(result.end.nextTransactionId ?? null);
      } else {
        this.next.set(null);
        s.message(result.end.message ?? result.end.kind);
      }
    }
    // the keyboard is freed when the task ends (decision of ui-terminal, not verified on a real CICS)
    s.keyboardLocked = false;
    this.busy.set(false);
    this.refresh();
    this.display()?.nativeElement.focus();
  }
}
