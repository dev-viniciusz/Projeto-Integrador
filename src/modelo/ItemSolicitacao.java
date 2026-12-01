package modelo;

public class ItemSolicitacao {

    private Produto produto;
    private double quantidade;

    // Construtor padrão
    public ItemSolicitacao() {}

    // Construtor parametrizado
    public ItemSolicitacao(Produto produto, double quantidade) {
        this.produto = produto;
        setQuantidade(quantidade);
    }

    // Getters e Setters com Validação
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
            System.out.println("A quantidade não pode ser negativa!");
        }
    }
}