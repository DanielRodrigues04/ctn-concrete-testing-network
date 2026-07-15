package br.com.ctn.domain;

public enum IdadeRompimento {
    SETE(7),
    VINTE_OITO(28),
    SESSENTA(60);

    private final int dias;

    IdadeRompimento(int dias) {
        this.dias = dias;
    }

    public int getDias() {
        return dias;
    }
}
