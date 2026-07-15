import { useEffect, useState } from "react";
import { api, getApiErrorMessage, getApiFieldErrors } from "../api/client";
import { Notice } from "../components/common/Notice";
import { PageHeader } from "../components/common/PageHeader";
import { ParameterForm } from "../components/parameters/ParameterForm";
import { ParameterTable } from "../components/parameters/ParameterTable";
import { SimulationPanel } from "../components/parameters/SimulationPanel";
import type { ResistanceParameter } from "../types/domain";

const today = new Date().toISOString().slice(0, 10);

function defaultParameter(): ResistanceParameter {
  return {
    nome: "Corpo de prova padrão 10 × 20 cm",
    descricao: "",
    formatoCorpoProva: "CILINDRICO",
    diametro: "10",
    unidadeDiametro: "CM",
    altura: "20",
    unidadeAltura: "CM",
    unidadeForca: "KN",
    unidadeResultado: "MPA",
    casasDecimais: 2,
    regraArredondamento: "HALF_UP",
    dataInicioVigencia: today,
    dataFimVigencia: "",
    padrao: true,
    ativo: true,
  };
}

export function ResistanceParametersPage() {
  const [form, setForm] = useState<ResistanceParameter>(defaultParameter());
  const [parameters, setParameters] = useState<ResistanceParameter[]>([]);
  const [force, setForce] = useState("279");
  const [simulation, setSimulation] = useState<Record<string, string>>({});
  const [editingId, setEditingId] = useState<number>();
  const [message, setMessage] = useState("");
  const [messageTone, setMessageTone] = useState<"success" | "error">(
    "success",
  );
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [simulationError, setSimulationError] = useState("");
  const [simulationFieldErrors, setSimulationFieldErrors] = useState<
    Record<string, string>
  >({});
  const [busy, setBusy] = useState(false);

  const load = async () => {
    const response = await api.get<ResistanceParameter[]>(
      "/v1/parametros-resistencia",
    );
    setParameters(response.data);
  };

  useEffect(() => {
    void load();
  }, []);

  const update = (
    field: keyof ResistanceParameter,
    value: string | boolean | number,
  ) => {
    setForm((current) => ({ ...current, [field]: value }));
    setFieldErrors((current) => {
      const next = { ...current };
      delete next[field];
      return next;
    });
  };

  const simulate = async () => {
    setSimulationError("");
    setSimulationFieldErrors({});
    try {
      const response = await api.post("/v1/parametros-resistencia/simular", {
        diametro: form.diametro,
        unidadeDiametro: form.unidadeDiametro,
        forcaKn: force,
        casasDecimais: form.casasDecimais,
        regraArredondamento: form.regraArredondamento,
      });
      setSimulation(response.data);
    } catch (error: unknown) {
      setSimulationFieldErrors(getApiFieldErrors(error));
      setSimulationError(
        getApiErrorMessage(error, "Não foi possível calcular a simulação."),
      );
    }
  };

  const save = async () => {
    setBusy(true);
    setMessage("");
    setFieldErrors({});
    setMessageTone("success");
    try {
      const request = {
        ...form,
        dataFimVigencia: form.dataFimVigencia || null,
      };
      if (editingId) {
        await api.put(`/v1/parametros-resistencia/${editingId}`, request);
      } else {
        await api.post("/v1/parametros-resistencia", request);
      }
      setMessage("Parâmetro salvo com sucesso.");
      setEditingId(undefined);
      setForm(defaultParameter());
      await load();
    } catch (error: unknown) {
      const errors = getApiFieldErrors(error);
      setFieldErrors(errors);
      setMessageTone("error");
      setMessage(
        Object.keys(errors).length > 0
          ? "Revise os campos destacados para salvar a configuração."
          : getApiErrorMessage(
              error,
              "Não foi possível salvar a configuração.",
            ),
      );
    } finally {
      setBusy(false);
    }
  };

  const edit = (parameter: ResistanceParameter) => {
    setEditingId(parameter.id);
    setForm({ ...parameter, dataFimVigencia: parameter.dataFimVigencia || "" });
    setFieldErrors({});
    setMessage("");
  };

  const setDefault = async (id?: number) => {
    if (!id) {
      return;
    }
    try {
      await api.patch(`/v1/parametros-resistencia/${id}/definir-padrao`);
      await load();
      setMessage("Configuração padrão atualizada.");
      setMessageTone("success");
    } catch (error: unknown) {
      setMessage(
        getApiErrorMessage(
          error,
          "Não foi possível definir a configuração padrão.",
        ),
      );
      setMessageTone("error");
    }
  };

  const toggleActive = async (parameter: ResistanceParameter) => {
    const action = parameter.ativo ? "inativar" : "ativar";
    try {
      await api.patch(`/v1/parametros-resistencia/${parameter.id}/${action}`);
      await load();
      setMessage("Situação da configuração atualizada.");
      setMessageTone("success");
    } catch (error: unknown) {
      setMessage(
        getApiErrorMessage(
          error,
          "Não foi possível alterar a situação da configuração.",
        ),
      );
      setMessageTone("error");
    }
  };

  const cancelEdit = () => {
    setEditingId(undefined);
    setForm(defaultParameter());
    setFieldErrors({});
    setMessage("");
  };

  return (
    <>
      <PageHeader
        eyebrow="CONFIGURAÇÕES / CÁLCULO"
        title="Parâmetros de Resistência"
        description="Configure a geometria e a precisão usadas no cálculo de MPa."
      />
      {message && <Notice tone={messageTone}>{message}</Notice>}
      <div className="parameter-layout">
        <ParameterForm
          form={form}
          editingId={editingId}
          busy={busy}
          errors={fieldErrors}
          update={update}
          onSave={save}
          onCancel={cancelEdit}
        />
        <SimulationPanel
          force={force}
          setForce={setForce}
          simulation={simulation}
          error={simulationError}
          fieldErrors={simulationFieldErrors}
          onSimulate={simulate}
        />
      </div>
      <ParameterTable
        parameters={parameters}
        onEdit={edit}
        onDefault={setDefault}
        onToggle={toggleActive}
      />
    </>
  );
}
