import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import {
  Action, BackwardResult, Machine, ProductContext, ProductionState,
  ProductTemplateRow, ValueAggregated,
} from './models';

type Tab = 'forward' | 'cep' | 'backward' | 'templates';

interface Reading {
  machineId: number;
  paramName: string;
  value: number;
  zona: number;
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="app">
      <header class="app-header">
        <div>
          <h1>SBNZ — Automatizovana proizvodnja kesa i džakova</h1>
          <div class="sub">Lekso-Plast · Drools 7.74 + Spring Boot 3 + Angular 17</div>
        </div>
        <div class="btn-group">
          <button class="btn secondary" (click)="refresh()">Osveži</button>
          <button class="btn danger" (click)="reset()">Reset session</button>
        </div>
      </header>

      <div class="kpi" *ngIf="state">
        <div class="card"><div class="lbl">Aktivni kontekst</div>
          <div class="val">{{ state.activeContext?.name || '—' }}</div></div>
        <div class="card"><div class="lbl">Mašina ukupno</div>
          <div class="val">{{ state.machines.length }}</div></div>
        <div class="card"><div class="lbl">Pseudo-clock</div>
          <div class="val">{{ state.now | date:'HH:mm:ss' }}</div></div>
        <div class="card"><div class="lbl">Akcije u memoriji</div>
          <div class="val">{{ state.actions.length }}</div></div>
      </div>

      <nav class="tabs">
        <button [class.active]="tab==='forward'" (click)="tab='forward'">Forward chaining</button>
        <button [class.active]="tab==='cep'" (click)="tab='cep'">CEP — škart trend</button>
        <button [class.active]="tab==='backward'" (click)="tab='backward'">Backward chaining</button>
        <button [class.active]="tab==='templates'" (click)="tab='templates'">Templejti</button>
      </nav>

      <!-- ============ FORWARD ============ -->
      <ng-container *ngIf="tab==='forward'">
        <div class="panel">
          <h2>Aktiviraj kontekst proizvodnje</h2>
          <div class="desc">
            Konteksti definišu pragove (min/max temperatura, debljina, vibracije, %škart…).
            Pravila u bazi znanja pristupaju ovim parametrima kroz <code>C[K](param)</code>.
          </div>
          <div class="btn-group">
            <button *ngFor="let p of presets" class="btn"
              [class.secondary]="state?.activeContext?.name !== p"
              (click)="activate(p)">{{ p }}</button>
          </div>
        </div>

        <div class="panel">
          <h2>Senzorsko očitavanje</h2>
          <div class="desc">
            Ubaci senzorsko očitavanje. Drools forward chaining odmah pali odgovarajuća
            pravila (kvalitet, sirovine, održavanje, lančana reakcija).
          </div>
          <div class="row">
            <div class="col">
              <div class="field"><label>Mašina</label>
                <select [(ngModel)]="reading.machineId">
                  <option *ngFor="let m of state?.machines" [ngValue]="m.id">
                    #{{ m.id }} — {{ m.name }}</option>
                </select>
              </div>
              <div class="field"><label>Parametar</label>
                <select [(ngModel)]="reading.paramName">
                  <option value="temp_extruder_zona">Temperatura ekstrudera (°C)</option>
                  <option value="debljina_folije">Debljina folije (μm)</option>
                  <option value="nivo_granulat">Nivo granulata (%)</option>
                  <option value="vibracije">Vibracije (mm/s)</option>
                  <option value="temp_zavarivanja">Temperatura zavarivanja (°C)</option>
                </select>
              </div>
              <div class="field"><label>Zona (samo za ekstruder)</label>
                <input type="number" [(ngModel)]="reading.zona"></div>
              <div class="field"><label>Vrednost</label>
                <input type="number" [(ngModel)]="reading.value" step="0.1"></div>
              <button class="btn" (click)="sendReading()">Pošalji očitavanje</button>
            </div>

            <div class="col">
              <div class="field"><label>Defekt (BAD_SEAL pali stop pravilo)</label>
                <select [(ngModel)]="defectType">
                  <option value="BAD_SEAL">BAD_SEAL</option>
                  <option value="BAD_THICKNESS">BAD_THICKNESS</option>
                  <option value="BAD_DIMENSION">BAD_DIMENSION</option>
                  <option value="BAD_COLOR">BAD_COLOR</option>
                </select>
              </div>
              <div class="field"><label>Mašina za defekt</label>
                <select [(ngModel)]="defectMachineId">
                  <option *ngFor="let m of state?.machines" [ngValue]="m.id">
                    #{{ m.id }} — {{ m.name }}</option>
                </select>
              </div>
              <button class="btn warning" (click)="sendDefect()">Prijavi defekt</button>
            </div>
          </div>
        </div>

