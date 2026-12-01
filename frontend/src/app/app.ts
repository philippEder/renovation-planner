import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HealthService } from './health.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private readonly healthService = inject(HealthService);

  protected readonly status = signal<'loading' | 'UP' | 'DOWN'>('loading');

  constructor() {
    this.healthService.getHealth().subscribe({
      next: (response) => this.status.set(response.status === 'UP' ? 'UP' : 'DOWN'),
      error: () => this.status.set('DOWN'),
    });
  }
}
