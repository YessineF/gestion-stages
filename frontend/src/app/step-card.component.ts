import { Component, EventEmitter, Input, OnChanges, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AvancementRequest, Etape } from './models';

@Component({
  selector: 'app-step-card',
  standalone: true,
  imports: [FormsModule],
  template: `
    <article class="step-card p-3 p-md-4">
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <h3 class="h6 mb-0">{{ etape.titre }}</h3>
        <span class="badge rounded-pill"
          [class.text-bg-success]="etape.statut === 'VALIDEE'"
          [class.text-bg-info]="etape.statut === 'DECLAREE'"
          [class.text-bg-secondary]="etape.statut === 'A_FAIRE'">
          {{ statutLabel }}
        </span>
      </div>
      <div class="progress mb-3" role="progressbar"
        [attr.aria-valuenow]="etape.avancement" aria-valuemin="0" aria-valuemax="100"
        [attr.aria-label]="'Avancement de ' + etape.titre">
        <div class="progress-bar" [style.width.%]="etape.avancement">
          {{ etape.avancement }} %
        </div>
      </div>
      @if (etape.statut === 'VALIDEE') {
        <p class="mb-0 text-secondary">
          {{ etape.travaux || 'Étape validée. Elle ne peut plus être modifiée.' }}
        </p>
      } @else {
        <form (ngSubmit)="submit()" #stepForm="ngForm">
          <div class="row g-3">
            <div class="col-12 col-md-3">
              <label class="form-label" [for]="'progress-' + etape.id">Avancement (%)</label>
              <input class="form-control" [id]="'progress-' + etape.id" type="number"
                name="avancement" min="0" max="100" step="1" required
                [(ngModel)]="avancement">
            </div>
            <div class="col-12 col-md-9">
              <label class="form-label" [for]="'work-' + etape.id">Travaux réalisés</label>
              <textarea class="form-control" [id]="'work-' + etape.id" name="travaux"
                rows="2" maxlength="2000" [(ngModel)]="travaux"
                placeholder="Décrivez brièvement les travaux réalisés"></textarea>
              <div class="form-text text-end">{{ travaux.length }}/2000</div>
            </div>
          </div>
          <div class="d-flex justify-content-end mt-3">
            <button class="btn btn-primary" type="submit"
              [disabled]="stepForm.invalid || saving">
              @if (saving) {
                <span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
                Enregistrement…
              } @else {
                Déclarer l'avancement
              }
            </button>
          </div>
        </form>
      }
    </article>
  `,
})
export class StepCardComponent implements OnChanges {
  @Input({ required: true }) etape!: Etape;
  @Input() saving = false;
  @Output() readonly save = new EventEmitter<AvancementRequest>();

  avancement = 0;
  travaux = '';

  get statutLabel(): string {
    switch (this.etape.statut) {
      case 'VALIDEE':
        return 'Validée';
      case 'DECLAREE':
        return 'Déclarée';
      default:
        return 'À faire';
    }
  }

  ngOnChanges(): void {
    this.avancement = this.etape.avancement;
    this.travaux = this.etape.travaux ?? '';
  }

  submit(): void {
    this.save.emit({ avancement: Number(this.avancement), travaux: this.travaux });
  }
}
