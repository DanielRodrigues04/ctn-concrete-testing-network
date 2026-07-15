type EnvironmentFormProps = {
  date: string;
  minimum: string;
  maximum: string;
  rain: boolean;
  onChange: (
    field: "date" | "minimum" | "maximum" | "rain",
    value: string | boolean,
  ) => void;
};

export function EnvironmentForm({
  date,
  minimum,
  maximum,
  rain,
  onChange,
}: EnvironmentFormProps) {
  return (
    <section className="environment card">
      <div className="section-title">
        <span className="icon">☼</span>
        <div>
          <h2>Condições ambientais</h2>
          <p>Informações do dia da concretagem</p>
        </div>
      </div>

      <div className="fields">
        <label>
          Data do registro
          <input
            type="date"
            value={date}
            onChange={(event) => onChange("date", event.target.value)}
          />
        </label>
        <label>
          Temperatura mínima (°C)
          <input
            type="number"
            value={minimum}
            onChange={(event) => onChange("minimum", event.target.value)}
            placeholder="18,0"
          />
        </label>
        <label>
          Temperatura máxima (°C)
          <input
            type="number"
            value={maximum}
            onChange={(event) => onChange("maximum", event.target.value)}
            placeholder="30,0"
          />
        </label>
        <label>
          Chuva
          <select
            value={String(rain)}
            onChange={(event) =>
              onChange("rain", event.target.value === "true")
            }
          >
            <option value="false">Não</option>
            <option value="true">Sim</option>
          </select>
        </label>
      </div>
    </section>
  );
}
