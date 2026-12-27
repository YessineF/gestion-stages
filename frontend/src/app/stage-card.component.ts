import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { Stage } from './models';

@Component({
  selector: 'app-stage-card',
  standalone: true,
  imports: [DatePipe],
  template: `
    <section class="card section-card mb-4">
      <div class="card-body p-4">
        <div class="d-flex flex-wrap justify-content-between align-items-start gap-3">
          <div>
            <p class="text-uppercase small fw-semibold text-secondary mb-1">Mon stage</p>
            <h2 class="h4 mb-2">{{ stage().sujet }}</h2>
            <p class="text-secondary mb-0">{{ stage().entreprise }}</p>
          </div>
          <span class="badge rounded-pill text-bg-primary px-3 py-2">{{ stage().statut }}</span>
        </div>
        <hr class="my-4">
        <div class="row g-3">
          <div class="col-12 col-sm-6">
            <div class="small text-secondary">Période</div>
            <div class="fw-medium">
              {{ stage().dateDebut | date:'dd/MM/yyyy' }} – {{ stage().dateFin | date:'dd/MM/yyyy' }}
            </div>
          </div>
          <div class="col-12 col-sm-6">
            <div class="small text-secondary">Encadrant</div>
            <div class="fw-medium">{{ stage().encadrant || 'Non affecté' }}</div>
          </div>
        </div>
      </div>
    </section>
  `,
})
export class StageCardComponent {
  readonly stage = input.required<Stage>();
}
