import { useState } from "react";
import { api } from "../api/client";
import { PageHeader } from "../components/common/PageHeader";
import type { SearchResult } from "../types/domain";

export function SearchPage() {
  const [note, setNote] = useState("");
  const [results, setResults] = useState<SearchResult[]>([]);
  const [loading, setLoading] = useState(false);

  const search = async () => {
    setLoading(true);
    try {
      const response = await api.get("/v1/ensaios", {
        params: { notaFiscal: note },
      });
      setResults(response.data.content || []);
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <PageHeader
        eyebrow="CONSULTA / HISTÓRICO"
        title="Pesquisa de ensaios"
        description="Encontre resultados por nota fiscal ou período."
      />

      <section className="card filters">
        <label>
          Nota fiscal
          <input
            value={note}
            onChange={(event) => setNote(event.target.value)}
            placeholder="Buscar nota…"
          />
        </label>
        <label>
          Data inicial
          <input type="date" />
        </label>
        <label>
          Data final
          <input type="date" />
        </label>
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
              <th>MPa final</th>
              <th>Origem</th>
              <th />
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
                  Nenhum resultado carregado. Use os filtros para pesquisar.
                </td>
              </tr>
            )}
            {!loading &&
              results.map((result) => (
                <SearchResultRow key={result.id} result={result} />
              ))}
          </tbody>
        </table>
      </section>
    </>
  );
}

function SearchResultRow({ result }: { result: SearchResult }) {
  return (
    <tr>
      <td>{result.dataRegistro}</td>
      <td className="strong">{result.notaFiscal}</td>
      <td>{result.idade} dias</td>
      <td className="mpa">{result.mpa}</td>
      <td>
        <span className="tag">{result.origem}</span>
      </td>
      <td>
        <button
          className="copy-btn"
          onClick={() => navigator.clipboard?.writeText(result.mpa)}
        >
          Copiar
        </button>
      </td>
    </tr>
  );
}
