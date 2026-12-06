package modelo;

import java.time.LocalDate;

public final class SolicitacaoCompra { 

    private final int id;
    private int produtoId;
    private int quantidade;
    private LocalDate dataCriacao;

    public SolicitacaoCompra(int id, int produtoId, int quantidade, LocalDate dataCriacao) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID da solicitação deve ser maior que zero.");
        }

        this.id = id;
        atualizar(produtoId, quantidade, dataCriacao);
    }


    public void atualizar(int produtoId, int quantidade, LocalDate dataCriacao) {
        if (produtoId <= 0) {
            throw new IllegalArgumentException("Selecione um produto válido para a solicitação.");
        }

        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade solicitada deve ser maior que zero.");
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
}