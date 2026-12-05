package modelo;

public final class Produto {

    private final int id;
    private String nome;
    private String descricao;
    private Categoria categoria;
    private double precoUnitario;
    private int fornecedorId;

    public Produto(int id, String nome, String descricao, Categoria categoria, double precoUnitario, int fornecedorId) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID deve ser maior que zero.");
        }

        this.id = id;
        atualizar(nome, descricao, categoria, precoUnitario, fornecedorId);
    }

    public void atualizar(String nome, String descricao, Categoria categoria, double precoUnitario, int fornecedorId) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }
        
        if (nome.contains(";") || (descricao != null && descricao.contains(";"))) {
        throw new IllegalArgumentException("O caractere ';' não é permitido no nome ou na descrição.");
        }

        if (categoria == null) {
            throw new IllegalArgumentException("Selecione uma categoria válida para o produto.");
        }

        if (precoUnitario <= 0) {
            throw new IllegalArgumentException("O preço unitário deve ser maior que zero.");
        }

        if (fornecedorId <= 0) {
            throw new IllegalArgumentException("Selecione um fornecedor válido.");
        }

        this.nome = nome.strip();
        this.descricao = descricao == null ? "" : descricao.strip();
        this.categoria = categoria;
        this.precoUnitario = precoUnitario;
        this.fornecedorId = fornecedorId;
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

    public Categoria getCategoria() {
        return categoria;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public int getFornecedorId() {
        return fornecedorId;
    }

    @Override
    public String toString() {
        return nome + " (R$ " + String.format("%.2f", precoUnitario) + ")";
    }
}