        <div class="panel">
          <h2>Predefinisani scenariji</h2>
          <div class="desc">
            Brzi demo lančane reakcije i kombinovanih pravila iz baze znanja.
          </div>
          <div class="btn-group">
            <button class="btn info" (click)="scenarioGranulatChain()">
              Lančana reakcija (granulat → stop linije)
            </button>
            <button class="btn warning" (click)="scenarioCriticalFailure()">
              Critical failure (visoka temp + vibracije)
            </button>
            <button class="btn" (click)="scenarioOverheating()">
              Pregrejani ekstruder
            </button>
          </div>
        </div>
      </ng-container>

      <!-- ============ CEP ============ -->
      <ng-container *ngIf="tab==='cep'">
        <div class="panel">
          <h2>CEP — agregacija škarta i rastući trend</h2>
          <div class="desc">
            CEP pravila (stream mode) agregiraju defekte i proizvedene komade na nivou 5min,
            i kada se 3 uzastopna 5min agregata nađu iznad praga, pali se SkartTrendRising
            sa preporukom servisa.
          </div>
          <div class="row">
            <div class="col">
              <div class="field"><label>Mašina</label>
                <select [(ngModel)]="cepMachineId">
                  <option *ngFor="let m of state?.machines || []"
                    [ngValue]="m.id">#{{ m.id }} — {{ m.name }}</option>
                </select>
              </div>
              <div class="field"><label>Defekata u rundi</label>
                <input type="number" [(ngModel)]="cepDefects"></div>
              <div class="field"><label>Proizvedeno u rundi</label>
                <input type="number" [(ngModel)]="cepProduction"></div>
              <div class="field"><label>Broj rundi (preporuka 3 za trend)</label>
                <input type="number" [(ngModel)]="cepRounds"></div>
              <div class="btn-group">
                <button class="btn" (click)="runCepScenario()" [disabled]="cepBusy">
                  {{ cepBusy ? 'Trenutno...' : 'Pokreni CEP scenario' }}
                </button>
              </div>
            </div>
            <div class="col">
              <div class="notice info" *ngIf="state?.activeContext">
                Aktivni kontekst <strong>{{ state?.activeContext?.name }}</strong> ima prag
                škarta <strong>{{ state?.activeContext?.config?.maxSkartProcenat }}%</strong>.
              </div>
              <div class="notice warn" *ngIf="cepLastResult">
                {{ cepLastResult }}
              </div>
            </div>
          </div>
        </div>
      </ng-container>

      <!-- ============ BACKWARD ============ -->
      <ng-container *ngIf="tab==='backward'">
        <div class="panel">
          <h2>Backward chaining — pronalaženje perioda anomalije</h2>
          <div class="desc">
            Rekurzivni query <code>findAnomalyPeriod</code> suzava pretragu kroz nivoe
            agregacije <code>24h → 8h → 1h → 30min → 15min → 5min</code> i pronalazi tačan
            5-min period sa anomalijom.
          </div>
          <div class="row">
            <div class="col">
              <div class="field"><label>Parametar</label>
                <input [(ngModel)]="bw.paramName"></div>
              <div class="field"><label>Prag (vrednost iznad koje smatramo anomalijom)</label>
                <input type="number" [(ngModel)]="bw.threshold" step="0.1"></div>
              <div class="field"><label>Ofset anomalije (minuti od početka 24h prozora)</label>
                <input type="number" [(ngModel)]="bw.anomalyOffsetMinutes"></div>
              <button class="btn" (click)="runBackward()" [disabled]="bwBusy">
                {{ bwBusy ? 'Pretraga...' : 'Pronađi anomaliju' }}
              </button>
            </div>
            <div class="col">
              <div *ngIf="bwResult">
                <div class="notice success">
                  Query <strong>{{ bwResult.queryMatched ? 'matched' : 'no match' }}</strong>
                  · pretraženo {{ bwResult.totalAggregations }} agregacija
                  (24h → 8h → 1h → 30min → 15min → 5min).
                </div>
                <table *ngIf="bwResult.matchedLeaves.length">
                  <thead><tr><th>Param</th><th>Rez.</th><th>Avg</th><th>Period</th></tr></thead>
                  <tbody>
                    <tr *ngFor="let v of bwResult.matchedLeaves">
                      <td>{{ v.paramName }}</td>
                      <td>{{ v.resolution }}</td>
                      <td><strong>{{ v.aggregate.average | number:'1.1-2' }}</strong></td>
                      <td>{{ v.startTime | date:'dd.MM. HH:mm' }} — {{ v.endTime | date:'HH:mm' }}</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </ng-container>

