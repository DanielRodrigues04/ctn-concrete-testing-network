type SimulationPanelProps = {
  force: string;
  setForce: (value: string) => void;
  simulation: Record<string, string>;
  error: string;
  fieldErrors: Record<string, string>;
  onSimulate: () => void;
};

export function SimulationPanel({
  force,
  setForce,
  simulation,
  error,
  fieldErrors,
  onSimulate,
}: SimulationPanelProps) {
  return (
    <section className="card simulation-panel">
      <div className="section-title">
        <span className="icon">◉</span>
        <div>
          <h2>Simulador em tempo real</h2>
          <p>Prévia; o backend recalcula antes de salvar.</p>
        </div>
      </div>
      <label>
        Força aplicada (kN)
        <input
          className={fieldErrors.forcaKn ? "input-error" : undefined}
          type="number"
          min="0"
          value={force}
          onChange={(event) => setForce(event.target.value)}
        />
        {fieldErrors.forcaKn && (
          <span className="field-error">{fieldErrors.forcaKn}</span>
        )}
      </label>
      <button className="primary" onClick={onSimulate}>
        Simular resistência
      </button>
      {error && <p className="simulation-error">{error}</p>}
      <div className="cylinder-visual">
        <div className="cylinder-shape" />
        <span>Corpo cilíndrico</span>
      </div>
      {simulation.mpaFinal && <SimulationResult simulation={simulation} />}
    </section>
  );
}

function SimulationResult({
  simulation,
}: {
  simulation: Record<string, string>;
}) {
  return (
    <div className="simulation-result">
      <span>Resultado simulado</span>
      <strong>{simulation.mpaFinal} MPa</strong>
      <small>Fator divisor: {simulation.fatorDivisor}</small>
      <small>{simulation.formulaAplicada}</small>
    </div>
  );
}
