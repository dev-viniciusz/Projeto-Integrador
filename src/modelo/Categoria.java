package modelo;

public enum Categoria {
    VESTUARIO("Vestuário"),
    ELETRONICOS("Eletrônicos"),
    SAUDE("Saúde"),
    MIDIA_E_LAZER("Mídia e Lazer"),
    ALIMENTOS("Alimentos"),
    MATERIAIS("Materiais"),
    CASA_E_DECORACAO("Casa e Decoração"),
    FERRAMENTAS("Ferramentas"),
    OUTROS("Outros");

    private final String descricao;

    Categoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao; // Exibe o texto formatado no JComboBox
    }
}