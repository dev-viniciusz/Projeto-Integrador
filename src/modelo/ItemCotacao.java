package modelo;

public class ItemCotacao {

    private int id;
    private int cotacaoId;
    private int produtoId;
    private int quantidade;
    private double precoUnitario;

    public ItemCotacao(int id, int cotacaoId, int produtoId, int quantidade, double precoUnitario) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (precoUnitario <= 0) {
            throw new IllegalArgumentException("O preço unitário deve ser maior que zero.");
        }

        this.id = id;
        this.cotacaoId = cotacaoId;
        this.produtoId = produtoId;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public double getSubtotal() {
        return quantidade * precoUnitario;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCotacaoId() { return cotacaoId; }
    public void setCotacaoId(int cotacaoId) { this.cotacaoId = cotacaoId; }

    public int getProdutoId() { return produtoId; }
    public void setProdutoId(int produtoId) { this.produtoId = produtoId; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { 
        if (quantidade <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        this.quantidade = quantidade; 
    }

    public double getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(double precoUnitario) { 
        if (precoUnitario <= 0) throw new IllegalArgumentException("O preço unitário deve ser maior que zero.");
        this.precoUnitario = precoUnitario; 
    }
}