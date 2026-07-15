import type { ResistanceParameter } from "../../types/domain";

type ParameterTableProps = {
  parameters: ResistanceParameter[];
  onEdit: (parameter: ResistanceParameter) => void;
  onDefault: (id?: number) => void;
  onToggle: (parameter: ResistanceParameter) => void;
};

export function ParameterTable({
  parameters,
  onEdit,
  onDefault,
  onToggle,
}: ParameterTableProps) {
  return (
    <section className="card parameter-list">
      <div className="table-section-heading">
        <div>
          <p className="eyebrow">HISTÓRICO / CONFIGURAÇÕES</p>
          <h2>Parâmetros cadastrados</h2>
        </div>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Nome</th>
              <th>Diâmetro</th>
              <th>Área</th>
              <th>Fator</th>
              <th>Vigência</th>
              <th>Status</th>
              <th>Ações</th>
            </tr>
          </thead>
          <tbody>
            {parameters.map((parameter) => (
              <ParameterRow
                key={parameter.id}
                parameter={parameter}
                onEdit={onEdit}
                onDefault={onDefault}
                onToggle={onToggle}
              />
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

function ParameterRow({
  parameter,
  onEdit,
  onDefault,
  onToggle,
}: {
  parameter: ResistanceParameter;
  onEdit: (parameter: ResistanceParameter) => void;
  onDefault: (id?: number) => void;
  onToggle: (parameter: ResistanceParameter) => void;
}) {
  return (
    <tr>
      <td className="strong">{parameter.nome}</td>
      <td>
        {parameter.diametro} {parameter.unidadeDiametro}
      </td>
      <td>{parameter.areaMm2}</td>
      <td>{parameter.fatorDivisor}</td>
      <td>{parameter.dataInicioVigencia}</td>
      <td>
        <span className="tag">
          {parameter.ativo ? "ATIVA" : "INATIVA"}
          {parameter.padrao ? " · PADRÃO" : ""}
        </span>
      </td>
      <td className="parameter-actions">
        <button className="copy-btn" onClick={() => onEdit(parameter)}>
          Editar
        </button>
        {!parameter.padrao && parameter.ativo && (
          <button className="copy-btn" onClick={() => onDefault(parameter.id)}>
            Definir padrão
          </button>
        )}
        <button className="copy-btn" onClick={() => onToggle(parameter)}>
          {parameter.ativo ? "Inativar" : "Ativar"}
        </button>
      </td>
    </tr>
  );
}
