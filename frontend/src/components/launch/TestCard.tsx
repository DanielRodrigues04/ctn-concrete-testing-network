import type { ChangeEvent } from "react";
import { calculateMpa } from "../../utils/concrete";
import type { TestAge, TestRow } from "../../types/domain";

type TestCardProps = {
  age: TestAge;
  rows: TestRow[];
  onChange: (index: number, field: keyof TestRow, value: string) => void;
  onAdd: () => void;
  onRemove: (index: number) => void;
};

type TestRowFormProps = {
  index: number;
  row: TestRow;
  canRemove: boolean;
  onChange: (index: number, field: keyof TestRow, value: string) => void;
  onRemove: (index: number) => void;
};

export function TestCard({
  age,
  rows,
  onChange,
  onAdd,
  onRemove,
}: TestCardProps) {
  const copyResults = () => {
    const content = rows
      .map(
        (row) =>
          `${row.notaFiscal}\t${calculateMpa(row.compressao1Kn, row.compressao2Kn)}`,
      )
      .join("\n");

    void navigator.clipboard?.writeText(content);
  };

  return (
    <section className="test-card card">
      <div className="card-head">
        <div>
          <span className="age">{age} DIAS</span>
          <h2>Rompimento de {age} dias</h2>
        </div>
        <span className="count">
          {rows.length} {rows.length === 1 ? "ensaio" : "ensaios"}
        </span>
      </div>

      <div className="rows">
        {rows.map((row, index) => (
          <TestRowForm
            key={`${age}-${index}`}
            index={index}
            row={row}
            canRemove={rows.length > 1}
            onChange={onChange}
            onRemove={onRemove}
          />
        ))}
      </div>

      <div className="card-actions">
        <button className="link-btn" onClick={onAdd}>
          ＋ Adicionar ensaio
        </button>
        <button className="copy-btn" onClick={copyResults}>
          Copiar MPa
        </button>
      </div>
    </section>
  );
}

function TestRowForm({
  index,
  row,
  canRemove,
  onChange,
  onRemove,
}: TestRowFormProps) {
  const update =
    (field: keyof TestRow) => (event: ChangeEvent<HTMLInputElement>) => {
      onChange(index, field, event.target.value);
    };

  const selectedMpa = calculateMpa(row.compressao1Kn, row.compressao2Kn);

  return (
    <div className="test-row">
      <div className="row-index">{String(index + 1).padStart(2, "0")}</div>
      <label>
        Nota fiscal
        <input
          value={row.notaFiscal}
          onChange={update("notaFiscal")}
          placeholder="NF-0000"
        />
      </label>
      <label>
        Ensaio 1 (kN)
        <input
          type="number"
          value={row.compressao1Kn}
          onChange={update("compressao1Kn")}
          placeholder="0,0"
        />
      </label>
      <label>
        Ensaio 2 (kN)
        <input
          type="number"
          value={row.compressao2Kn}
          onChange={update("compressao2Kn")}
          placeholder="Opcional"
        />
      </label>
      <div className="result">
        <span>MPa final · automático</span>
        <strong>{selectedMpa || "—"}</strong>
        <small>Calculado a partir da maior força</small>
      </div>
      {canRemove && (
        <button
          className="icon-btn"
          onClick={() => onRemove(index)}
          aria-label="Remover linha"
        >
          ×
        </button>
      )}
    </div>
  );
}
