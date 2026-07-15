import { useState } from "react";
import { api } from "../api/client";
import { PageHeader } from "../components/common/PageHeader";
import type { ReportSummary } from "../types/domain";

type Metric = { label: string; value: string | number; style: string };

export function ReportsPage() {
  const [summary, setSummary] = useState<ReportSummary>();

  const load = async () => {
    const now = new Date();
    const end = now.toISOString().slice(0, 10);
    const start = new Date(now.getFullYear(), now.getMonth(), 1)
      .toISOString()
      .slice(0, 10);
    const response = await api.get("/v1/relatorios/resumo", {
      params: { inicio: start, fim: end },
    });
    setSummary(response.data);
  };

  const metrics: Metric[] = [
    {
      label: "Ensaios registrados",
      value: summary?.quantidadeEnsaios ?? "—",
      style: "total",
    },
    {
      label: "Média de resistência",
      value: summary?.mediaMpa ? `${summary.mediaMpa} MPa` : "—",
      style: "accent",
    },
    {
      label: "Maior resultado",
      value: summary?.maiorMpa ? `${summary.maiorMpa} MPa` : "—",
      style: "good",
    },
    {
      label: "Menor resultado",
      value: summary?.menorMpa ? `${summary.menorMpa} MPa` : "—",
      style: "",
    },
  ];

  return (
    <>
      <PageHeader
        eyebrow="VISÃO GERAL / INDICADORES"
        title="Relatórios"
        description="Resumo operacional dos resultados registrados."
        action={
          <button className="primary" onClick={load}>
            Atualizar dados
          </button>
        }
      />
      <div className="metrics">
        {metrics.map((metric) => (
          <MetricCard key={metric.label} metric={metric} />
        ))}
      </div>
      <section className="card report-placeholder">
        <span className="icon">◒</span>
        <h2>Indicadores por nota e idade</h2>
        <p>
          Use os dados consolidados para acompanhar a qualidade do concreto por
          período, nota fiscal e idade de rompimento.
        </p>
      </section>
    </>
  );
}

function MetricCard({ metric }: { metric: Metric }) {
  return (
    <div className={`metric card ${metric.style}`}>
      <span>{metric.label}</span>
      <strong>{metric.value}</strong>
      <small>Período atual</small>
    </div>
  );
}
