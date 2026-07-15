import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { api, getApiErrorMessage } from "../api/client";
import { Notice } from "../components/common/Notice";
import { EnvironmentForm } from "../components/launch/EnvironmentForm";
import { LaunchTable } from "../components/launch/LaunchTable";
import { PageHeader } from "../components/common/PageHeader";
import { emptyTestRow } from "../utils/concrete";
import type { ResistanceParameter, TestAge, TestRow } from "../types/domain";

const ages: TestAge[] = [7, 28, 60];

type LoadedTest = {
  idade: number;
  notaFiscal: string;
  notaFiscalAnexo?: string;
  origem: "API" | "MANUAL";
  compressao1Kn: string;
  compressao2Kn?: string;
};

export function LaunchPage() {
  const initialDate = new Date().toISOString().slice(0, 10);
  const [searchParams] = useSearchParams();
  const [date, setDate] = useState(initialDate);
  const [minimum, setMinimum] = useState("");
  const [maximum, setMaximum] = useState("");
  const [rain, setRain] = useState(false);
  const [rows, setRows] = useState<Record<TestAge, TestRow[]>>(() =>
    createRows(initialDate),
  );
  const [message, setMessage] = useState("");
  const [saving, setSaving] = useState(false);
  const [parameter, setParameter] = useState<ResistanceParameter>();
  const [editingId, setEditingId] = useState<number>();
  const [version, setVersion] = useState<number>();

  useEffect(() => {
    api
      .get<ResistanceParameter>("/v1/parametros-resistencia/ativo")
      .then((response) => setParameter(response.data))
      .catch(() => setParameter(undefined));
  }, []);

  useEffect(() => {
    const requestedDate = searchParams.get("data");
    if (!requestedDate) {
      return;
    }
    setDate(requestedDate);
    loadDiary(requestedDate);
  }, [searchParams]);

  const loadDiary = async (requestedDate: string) => {
    try {
      const response = await api.get(`/v1/diarios/${requestedDate}`);
      const diary = response.data;
      setEditingId(diary.id);
      setVersion(diary.version);
      setMinimum(diary.temperaturaMinima);
      setMaximum(diary.temperaturaMaxima);
      setRain(diary.chuva);
      setRows(createRowsFromDiary(requestedDate, diary.ensaios));
    } catch {
      setMessage("Não foi possível carregar o lançamento para edição.");
    }
  };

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
      setMessage(
        "Informe a data e verifique se a temperatura mínima não supera a máxima.",
      );
      return;
    }
    setSaving(true);
    try {
      const request = {
        version,
        dataRegistro: date,
        temperaturaMinima: minimum,
        temperaturaMaxima: maximum,
        chuva: rain,
        ensaios: ages.flatMap((age) =>
          rows[age].map((row) => ({
            ...row,
            idade: age === 7 ? "SETE" : age === 28 ? "VINTE_OITO" : "SESSENTA",
            compressao2Kn: row.compressao2Kn || null,
          })),
        ),
      };
      if (editingId) {
        await api.put(`/v1/diarios/${editingId}`, request);
      } else {
        await api.post("/v1/diarios", request);
      }
      setMessage(
        editingId
          ? "Lançamento atualizado com sucesso."
          : "Lançamento salvo com sucesso.",
      );
      setEditingId(undefined);
      setVersion(undefined);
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
        eyebrow={editingId ? "OPERAÇÃO / EDIÇÃO" : "OPERAÇÃO / NOVO REGISTRO"}
        title={editingId ? "Editar lançamento diário" : "Lançamento diário"}
        description="Registre as condições da concretagem e os rompimentos."
        action={
          <button className="primary" onClick={save} disabled={saving}>
            {saving ? "Salvando…" : "Salvar diário"}
          </button>
        }
      />
      {message && (
        <Notice tone={message.includes("sucesso") ? "success" : "error"}>
          {message}
        </Notice>
      )}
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
            [age]: [...current[age], emptyTestRow(date)],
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

function createRows(date: string): Record<TestAge, TestRow[]> {
  return {
    7: [emptyTestRow(date)],
    28: [emptyTestRow(date)],
    60: [emptyTestRow(date)],
  };
}

function createRowsFromDiary(
  date: string,
  tests: LoadedTest[],
): Record<TestAge, TestRow[]> {
  const rows = createRows(date);
  tests.forEach((test) => {
    const age = test.idade as TestAge;
    rows[age] = [
      {
        dataRegistro: date,
        notaFiscal: test.notaFiscal,
        notaFiscalAnexo: test.notaFiscalAnexo,
        origemNotaFiscal: test.origem,
        compressao1Kn: test.compressao1Kn,
        compressao2Kn: test.compressao2Kn || "",
      },
    ];
  });
  return rows;
}