      <!-- ============ TEMPLATES ============ -->
      <ng-container *ngIf="tab==='templates'">
        <div class="panel">
          <h2>Templejti — proširivanje pravila bez restarta</h2>
          <div class="desc">
            Korisnik unosi parametre za novi tip proizvoda; <code>.drt</code> šablon se
            kompajlira u DRL i odmah primenjuje na sveže senzorske podatke.
          </div>
          <div class="row">
            <div class="col">
              <h3 style="font-size:14px;color:var(--muted);text-transform:uppercase;">
                Parametri novog konteksta
              </h3>
              <div class="field"><label>Naziv konteksta</label>
                <input [(ngModel)]="tplRow.contextName"></div>
              <div class="row">
                <div class="col">
                  <div class="field"><label>Min temperatura</label>
                    <input type="number" [(ngModel)]="tplRow.minTemp"></div>
                  <div class="field"><label>Min debljina</label>
                    <input type="number" [(ngModel)]="tplRow.minDebljina"></div>
                  <div class="field"><label>% boje</label>
                    <input type="number" [(ngModel)]="tplRow.bojaPct" step="0.1"></div>
                </div>
                <div class="col">
                  <div class="field"><label>Max temperatura</label>
                    <input type="number" [(ngModel)]="tplRow.maxTemp"></div>
                  <div class="field"><label>Max debljina</label>
                    <input type="number" [(ngModel)]="tplRow.maxDebljina"></div>
                  <div class="field"><label>% aditiva</label>
                    <input type="number" [(ngModel)]="tplRow.aditivPct" step="0.1"></div>
                </div>
              </div>
              <div class="field"><label>Tip aditiva</label>
                <select [(ngModel)]="tplRow.aditivTip">
                  <option value="none">none</option>
                  <option value="anti-slip">anti-slip</option>
                  <option value="anti-fog">anti-fog</option>
                  <option value="anti-static">anti-static</option>
                </select>
              </div>
            </div>

            <div class="col">
              <h3 style="font-size:14px;color:var(--muted);text-transform:uppercase;">
                Test ulazi za novi kontekst
              </h3>
              <div class="field"><label>Mašina za test</label>
                <input type="number" [(ngModel)]="tplTestMachineId"></div>
              <div class="field"><label>Test temperatura (proverava limit)</label>
                <input type="number" [(ngModel)]="tplTestTemp"></div>
              <div class="field"><label>Test debljina (proverava limit)</label>
                <input type="number" [(ngModel)]="tplTestDebljina"></div>

              <div class="btn-group">
                <button class="btn secondary" (click)="previewTpl()">Pregled DRL</button>
                <button class="btn" (click)="applyTpl()" [disabled]="tplBusy">
                  {{ tplBusy ? 'Aktiviram...' : 'Primeni i testiraj' }}
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="panel" *ngIf="tplDrl">
          <h2>Generisani DRL</h2>
          <pre class="drl-preview">{{ tplDrl }}</pre>
        </div>

        <div class="panel" *ngIf="tplActions !== null">
          <h2>Aktivirana template-pravila</h2>
          <div *ngIf="tplActions.length === 0" class="empty">
            Nijedno template-pravilo nije ispalilo. Probaj druge test vrednosti.
          </div>
          <div *ngIf="tplActions.length > 0" class="action-list">
            <div class="action-item" *ngFor="let a of tplActions">
              <span class="when">{{ a.timestamp | date:'HH:mm:ss' }}</span>
              <span class="tag {{ a.type.toLowerCase() }}">{{ a.type }}</span>
              <span class="machine">M#{{ a.machineId }}</span>
              <span>{{ a.message }}</span>
            </div>
          </div>
        </div>
      </ng-container>

      <!-- ============ AKCIJE PANEL ============ -->
      <div class="panel" *ngIf="tab !== 'templates' && tab !== 'backward'">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <div>
            <h2>Aktivirane akcije ({{ state?.actions?.length || 0 }})</h2>
            <div class="desc">Akcije koje je sistem donec na osnovu pravila iz baze znanja.</div>
          </div>
          <button class="btn secondary" (click)="clearActions()">Očisti akcije</button>
        </div>
        <div *ngIf="!state || state.actions.length === 0" class="empty">
          Još nema aktivnih akcija. Pošalji senzorsko očitavanje, defekt ili pokreni scenario.
        </div>
        <div *ngIf="state && state.actions.length > 0" class="action-list">
          <div class="action-item" *ngFor="let a of state!.actions.slice().reverse()">
            <span class="when">{{ a.timestamp | date:'HH:mm:ss' }}</span>
            <span class="tag {{ a.type.toLowerCase() }}">{{ a.type }}</span>
            <span class="machine">M#{{ a.machineId }}</span>
            <span>{{ a.message }}</span>
          </div>
        </div>
      </div>

