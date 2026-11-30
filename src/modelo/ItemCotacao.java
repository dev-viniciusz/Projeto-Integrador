package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ItemCotacao {

    private final Produto produto;
    private final int quantidade;
    private final BigDecimal precoUnitario;
    private final int quantidadeMinimaDesconto;
    private final BigDecimal percentualDesconto;
    private final Disponibilidade disponibilidade;

    public ItemCotacao(Produto produto, int quantidade,
                       BigDecimal precoUnitario, int quantidadeMinimaDesconto,
                       BigDecimal percentualDesconto, Disponibilidade disponibilidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Selecione o produto da cotação.");
        }

        if (disponibilidade == null) {
            throw new IllegalArgumentException("Informe a disponibilidade do produto.");
        }

        if (disponibilidade == Disponibilidade.INDISPONIVEL) {
            if (quantidade != 0) {
                throw new IllegalArgumentException("Use quantidade zero para um produto indisponível.");
            }
        } else if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade oferecida deve ser maior que zero.");
        }

        if (precoUnitario == null || precoUnitario.signum() < 0 || precoUnitario.scale() > 2) {
            throw new IllegalArgumentException(
                    "Informe um preço unitário igual ou maior que zero, com até duas casas decimais.");
        }

        if (percentualDesconto == null || percentualDesconto.signum() < 0
                || percentualDesconto.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("O percentual de desconto deve estar entre 0 e 100.");
        }

        if (quantidadeMinimaDesconto < 0
                || (percentualDesconto.signum() > 0 && quantidadeMinimaDesconto == 0)) {
            throw new IllegalArgumentException("Para aplicar desconto, informe uma quantidade mínima maior que zero.");
        }

        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.quantidadeMinimaDesconto = quantidadeMinimaDesconto;
        this.percentualDesconto = percentualDesconto;
        this.disponibilidade = disponibilidade;
    }

    public BigDecimal calcularSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public BigDecimal calcularDesconto() {
        if (quantidade < quantidadeMinimaDesconto) {
            return BigDecimal.ZERO;
        }

        return calcularSubtotal()
                .multiply(percentualDesconto)
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidadeMinimaDesconto() {
        return quantidadeMinimaDesconto;
    }

    public BigDecimal getPercentualDesconto() {
        return percentualDesconto;
    }

    public Disponibilidade getDisponibilidade() {
        return disponibilidade;
    }
}