export function calculateMpa(
  firstForce: string,
  secondForce = "",
  divisor = 7.854,
) {
  const force = Math.max(Number(firstForce) || 0, Number(secondForce) || 0);
  return force > 0 ? (force / divisor).toFixed(2) : "";
}

export function emptyTestRow(
  dataRegistro = new Date().toISOString().slice(0, 10),
) {
  return {
    dataRegistro,
    notaFiscal: "",
    origemNotaFiscal: "MANUAL" as const,
    notaFiscalAnexo: "",
    compressao1Kn: "",
    compressao2Kn: "",
  };
}
