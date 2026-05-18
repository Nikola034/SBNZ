export interface Action {
  type: string;
  message: string;
  timestamp: string;
  machineId: number | null;
  zona: number;
}

export interface Machine {
  id: number;
  name: string;
  type: string;
  status: string;
  radnaSati: number;
  confectionMachine: boolean;
  extruderId: number | null;
}

export interface ContextConfig {
  minTempExtruderZona: number;
  maxTempExtruderZona: number;
  minDebljinaFolije: number;
  maxDebljinaFolije: number;
  minTempZavarivanja: number;
  maxTempZavarivanja: number;
  minBrzinaKonfekcije: number;
  maxBrzinaKonfekcije: number;
  minNivoGranulat: number;
  minBojaPct: number;
  maxBojaPct: number;
  aditivTip: string;
  minAditivPct: number;
  maxAditivPct: number;
  maxRadniSatiServis: number;
  maxVibracije: number;
  maxTempLezajeva: number;
  maxSkartProcenat: number;
}

export interface ProductContext {
  name: string;
  active: boolean;
  config: ContextConfig;
}

export interface ProductionState {
  activeContext: ProductContext | null;
  contexts: ProductContext[];
  machines: Machine[];
  actions: Action[];
  now: string;
}

export interface AggregateData {
  sum: number;
  average: number;
  min: number;
  max: number;
  count: number;
}

export interface ValueAggregated {
  paramName: string;
  resolution: string;
  startTime: string;
  endTime: string;
  aggregate: AggregateData;
  machineId: number;
}

export interface BackwardResult {
  totalAggregations: number;
  matchedLeaves: ValueAggregated[];
  queryMatched: boolean;
  paramName: string;
  threshold: number;
}

export interface ProductTemplateRow {
  contextName: string;
  minTemp: number;
  maxTemp: number;
  minDebljina: number;
  maxDebljina: number;
  bojaPct: number;
  aditivTip: string;
  aditivPct: number;
}
