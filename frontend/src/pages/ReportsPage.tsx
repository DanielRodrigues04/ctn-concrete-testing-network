import { useState } from "react";
import { api, getApiErrorMessage } from "../api/client";
import { Notice } from "../components/common/Notice";
import { PageHeader } from "../components/common/PageHeader";
import type { ReportSummary } from "../types/domain";

export function ReportsPage() {
  const initialPeriod = currentPeriod();
  const [start, setStart] = useState(initialPeriod.start);
  const [end, setEnd] = useState(initialPeriod.end);
  const [limit, setLimit] = useState("");
  const [summary, setSummary] = useState<ReportSummary>();
  const [message, setMessage] = useState("");

  const load = async () => {
    setMessage("");
    try {
      const response = await api.get<ReportSummary>("/v1/relatorios/resumo", {
        params: { inicio: start, fim: end, limiteMpa: limit || undefined },
      });
      setSummary(response.data);
    } catch (error: unknown) {
      setMessage(
        getApiErrorMessage(error, "Não foi possível carregar o relatório."),
      );
    }
  };

  const exportReport = (format: "csv" | "xlsx" | "pdf") => {
    const extension = format === "csv" ? "" : `.${format}`;
    window.open(
      `/api/v1/relatorios/exportar${extension}?inicio=${start}&fim=${end}`,
      "_blank",
    );
  };

  return (
    <>
      <PageHeader
        eyebrow="VISÃO GERAL / INDICADORES"
        title="Relatórios"
        description="Resumo, comparativos e exportações dos resultados registrados."
      />
      {message && <Notice tone="error">{message}</Notice>}
      <section className="card report-filters">
        <label>
          Início
          <input
            type="date"
            value={start}
            onChange={(event) => setStart(event.target.value)}
          />
        </label>
        <label>
          Fim
          <input
            type="date"
            value={end}
            onChange={(event) => setEnd(event.target.value)}
          />
        </label>
        <label>
          Limite de MPa
          <input
            type="number"
            value={limit}
            onChange={(event) => setLimit(event.target.value)}
            placeholder="Opcional"
          />
        </label>
        <button className="primary" onClick={load}>
          Atualizar dados
        </button>
      </section>
      <div className="report-actions">
        <button className="copy-btn" onClick={() => exportReport("csv")}>
          Exportar CSV
        </button>
        <button className="copy-btn" onClick={() => exportReport("xlsx")}>
          Exportar Excel
        </button>
        <button className="copy-btn" onClick={() => exportReport("pdf")}>
          Gerar PDF
        </button>
      </div>
      <div className="metrics">
        <MetricCard
          label="Ensaios registrados"
          value={summary?.quantidadeEnsaios ?? "—"}
        />
        <MetricCard
          label="Média de resistência"
          value={summary ? `${summary.mediaMpa} MPa` : "—"}
        />
        <MetricCard
          label="Maior resultado"
          value={summary ? `${summary.maiorMpa} MPa` : "—"}
        />
        <MetricCard
          label="Menor resultado"
          value={summary ? `${summary.menorMpa} MPa` : "—"}
        />
      </div>
      {summary && <ReportBreakdown summary={summary} />}
    </>
  );
}

function currentPeriod() {
  const now = new Date();
  return {
    start: new Date(now.getFullYear(), now.getMonth(), 1)
      .toISOString()
      .slice(0, 10),
    end: now.toISOString().slice(0, 10),
  };
}

function MetricCard({
  label,
  value,
}: {
  label: string;
  value: string | number;
}) {
  return (
    <div className="metric card">
      <span>{label}</span>
      <strong>{value}</strong>
      <small>Período selecionado</small>
    </div>
  );
}

function ReportBreakdown({ summary }: { summary: ReportSummary }) {
  return (
    <section className="card report-breakdown">
      <h2>Distribuição dos resultados</h2>
      <div className="breakdown-grid">
        <Breakdown title="Por idade" values={summary.porIdade} />
        <Breakdown title="Por nota fiscal" values={summary.porNotaFiscal} />
        <Breakdown
          title="Abaixo do limite"
          values={{ Resultados: summary.abaixoDoLimite ?? 0 }}
        />
      </div>
    </section>
  );
}

function Breakdown({
  title,
  values,
}: {
  title: string;
  values?: Record<string, number>;
}) {
  return (
    <div>
      <h3>{title}</h3>
      {Object.entries(values || {}).map(([key, value]) => (
        <p key={key}>
          <span>{key}</span>
          <strong>{value}</strong>
        </p>
      ))}
    </div>
  );
}
