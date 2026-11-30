package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class Cotacao {

    private final int id;
    private final Fornecedor fornecedor;
    private final SolicitacaoCompra solicitacaoCompra;
    private final LocalDate dataEmissao;
    private final int prazoEntregaDias;
    private final BigDecimal valorFrete;
    private final List<ItemCotacao> itens = new ArrayList<>();

    public Cotacao(int id, Fornecedor fornecedor,
                   SolicitacaoCompra solicitacaoCompra, LocalDate dataEmissao,
                   int prazoEntregaDias, BigDecimal valorFrete) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID deve ser maior que zero.");
        }

        if (fornecedor == null) {
            throw new IllegalArgumentException("Selecione o fornecedor da cotação.");
        }

        if (solicitacaoCompra == null) {
            throw new IllegalArgumentException("Selecione a solicitação de compra.");
        }

        if (dataEmissao == null) {
            throw new IllegalArgumentException("Informe a data de emissão.");
        }

        if (prazoEntregaDias < 0) {
            throw new IllegalArgumentException("O prazo de entrega não pode ser negativo.");
        }

        if (valorFrete == null || valorFrete.signum() < 0) {
            throw new IllegalArgumentException("Informe um frete igual ou maior que zero.");
        }

        this.id = id;
        this.fornecedor = fornecedor;
        this.solicitacaoCompra = solicitacaoCompra;
        this.dataEmissao = dataEmissao;
        this.prazoEntregaDias = prazoEntregaDias;
        this.valorFrete = valorFrete;
    }

    public void adicionarItem(ItemCotacao item) {
        if (item == null) {
            throw new IllegalArgumentException("Informe o item da cotação.");
        }

        int idProduto = item.getProduto().getId();

        boolean produtoSolicitado = solicitacaoCompra.getItens().stream()
                .anyMatch(itemSolicitado -> itemSolicitado.getProduto().getId() == idProduto);

        if (!produtoSolicitado) {
            throw new IllegalArgumentException("Esse produto não faz parte da solicitação.");
        }

        for (ItemCotacao itemExistente : itens) {
            if (itemExistente.getProduto().getId() == idProduto) {
                throw new IllegalArgumentException("Esse produto já está na cotação.");
            }
        }

        itens.add(item);
    }

    public BigDecimal calcularTotal() {
        BigDecimal total = valorFrete;

        for (ItemCotacao item : itens) {
            BigDecimal valorComDesconto = item.calcularSubtotal()
                    .subtract(item.calcularDesconto());

            total = total.add(valorComDesconto);
        }

        return total;
    }

    public int getId() {
        return id;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public SolicitacaoCompra getSolicitacaoCompra() {
        return solicitacaoCompra;
    }

    public LocalDate getDataEmissao() {
        return dataEmissao;
    }

    public int getPrazoEntregaDias() {
        return prazoEntregaDias;
    }

    public BigDecimal getValorFrete() {
        return valorFrete;
    }

    public List<ItemCotacao> getItens() {
        return List.copyOf(itens);
    }
}