package modelo;

public final class Produto {

    private final int id;
    private String nome;
    private String descricao;
    private String unidadeMedida;

    public Produto(int id, String nome, String descricao, String unidadeMedida) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID deve ser maior que zero.");
        }

        this.id = id;
        atualizar(nome, descricao, unidadeMedida);
    }

    public void atualizar(String nome, String descricao, String unidadeMedida) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }

        if (unidadeMedida == null || unidadeMedida.isBlank()) {
            throw new IllegalArgumentException("Informe a unidade de medida do produto.");
        }

        this.nome = nome.strip();
        this.descricao = descricao == null ? "" : descricao.strip();
        this.unidadeMedida = unidadeMedida.strip();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }
}