package modelo;

public class ItemCotacao {

    private Produto produto;
    private double quantidade;
    private double precoUnitario;
    private double quantidadeMinimaDesconto;
    private double percentualDesconto; // Exemplo: 10.0 para 10%
    private Disponibilidade disponibilidade;

    // Construtor padrão
    public ItemCotacao() {
        this.disponibilidade = Disponibilidade.DISPONIVEL;
    }

    // Construtor parametrizado completo
    public ItemCotacao(Produto produto, double quantidade, double precoUnitario,
                       double quantidadeMinimaDesconto, double percentualDesconto,
                       Disponibilidade disponibilidade) {
        this.produto = produto;
        setQuantidade(quantidade);
        setPrecoUnitario(precoUnitario);
        setQuantidadeMinimaDesconto(quantidadeMinimaDesconto);
        setPercentualDesconto(percentualDesconto);
        this.disponibilidade = disponibilidade;
    }

    // Método para calcular o valor do desconto em reais
    public double calcularDesconto() {
        if (quantidadeMinimaDesconto > 0 && quantidade >= quantidadeMinimaDesconto) {
            double valorBruto = quantidade * precoUnitario;
            return valorBruto * (percentualDesconto / 100.0);
        }
        return 0.0;
    }

    // Método que calcula o subtotal (valor bruto menos o desconto)
    // Retorna double para alinhar com a classe Cotacao.java e eliminar erros do operador binary '+'
    public double calcularSubtotal() {
        double valorBruto = quantidade * precoUnitario;
        return valorBruto - calcularDesconto();
    }

    // Getters e Setters com Validações
    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public double getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(double quantidade) {
        if (quantidade >= 0) {
            this.quantidade = quantidade;
        } else {
            System.out.println("Quantidade não pode ser negativa!");
        }
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        if (precoUnitario >= 0) {
            this.precoUnitario = precoUnitario;
        } else {
            System.out.println("Preço unitário não pode ser negativo!");
        }
    }

    public double getQuantidadeMinimaDesconto() {
        return quantidadeMinimaDesconto;
    }

    public void setQuantidadeMinimaDesconto(double quantidadeMinimaDesconto) {
        if (quantidadeMinimaDesconto >= 0) {
            this.quantidadeMinimaDesconto = quantidadeMinimaDesconto;
        } else {
            System.out.println("Quantidade mínima de desconto não pode ser negativa!");
        }
    }

    public double getPercentualDesconto() {
        return percentualDesconto;
    }

    public void setPercentualDesconto(double percentualDesconto) {
        if (percentualDesconto >= 0 && percentualDesconto <= 100) {
            this.percentualDesconto = percentualDesconto;
        } else {
            System.out.println("Percentual de desconto inválido!");
        }
    }

    public Disponibilidade getDisponibilidade() {
        return disponibilidade;
    }
}