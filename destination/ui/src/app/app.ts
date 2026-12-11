import { Component } from '@angular/core';
import { TerminalComponent } from './terminal/terminal';

@Component({
  imports: [TerminalComponent],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {}