    </div>
  `,
})
export class AppComponent implements OnInit {

  tab: Tab = 'forward';
  state: ProductionState | null = null;

  presets = ['DzakoviZaSmece', 'TregerKese', 'ObicniDzakovi', 'KeseZaZamrzivac', 'Eco', 'Odrzavanje'];

  reading: Reading = { machineId: 1, paramName: 'temp_extruder_zona', value: 230, zona: 1 };
  defectMachineId = 20;
  defectType = 'BAD_SEAL';

  cepMachineId = 20;
  cepDefects = 10;
  cepProduction = 100;
  cepRounds = 3;
  cepBusy = false;
  cepLastResult = '';

  bw = { paramName: 'temp_extruder_zona1', threshold: 200.0, anomalyOffsetMinutes: 925 };
  bwBusy = false;
  bwResult: BackwardResult | null = null;

  tplRow: ProductTemplateRow = {
    contextName: 'NoviProizvod', minTemp: 160, maxTemp: 190,
    minDebljina: 10, maxDebljina: 20, bojaPct: 2, aditivTip: 'none', aditivPct: 0,
  };
  tplTestMachineId = 1;
  tplTestTemp = 210;
  tplTestDebljina = 25;
  tplDrl = '';
  tplActions: Action[] | null = null;
  tplBusy = false;

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    this.api.getState().subscribe(s => this.state = s);
  }

  reset(): void {
    this.api.reset().subscribe(() => this.refresh());
  }

  clearActions(): void {
    this.api.clearActions().subscribe(() => this.refresh());
  }

  activate(name: string): void {
    this.api.activateContext(name, name).subscribe(() => this.refresh());
  }

  sendReading(): void {
    this.api.insertSensor(this.reading.machineId, this.reading.paramName,
      this.reading.value, this.reading.zona)
      .subscribe(() => this.refresh());
  }

  sendDefect(): void {
    this.api.insertDefect(this.defectMachineId, this.defectType)
      .subscribe(() => this.refresh());
  }

  scenarioGranulatChain(): void {
    this.api.insertSensor(1, 'nivo_granulat', 5, 0).subscribe(() => this.refresh());
  }

  scenarioCriticalFailure(): void {
    // visoka temp + vibracije -> CriticalFailure
    this.api.insertSensor(1, 'temp_extruder_zona', 240, 1).subscribe(() => {
      this.api.insertSensor(1, 'vibracije', 5.5, 0).subscribe(() => this.refresh());
    });
  }

  scenarioOverheating(): void {
    this.api.insertSensor(1, 'temp_extruder_zona', 250, 2).subscribe(() => this.refresh());
  }

  async runCepScenario(): Promise<void> {
    this.cepBusy = true;
    this.cepLastResult = '';
    try {
      for (let r = 0; r < this.cepRounds; r++) {
        for (let i = 0; i < this.cepDefects; i++) {
          await this.api.insertDefect(this.cepMachineId, 'BAD_THICKNESS').toPromise();
        }
        for (let i = 0; i < this.cepProduction; i++) {
          await this.api.insertProduction(this.cepMachineId).toPromise();
        }
        await this.api.advanceTime(6).toPromise();
      }
      await this.api.advanceTime(2).toPromise();
      this.cepLastResult = `Završeno: ${this.cepRounds} rundi · škart ratio ≈ ${
        ((this.cepDefects / this.cepProduction) * 100).toFixed(1)
      }%`;
      this.refresh();
    } finally {
      this.cepBusy = false;
    }
  }

  runBackward(): void {
    this.bwBusy = true;
    this.api.findAnomaly(this.bw.paramName, this.bw.threshold, this.bw.anomalyOffsetMinutes)
      .subscribe({
        next: (r) => { this.bwResult = r; this.bwBusy = false; },
        error: () => { this.bwBusy = false; },
      });
  }

  previewTpl(): void {
    this.api.previewTemplateDrl([this.tplRow])
      .subscribe(r => this.tplDrl = r.drl);
  }

  applyTpl(): void {
    this.tplBusy = true;
    const readings = [
      { machineId: this.tplTestMachineId, paramName: 'temp_extruder_zona',
        value: this.tplTestTemp, zona: 2 },
      { machineId: this.tplTestMachineId, paramName: 'debljina_folije',
        value: this.tplTestDebljina, zona: 0 },
    ];
    this.api.applyTemplate([this.tplRow], readings).subscribe({
      next: (r) => {
        this.tplActions = r.actions;
        this.tplDrl = r.drl;
        this.tplBusy = false;
      },
      error: () => { this.tplBusy = false; },
    });
  }
}
