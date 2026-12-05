package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Cotacao {

    private Integer id;
    private Fornecedor fornecedor;
    private SolicitacaoCompra solicitacaoCompra;
    private LocalDate dataEmissao;
    private double valorFrete;
    private List<ItemCotacao> itens;

    public Cotacao() {
        this.itens = new ArrayList<>();
        this.dataEmissao = LocalDate.now();
    }

    // Construtor utilizado pelo CotacaoRepositorio
    public Cotacao(Integer id, Fornecedor fornecedor, SolicitacaoCompra solicitacaoCompra, double valorFrete) {
        this();
        
        if (valorFrete < 0) {
            throw new IllegalArgumentException("O valor do frete não pode ser negativo.");
        }

        this.id = id;
        this.fornecedor = fornecedor;
        this.solicitacaoCompra = solicitacaoCompra;
        this.valorFrete = valorFrete;
    }

    public void adicionarItem(ItemCotacao item) {
        if (item != null) {
            this.itens.add(item);
        }
    }

    public double calcularTotal() {
        double somaSubtotais = 0.0;
        for (ItemCotacao item : itens) {
            somaSubtotais += item.getSubtotal(); // Corrigido de calcularSubtotal() para getSubtotal()
        }
        return somaSubtotais + valorFrete;
    }

    // Getters e Setters com validações
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Fornecedor getFornecedor() { return fornecedor; }
    public void setFornecedor(Fornecedor fornecedor) { this.fornecedor = fornecedor; }

    public SolicitacaoCompra getSolicitacaoCompra() { return solicitacaoCompra; }
    public void setSolicitacaoCompra(SolicitacaoCompra solicitacaoCompra) { this.solicitacaoCompra = solicitacaoCompra; }

    public LocalDate getDataEmissao() { return dataEmissao; }
    public void setDataEmissao(LocalDate dataEmissao) { this.dataEmissao = dataEmissao; }

    public double getValorFrete() { return valorFrete; }
    public void setValorFrete(double valorFrete) {
        if (valorFrete < 0) {
            throw new IllegalArgumentException("O valor do frete não pode ser negativo.");
        }
        this.valorFrete = valorFrete;
    }

    public List<ItemCotacao> getItens() { return itens; }
    public void setItens(List<ItemCotacao> itens) {
        this.itens = (itens != null) ? itens : new ArrayList<>();
    }
}