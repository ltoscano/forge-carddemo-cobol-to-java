/*
 * The HTTP API of the online region (destination/online/api.yaml, issue online-gateway), the only thing the terminal
 * talks to. Reached under /api/, which nginx proxies to the online service (nginx.conf).
 */
import type { Aid, Send } from './model';

export interface KeyInput {
  aid: Aid;
  transactionId?: string;
  map?: string;
  fields: Record<string, string>;
}

export interface TaskEnd {
  kind: 'RETURN' | 'ABEND' | 'NOT_RECOGNIZED';
  nextTransactionId?: string;
  abendCode?: string;
  message?: string;
}

export interface TaskResult {
  terminalId: string;
  transactionId: string;
  programs: { program: string; installed: boolean }[];
  sends: Send[];
  end: TaskEnd;
}

async function answer<T>(r: Response): Promise<T> {
  if (!r.ok) {
    let detail = `${r.status} ${r.statusText}`;
    try {
      const p = await r.json();
      detail = p.detail ?? p.title ?? detail;
    } catch {
      // no problem details in the body
    }
    throw new Error(detail);
  }
  return (await r.json()) as T;
}

export class RegionClient {
  constructor(private readonly base = '/api') {}

  async openTerminal(): Promise<string> {
    const t = await answer<{ terminalId: string }>(await fetch(`${this.base}/terminals`, { method: 'POST' }));
    return t.terminalId;
  }

  async press(terminalId: string, input: KeyInput): Promise<TaskResult> {
    return answer<TaskResult>(await fetch(`${this.base}/terminals/${encodeURIComponent(terminalId)}/keys`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(input),
    }));
  }

  async closeTerminal(terminalId: string): Promise<void> {
    await fetch(`${this.base}/terminals/${encodeURIComponent(terminalId)}`, { method: 'DELETE', keepalive: true });
  }
}
