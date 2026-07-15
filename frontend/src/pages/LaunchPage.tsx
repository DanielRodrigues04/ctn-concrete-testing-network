import { useEffect, useState } from "react";
import { api, getApiErrorMessage } from "../api/client";
import { EnvironmentForm } from "../components/launch/EnvironmentForm";
import { LaunchTable } from "../components/launch/LaunchTable";
import { Notice } from "../components/common/Notice";
import { PageHeader } from "../components/common/PageHeader";
import { emptyTestRow } from "../utils/concrete";
import type { TestAge, TestRow } from "../types/domain";
import type { ResistanceParameter } from "../types/domain";

const ages: TestAge[] = [7, 28, 60];

export function LaunchPage() {
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [minimum, setMinimum] = useState("");
  const [maximum, setMaximum] = useState("");
  const [rain, setRain] = useState(false);
  const [rows, setRows] = useState<Record<TestAge, TestRow[]>>({
    7: [emptyTestRow(date)],
    28: [emptyTestRow(date)],
    60: [emptyTestRow(date)],
  });
  const [message, setMessage] = useState("");
  const [saving, setSaving] = useState(false);
  const [parameter, setParameter] = useState<ResistanceParameter>();

  useEffect(() => {
    setRows((current) => ({
      7: current[7].map((row) => ({ ...row, dataRegistro: date })),
      28: current[28].map((row) => ({ ...row, dataRegistro: date })),
      60: current[60].map((row) => ({ ...row, dataRegistro: date })),
    }));
  }, [date]);

  useEffect(() => {
    api
      .get<ResistanceParameter>("/v1/parametros-resistencia/ativo")
      .then((response) => setParameter(response.data))
      .catch(() => setParameter(undefined));
  }, []);

  const updateEnvironment = (
    field: "date" | "minimum" | "maximum" | "rain",
    value: string | boolean,
  ) => {
    if (field === "date") setDate(value as string);
    if (field === "minimum") setMinimum(value as string);
    if (field === "maximum") setMaximum(value as string);
    if (field === "rain") setRain(value as boolean);
  };
  const updateRow = (
    age: TestAge,
    index: number,
    field: keyof TestRow,
    value: string,
  ) => {
    setRows((current) => ({
      ...current,
      [age]: current[age].map((row, rowIndex) =>
        rowIndex === index ? { ...row, [field]: value } : row,
      ),
    }));
  };
  const save = async () => {
    setMessage("");
    if (!date || !minimum || !maximum || Number(minimum) > Number(maximum)) {
      setMessage("Revise a data e as temperaturas.");
      return;
    }
    setSaving(true);
    try {
      await api.post("/v1/diarios", {
        dataRegistro: date,
        temperaturaMinima: minimum,
        temperaturaMaxima: maximum,
        chuva: rain,
        ensaios: ages.flatMap((age) =>
          rows[age].map((row) => ({
            ...row,
            idade: age === 7 ? "SETE" : age === 28 ? "VINTE_OITO" : "SESSENTA",
            compressao2Kn: row.compressao2Kn || null,
            origemNotaFiscal: row.origemNotaFiscal,
          })),
        ),
      });
      setMessage("Lançamento salvo com sucesso.");
    } catch (error: unknown) {
      setMessage(
        getApiErrorMessage(error, "Não foi possível salvar o lançamento."),
      );
    } finally {
      setSaving(false);
    }
  };
  return (
    <>
      <PageHeader
        eyebrow="OPERAÇÃO / NOVO REGISTRO"
        title="Lançamento diário"
        description="Registre as condições da concretagem e os rompimentos."
        action={
          <button className="primary" onClick={save} disabled={saving}>
            {saving ? "Salvando…" : "Salvar diário"}
          </button>
        }
      />
      {message && <Notice>{message}</Notice>}
      {parameter && (
        <div className="parameter-context">
          Parâmetro de cálculo: <strong>{parameter.nome}</strong> · Diâmetro{" "}
          {parameter.diametroMm} mm · Fator {parameter.fatorDivisor}
        </div>
      )}
      <EnvironmentForm
        date={date}
        minimum={minimum}
        maximum={maximum}
        rain={rain}
        onChange={updateEnvironment}
      />
      <LaunchTable
        rows={rows}
        fatorDivisor={Number(parameter?.fatorDivisor) || 7.854}
        onChange={updateRow}
        onAdd={(age) =>
          setRows((current) => ({
            ...current,
            [age]: [...current[age], emptyTestRow()],
          }))
        }
        onRemove={(age, index) =>
          setRows((current) => ({
            ...current,
            [age]: current[age].filter((_, rowIndex) => rowIndex !== index),
          }))
        }
        onSaveRow={save}
      />
    </>
  );
}
