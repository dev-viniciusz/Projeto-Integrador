package modelo;

public final class Produto {

    private final int id;
    private String nome;
    private String descricao;
    private String categoria;

    public Produto(int id, String nome, String descricao, String categoria) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID deve ser maior que zero.");
        }

        this.id = id;
        atualizar(nome, descricao, categoria);
    }

    public void atualizar(String nome, String descricao, String categoria) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }

        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Informe a categoria do produto.");
        }

        this.nome = nome.strip();
        this.descricao = descricao == null ? "" : descricao.strip();
        this.categoria = categoria.strip();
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

    public String getCategoria() {
        return categoria;
    }
}