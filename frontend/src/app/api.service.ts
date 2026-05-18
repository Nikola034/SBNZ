import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Action, BackwardResult, Machine, ProductContext, ProductionState,
  ProductTemplateRow,
} from './models';

const BASE = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient) {}

  getState(): Observable<ProductionState> {
    return this.http.get<ProductionState>(`${BASE}/production/state`);
  }

  getMachines(): Observable<Machine[]> {
    return this.http.get<Machine[]>(`${BASE}/production/machines`);
  }

  getContexts(): Observable<ProductContext[]> {
    return this.http.get<ProductContext[]>(`${BASE}/production/contexts`);
  }

  activateContext(name: string, preset: string): Observable<Action[]> {
    return this.http.post<Action[]>(`${BASE}/production/context/activate`,
      { name, preset });
  }

  insertSensor(machineId: number, paramName: string, value: number, zona: number)
      : Observable<{ rulesFired: number; actions: Action[] }> {
    return this.http.post<{ rulesFired: number; actions: Action[] }>(
      `${BASE}/production/sensor`, { machineId, paramName, value, zona });
  }

  insertDefect(machineId: number, type: string)
      : Observable<{ rulesFired: number; actions: Action[] }> {
    return this.http.post<{ rulesFired: number; actions: Action[] }>(
      `${BASE}/production/defect`, { machineId, type });
  }

  insertProduction(machineId: number)
      : Observable<{ rulesFired: number; actions: Action[] }> {
    return this.http.post<{ rulesFired: number; actions: Action[] }>(
      `${BASE}/production/production-event`, { machineId });
  }

  advanceTime(minutes: number): Observable<any> {
    return this.http.post<any>(`${BASE}/production/advance-time`, { minutes });
  }

  reset(): Observable<any> {
    return this.http.post<any>(`${BASE}/production/reset`, {});
  }

  clearActions(): Observable<any> {
    return this.http.post<any>(`${BASE}/production/clear-actions`, {});
  }

  findAnomaly(paramName: string, threshold: number, anomalyOffsetMinutes: number)
      : Observable<BackwardResult> {
    return this.http.post<BackwardResult>(`${BASE}/backward/find-anomaly`,
      { paramName, threshold, anomalyOffsetMinutes });
  }

  previewTemplateDrl(rows: ProductTemplateRow[]): Observable<{ drl: string }> {
    return this.http.post<{ drl: string }>(`${BASE}/templates/preview-drl`, rows);
  }

  applyTemplate(rows: ProductTemplateRow[],
                readings: { machineId: number; paramName: string; value: number; zona: number }[])
      : Observable<{ actions: Action[]; drl: string }> {
    return this.http.post<{ actions: Action[]; drl: string }>(
      `${BASE}/templates/apply`, { rows, readings });
  }
}
