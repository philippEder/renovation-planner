import { Component } from '@angular/core';

@Component({
  selector: 'app-home',
  template: `
    <section class="home">
      <h1>Renovation Planner</h1>
      <p>Plan floors, rooms, tasks, costs, and the renovation process in one place.</p>
    </section>
  `,
  styles: `
    .home h1 {
      margin: 0 0 0.5rem;
      font-size: 1.75rem;
    }
  `,
})
export class Home {}
