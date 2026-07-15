import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { api, getApiErrorMessage } from "../api/client";
import { Notice } from "../components/common/Notice";
import { PageHeader } from "../components/common/PageHeader";
import type { SearchResult, TestAge } from "../types/domain";

export function SearchPage() {
  const navigate = useNavigate();
  const [filters, setFilters] = useState({
    note: "",
    start: "",
    end: "",
    age: "",
    origin: "",
    minMpa: "",
    maxMpa: "",
    status: "",
    sort: "dataRegistro",
    direction: "desc",
  });
  const [results, setResults] = useState<SearchResult[]>([]);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");

  const updateFilter = (field: keyof typeof filters, value: string) => {
    setFilters((current) => ({ ...current, [field]: value }));
  };

  const search = async () => {
    setLoading(true);
    setMessage("");
    try {
      const response = await api.get("/v1/ensaios", {
        params: {
          notaFiscal: filters.note || undefined,
          dataInicial: filters.start || undefined,
          dataFinal: filters.end || undefined,
          idade: ageEnum(filters.age),
          origem: filters.origin || undefined,
          mpaMinima: filters.minMpa || undefined,
          mpaMaxima: filters.maxMpa || undefined,
          status: filters.status || undefined,
          sort: filters.sort,
          direction: filters.direction,
        },
      });
      setResults(response.data.content || []);
    } catch (error: unknown) {
      setMessage(
        getApiErrorMessage(error, "Não foi possível pesquisar os ensaios."),
      );
    } finally {
      setLoading(false);
    }
  };

  const remove = async (result: SearchResult) => {
    if (!window.confirm(`Excluir o ensaio da nota ${result.notaFiscal}?`)) {
      return;
    }
    try {
      await api.delete(`/v1/diarios/${result.diarioId}`);
      setResults((current) =>
        current.filter((item) => item.diarioId !== result.diarioId),
      );
    } catch (error: unknown) {
      setMessage(
        getApiErrorMessage(error, "Não foi possível excluir o lançamento."),
      );
    }
  };

  return (
    <>
      <PageHeader
        eyebrow="CONSULTA / HISTÓRICO"
        title="Pesquisa de ensaios"
        description="Filtre por período, idade, origem, nota fiscal e resistência."
      />
      {message && <Notice tone="error">{message}</Notice>}
      <section className="card filters advanced-filters">
        <FilterInput
          label="Nota fiscal"
          value={filters.note}
          onChange={(value) => updateFilter("note", value)}
        />
        <FilterInput
          label="Data inicial"
          type="date"
          value={filters.start}
          onChange={(value) => updateFilter("start", value)}
        />
        <FilterInput
          label="Data final"
          type="date"
          value={filters.end}
          onChange={(value) => updateFilter("end", value)}
        />
        <SelectInput
          label="Idade"
          value={filters.age}
          onChange={(value) => updateFilter("age", value)}
          options={[
            { value: "", label: "Todas" },
            { value: "7", label: "7 dias" },
            { value: "28", label: "28 dias" },
            { value: "60", label: "60 dias" },
          ]}
        />
        <SelectInput
          label="Origem NF"
          value={filters.origin}
          onChange={(value) => updateFilter("origin", value)}
          options={[
            { value: "", label: "Todas" },
            { value: "MANUAL", label: "Manual" },
            { value: "API", label: "API" },
          ]}
        />
        <FilterInput
          label="MPa mínimo"
          type="number"
          value={filters.minMpa}
          onChange={(value) => updateFilter("minMpa", value)}
        />
        <FilterInput
          label="MPa máximo"
          type="number"
          value={filters.maxMpa}
          onChange={(value) => updateFilter("maxMpa", value)}
        />
        <SelectInput
          label="Status"
          value={filters.status}
          onChange={(value) => updateFilter("status", value)}
          options={[
            { value: "", label: "Todos" },
            { value: "ABERTO", label: "Aberto" },
            { value: "FECHADO", label: "Fechado" },
            { value: "VALIDO", label: "Válido" },
            { value: "INVALIDO", label: "Inválido" },
          ]}
        />
        <SelectInput
          label="Ordenar por"
          value={filters.sort}
          onChange={(value) => updateFilter("sort", value)}
          options={[
            { value: "dataRegistro", label: "Data" },
            { value: "notaFiscal", label: "Nota fiscal" },
            { value: "idade", label: "Idade" },
            { value: "mpa", label: "MPa" },
          ]}
        />
        <SelectInput
          label="Direção"
          value={filters.direction}
          onChange={(value) => updateFilter("direction", value)}
          options={[
            { value: "desc", label: "Decrescente" },
            { value: "asc", label: "Crescente" },
          ]}
        />
        <button className="primary" onClick={search}>
          Pesquisar
        </button>
      </section>
      <section className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Data</th>
              <th>Nota fiscal</th>
              <th>Idade</th>
              <th>MPa</th>
              <th>Origem</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr>
                <td colSpan={6}>Carregando…</td>
              </tr>
            )}
            {!loading && results.length === 0 && (
              <tr>
                <td colSpan={6} className="empty">
                  Nenhum resultado encontrado.
                </td>
              </tr>
            )}
            {!loading &&
              results.map((result) => (
                <SearchResultRow
                  key={result.id}
                  result={result}
                  onRemove={remove}
                  onEdit={() => navigate(`/?data=${result.dataRegistro}`)}
                />
              ))}
          </tbody>
        </table>
      </section>
    </>
  );
}

function ageEnum(value: string) {
  const ages: Record<string, string> = {
    "7": "SETE",
    "28": "VINTE_OITO",
    "60": "SESSENTA",
  };
  return ages[value];
}

function FilterInput({
  label,
  type = "text",
  value,
  onChange,
}: {
  label: string;
  type?: string;
  value: string;
  onChange: (value: string) => void;
}) {
  return (
    <label>
      {label}
      <input
        type={type}
        value={value}
        onChange={(event) => onChange(event.target.value)}
      />
    </label>
  );
}

function SelectInput({
  label,
  value,
  onChange,
  options,
}: {
  label: string;
  value: string;
  onChange: (value: string) => void;
  options: Array<{ value: string; label: string }>;
}) {
  return (
    <label>
      {label}
      <select value={value} onChange={(event) => onChange(event.target.value)}>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </label>
  );
}

function SearchResultRow({
  result,
  onRemove,
  onEdit,
}: {
  result: SearchResult;
  onRemove: (result: SearchResult) => void;
  onEdit: () => void;
}) {
  return (
    <tr>
      <td>{result.dataRegistro}</td>
      <td className="strong">{result.notaFiscal}</td>
      <td>{result.idade} dias</td>
      <td className="mpa">{result.mpa}</td>
      <td>
        <span className="tag">{result.origem}</span>
      </td>
      <td className="parameter-actions">
        <button className="copy-btn" onClick={onEdit}>
          Editar
        </button>
        <button
          className="copy-btn"
          onClick={() => navigator.clipboard?.writeText(result.mpa)}
        >
          Copiar
        </button>
        <button
          className="copy-btn danger-text"
          onClick={() => onRemove(result)}
        >
          Excluir
        </button>
      </td>
    </tr>
  );
}
