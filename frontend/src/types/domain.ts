export type TestAge = 7 | 28 | 60;

export type TestRow = {
  dataRegistro: string;
  notaFiscal: string;
  origemNotaFiscal: "MANUAL" | "API";
  notaFiscalAnexo?: string;
  compressao1Kn: string;
  compressao2Kn: string;
};

export type SearchResult = {
  id: number;
  diarioId: number;
  dataRegistro: string;
  notaFiscal: string;
  idade: number;
  mpa: string;
  origem: "API" | "MANUAL";
  notaFiscalAnexo?: string;
  status?: "ABERTO" | "FECHADO";
};

export type ReportSummary = {
  quantidadeEnsaios: number;
  mediaMpa: string;
  maiorMpa: string;
  menorMpa: string;
  porIdade?: Record<string, number>;
  porNotaFiscal?: Record<string, number>;
  abaixoDoLimite?: number;
};

export type ResistanceParameter = {
  id?: number;
  nome: string;
  descricao: string;
  formatoCorpoProva: "CILINDRICO";
  diametro: string;
  unidadeDiametro: "MM" | "CM";
  altura: string;
  unidadeAltura: "MM" | "CM";
  diametroMm?: string;
  areaMm2?: string;
  fatorDivisor?: string;
  unidadeForca: "KN";
  unidadeResultado: "MPA";
  casasDecimais: number;
  regraArredondamento: "HALF_UP" | "HALF_EVEN" | "DOWN" | "UP";
  dataInicioVigencia: string;
  dataFimVigencia?: string;
  padrao: boolean;
  ativo: boolean;
  versaoConfiguracao?: number;
};
