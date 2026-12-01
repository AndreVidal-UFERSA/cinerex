package br.edu.ufersa.cinerex.features.ingresso;

public enum IngressoStatus {
    CONFIRMADO("Disponível"),
    CANCELADO("Cancelado"),
    UTILIZADO("Utilizado");

    private final String rotulo;

    IngressoStatus(String rotulo) {
        this.rotulo = rotulo;
    }

    // Texto exibido no front
    public String getRotulo() {
        return rotulo;
    }
}
