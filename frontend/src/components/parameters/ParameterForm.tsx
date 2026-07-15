import type { ResistanceParameter } from "../../types/domain";
import type { ReactNode } from "react";

type ParameterFormProps = {
  form: ResistanceParameter;
  editingId?: number;
  busy: boolean;
  errors: Record<string, string>;
  update: (
    field: keyof ResistanceParameter,
    value: string | boolean | number,
  ) => void;
  onSave: () => void;
  onCancel: () => void;
};

export function ParameterForm({
  form,
  editingId,
  busy,
  errors,
  update,
  onSave,
  onCancel,
}: ParameterFormProps) {
  return (
    <section className="card parameter-form">
      <FormHeading editingId={editingId} />
      <div className="parameter-fields">
        <Field label="Nome" error={errors.nome}>
          <input
            className={inputClass(errors.nome)}
            value={form.nome}
            onChange={(event) => update("nome", event.target.value)}
          />
        </Field>
        <Field label="Descrição" error={errors.descricao}>
          <textarea
            className={inputClass(errors.descricao)}
            value={form.descricao}
            onChange={(event) => update("descricao", event.target.value)}
            rows={2}
          />
        </Field>
        <Field label="Formato" error={errors.formatoCorpoProva}>
          <select
            className={inputClass(errors.formatoCorpoProva)}
            value={form.formatoCorpoProva}
            onChange={(event) =>
              update("formatoCorpoProva", event.target.value)
            }
          >
            <option value="CILINDRICO">Cilíndrico</option>
          </select>
        </Field>
        <LengthFields form={form} errors={errors} update={update} />
        <PrecisionFields form={form} errors={errors} update={update} />
        <ValidityFields form={form} errors={errors} update={update} />
        <CheckField
          checked={form.padrao}
          label="Configuração padrão"
          onChange={(value) => update("padrao", value)}
        />
        <CheckField
          checked={form.ativo}
          label="Ativa"
          onChange={(value) => update("ativo", value)}
        />
      </div>
      <div className="form-actions">
        <button className="primary" onClick={onSave} disabled={busy}>
          {busy ? "Salvando…" : "Salvar configuração"}
        </button>
        {editingId && (
          <button className="copy-btn" onClick={onCancel}>
            Cancelar edição
          </button>
        )}
      </div>
    </section>
  );
}

function LengthFields({
  form,
  errors,
  update,
}: Pick<ParameterFormProps, "form" | "errors" | "update">) {
  return (
    <>
      <div className="parameter-grid">
        <Field label="Diâmetro" error={errors.diametro}>
          <input
            className={inputClass(errors.diametro)}
            type="number"
            min="0"
            value={form.diametro}
            onChange={(event) => update("diametro", event.target.value)}
          />
        </Field>
        <Field label="Unidade do diâmetro" error={errors.unidadeDiametro}>
          <select
            className={inputClass(errors.unidadeDiametro)}
            value={form.unidadeDiametro}
            onChange={(event) => update("unidadeDiametro", event.target.value)}
          >
            <option value="CM">cm</option>
            <option value="MM">mm</option>
          </select>
        </Field>
      </div>
      <div className="parameter-grid">
        <Field label="Altura" error={errors.altura}>
          <input
            className={inputClass(errors.altura)}
            type="number"
            min="0"
            value={form.altura}
            onChange={(event) => update("altura", event.target.value)}
          />
        </Field>
        <Field label="Unidade da altura" error={errors.unidadeAltura}>
          <select
            className={inputClass(errors.unidadeAltura)}
            value={form.unidadeAltura}
            onChange={(event) => update("unidadeAltura", event.target.value)}
          >
            <option value="CM">cm</option>
            <option value="MM">mm</option>
          </select>
        </Field>
      </div>
    </>
  );
}

function PrecisionFields({
  form,
  errors,
  update,
}: Pick<ParameterFormProps, "form" | "errors" | "update">) {
  return (
    <div className="parameter-grid">
      <Field label="Casas decimais" error={errors.casasDecimais}>
        <input
          className={inputClass(errors.casasDecimais)}
          type="number"
          min="0"
          max="8"
          value={form.casasDecimais}
          onChange={(event) =>
            update("casasDecimais", Number(event.target.value))
          }
        />
      </Field>
      <Field label="Arredondamento" error={errors.regraArredondamento}>
        <select
          className={inputClass(errors.regraArredondamento)}
          value={form.regraArredondamento}
          onChange={(event) =>
            update("regraArredondamento", event.target.value)
          }
        >
          <option value="HALF_UP">HALF_UP</option>
          <option value="HALF_EVEN">HALF_EVEN</option>
          <option value="DOWN">DOWN</option>
          <option value="UP">UP</option>
        </select>
      </Field>
    </div>
  );
}

function ValidityFields({
  form,
  errors,
  update,
}: Pick<ParameterFormProps, "form" | "errors" | "update">) {
  return (
    <div className="parameter-grid">
      <Field label="Início da vigência" error={errors.dataInicioVigencia}>
        <input
          className={inputClass(errors.dataInicioVigencia)}
          type="date"
          value={form.dataInicioVigencia}
          onChange={(event) => update("dataInicioVigencia", event.target.value)}
        />
      </Field>
      <Field label="Fim da vigência" error={errors.dataFimVigencia}>
        <input
          className={inputClass(errors.dataFimVigencia)}
          type="date"
          value={form.dataFimVigencia}
          onChange={(event) => update("dataFimVigencia", event.target.value)}
        />
      </Field>
    </div>
  );
}

function Field({
  label,
  error,
  children,
}: {
  label: string;
  error?: string;
  children: ReactNode;
}) {
  return (
    <label className={error ? "field-with-error" : undefined}>
      {label}
      {children}
      {error && <span className="field-error">{error}</span>}
    </label>
  );
}

function inputClass(error?: string) {
  return error ? "input-error" : undefined;
}

function FormHeading({ editingId }: { editingId?: number }) {
  return (
    <div className="section-title">
      <span className="icon">⚙</span>
      <div>
        <h2>{editingId ? "Editar configuração" : "Nova configuração"}</h2>
        <p>Alterações não recalculam ensaios históricos.</p>
      </div>
    </div>
  );
}

function CheckField({
  checked,
  label,
  onChange,
}: {
  checked: boolean;
  label: string;
  onChange: (value: boolean) => void;
}) {
  return (
    <label className="checkbox-field">
      <input
        type="checkbox"
        checked={checked}
        onChange={(event) => onChange(event.target.checked)}
      />
      {label}
    </label>
  );
}
