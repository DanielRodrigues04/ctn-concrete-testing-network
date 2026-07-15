import { useRef, useState, type ChangeEvent } from "react";
import { calculateMpa } from "../../utils/concrete";
import type { TestAge, TestRow } from "../../types/domain";
import { AttachmentDialog } from "./AttachmentDialog";

type LaunchTableProps = {
  rows: Record<TestAge, TestRow[]>;
  fatorDivisor: number;
  onChange: (
    age: TestAge,
    index: number,
    field: keyof TestRow,
    value: string,
  ) => void;
  onAdd: (age: TestAge) => void;
  onRemove: (age: TestAge, index: number) => void;
  onSaveRow: () => void;
};

export function LaunchTable({
  rows,
  fatorDivisor,
  onChange,
  onAdd,
  onRemove,
  onSaveRow,
}: LaunchTableProps) {
  return (
    <section className="card launch-table-card">
      <div className="table-section-heading">
        <div>
          <p className="eyebrow">ENSAIOS / LANÇAMENTO MANUAL</p>
          <h2>Resultados dos corpos de prova</h2>
          <p className="muted">
            Informe a NF e os valores recebidos da máquina em kN. O MPa é
            calculado automaticamente.
          </p>
        </div>
        <span className="automatic-badge">MPa automático</span>
      </div>

      <div className="launch-table-wrapper">
        <table className="launch-table">
          <thead>
            <tr>
              <th>Idade</th>
              <th>Nota fiscal</th>
              <th>Origem NF</th>
              <th>Compressão 1 (kN)</th>
              <th>Compressão 2 (kN)</th>
              <th>MPa calculado</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {([7, 28, 60] as TestAge[]).flatMap((age) =>
              rows[age].map((row, index) => (
                <LaunchRow
                  key={`${age}-${index}`}
                  age={age}
                  index={index}
                  row={row}
                  fatorDivisor={fatorDivisor}
                  onChange={onChange}
                  onRemove={onRemove}
                  onSaveRow={onSaveRow}
                />
              )),
            )}
          </tbody>
        </table>
      </div>

      <div className="launch-table-actions">
        <div className="age-actions">
          {([7, 28, 60] as TestAge[]).map((age) => (
            <button key={age} className="link-btn" onClick={() => onAdd(age)}>
              + {age} dias
            </button>
          ))}
        </div>
        <span className="table-hint">
          Os dois ensaios são opcionais conforme a leitura disponível.
        </span>
      </div>
    </section>
  );
}

type LaunchRowProps = {
  age: TestAge;
  index: number;
  row: TestRow;
  fatorDivisor: number;
  onChange: LaunchTableProps["onChange"];
  onRemove: LaunchTableProps["onRemove"];
  onSaveRow: LaunchTableProps["onSaveRow"];
};

function LaunchRow({
  age,
  index,
  row,
  fatorDivisor,
  onChange,
  onRemove,
  onSaveRow,
}: LaunchRowProps) {
  const firstInputRef = useRef<HTMLInputElement>(null);
  const [attachment, setAttachment] = useState<File | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);

  const update =
    (field: keyof TestRow) =>
    (event: ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
      onChange(age, index, field, event.target.value);
    };
  const mpa = calculateMpa(row.compressao1Kn, row.compressao2Kn, fatorDivisor);

  const selectAttachment = (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) {
      return;
    }

    setAttachment(file);
    onChange(age, index, "notaFiscalAnexo", file.name);
  };

  return (
    <>
      <tr>
        <td data-label="Idade">
          <span className="age">{age} dias</span>
        </td>
        <td data-label="Nota fiscal">
          <input
            ref={firstInputRef}
            value={row.notaFiscal}
            onChange={update("notaFiscal")}
            placeholder="NF-0000"
          />
          <label className="file-upload">
            <span className="file-upload-icon">📎</span>
            <span className="file-upload-copy">
              <strong>{row.notaFiscalAnexo || "Anexar nota fiscal"}</strong>
              <small>PDF ou imagem</small>
            </span>
            <input
              type="file"
              accept="application/pdf,image/*"
              onChange={selectAttachment}
            />
          </label>
          {row.notaFiscalAnexo && (
            <button
              type="button"
              className="attachment-view-button"
              onClick={() => setDialogOpen(true)}
            >
              Ver anexo
            </button>
          )}
        </td>
        <td data-label="Origem NF">
          <select
            value={row.origemNotaFiscal}
            onChange={update("origemNotaFiscal")}
          >
            <option value="MANUAL">Manual</option>
            <option value="API">API externa</option>
          </select>
        </td>
        <td data-label="Compressão 1 (kN)">
          <input
            type="number"
            min="0"
            value={row.compressao1Kn}
            onChange={update("compressao1Kn")}
            placeholder="0,0"
          />
        </td>
        <td data-label="Compressão 2 (kN)">
          <input
            type="number"
            min="0"
            value={row.compressao2Kn}
            onChange={update("compressao2Kn")}
            placeholder="Opcional"
          />
        </td>
        <td data-label="MPa calculado">
          <output className="automatic-result">
            {mpa || "—"}
            <small>automático</small>
          </output>
        </td>
        <td data-label="Ações">
          <div className="row-actions">
            <button
              type="button"
              className="row-action row-action-edit"
              title="Editar linha"
              aria-label={`Editar ensaio de ${age} dias`}
              onClick={() => firstInputRef.current?.focus()}
            >
              ✎
            </button>
            <button
              type="button"
              className="row-action row-action-save"
              title="Salvar lançamento"
              aria-label={`Salvar ensaio de ${age} dias`}
              onClick={onSaveRow}
            >
              ✓
            </button>
            <button
              type="button"
              className="row-action row-action-delete"
              title="Excluir linha"
              aria-label={`Excluir ensaio de ${age} dias`}
              onClick={() => onRemove(age, index)}
            >
              🗑
            </button>
          </div>
        </td>
      </tr>
      {dialogOpen && (
        <AttachmentDialog
          file={attachment}
          fileName={row.notaFiscalAnexo}
          onClose={() => setDialogOpen(false)}
        />
      )}
    </>
  );
}
