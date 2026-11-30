package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SolicitacaoCompra {

    private final int id;
    private final LocalDate dataCriacao;
    private final String descricao;
    private StatusSolicitacao status;
    private final List<ItemSolicitacao> itens = new ArrayList<>();

    public SolicitacaoCompra(int id, String descricao) {
        this(id, LocalDate.now(), descricao, StatusSolicitacao.ABERTA);
    }

    public SolicitacaoCompra(int id, LocalDate dataCriacao, String descricao,
                             StatusSolicitacao status) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID deve ser maior que zero.");
        }

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Informe a descrição da solicitação.");
        }

        this.id = id;
        this.dataCriacao = Objects.requireNonNull(dataCriacao, "Informe a data de criação.");
        this.descricao = descricao.strip();
        this.status = Objects.requireNonNull(status, "Informe o status da solicitação.");
    }

    public void adicionarItem(ItemSolicitacao item) {
        Objects.requireNonNull(item, "Informe o item da solicitação.");
        int idProduto = item.getProduto().getId();

        for (ItemSolicitacao itemExistente : itens) {
            if (itemExistente.getProduto().getId() == idProduto) {
                throw new IllegalArgumentException("Esse produto já está na solicitação.");
            }
        }

        itens.add(item);
    }

    public boolean removerItem(int idProduto) {
        return itens.removeIf(item -> item.getProduto().getId() == idProduto);
    }

    public int calcularQuantidadeDeItens() {
        return itens.size();
    }

    public void alterarStatus(StatusSolicitacao novoStatus) {
        this.status = Objects.requireNonNull(novoStatus, "Informe o novo status.");
    }

    public int getId() {
        return id;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    public List<ItemSolicitacao> getItens() {
        return List.copyOf(itens);
    }
}