package modelo;

import java.time.LocalDate;

public final class SolicitacaoCompra {

    private final int id;
    private int produtoId;
    private int quantidade;
    private LocalDate dataCriacao;

    public SolicitacaoCompra(int id, int produtoId, int quantidade, LocalDate dataCriacao, String observacao) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID da solicitação deve ser maior que zero.");
        }

        this.id = id;
        atualizar(produtoId, quantidade, dataCriacao, observacao);
    }

    // Construtor utilitário sem observação (repassa texto vazio)
    public SolicitacaoCompra(int id, int produtoId, int quantidade, LocalDate dataCriacao) {
        this(id, produtoId, quantidade, dataCriacao, "");
    }

    public void atualizar(int produtoId, int quantidade, LocalDate dataCriacao, String observacao) {
        if (produtoId <= 0) {
            throw new IllegalArgumentException("Selecione um produto válido para a solicitação.");
        }

        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade solicitada deve ser maior que zero.");
        }

        if (observacao != null && observacao.contains(";")) {
            throw new IllegalArgumentException("O caractere ';' não é permitido no campo de observação.");
        }

        this.produtoId = produtoId;
        this.quantidade = quantidade;
        this.dataCriacao = (dataCriacao == null) ? LocalDate.now() : dataCriacao;
    }

    public int getId() {
        return id;
    }

    public int getProdutoId() {
        return produtoId;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    @Override
    public String toString() {
        return "#" + id + " - Produto ID: " + produtoId + " (Qtd: " + quantidade + ")";
    }
}