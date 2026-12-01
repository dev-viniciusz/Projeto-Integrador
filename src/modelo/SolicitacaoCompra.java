package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SolicitacaoCompra {

    private Integer id;
    private LocalDate dataCriacao;
    private String descricao;
    private StatusSolicitacao status;
    private List<ItemSolicitacao> itens;

    // Construtor padrão (obrigatório para o repositório instanciar a classe vazia)
    public SolicitacaoCompra() {
        this.itens = new ArrayList<>();
        this.dataCriacao = LocalDate.now();
        this.status = StatusSolicitacao.ABERTA;
    }

    // Construtor parametrizado
    public SolicitacaoCompra(Integer id, String descricao) {
        this();
        this.id = id;
        this.descricao = descricao;
    }

    // Métodos para manipulação da lista de itens
    public void adicionarItem(ItemSolicitacao item) {
        if (item != null) {
            this.itens.add(item);
        }
    }

    public void removerItem(ItemSolicitacao item) {
        this.itens.remove(item);
    }

    public double calcularQuantidadeDeItens() {
        double total = 0;
        for (ItemSolicitacao item : itens) {
            total += item.getQuantidade();
        }
        return total;
    }

    // Getters e Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    public void setStatus(StatusSolicitacao status) {
        this.status = status;
    }

    public List<ItemSolicitacao> getItens() {
        return itens;
    }

    public void setItens(List<ItemSolicitacao> itens) {
        this.itens = itens;
    }

    @Override
    public String toString() {
        return "#" + id + " - " + descricao + " (" + status + ")";
    }
}