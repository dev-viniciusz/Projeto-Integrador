package modelo;

public final class ItemSolicitacao {

    private final Produto produto;
    private final int quantidade;

    public ItemSolicitacao(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Selecione o produto da solicitação.");
        }

        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        this.produto = produto;
        this.quantidade = quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public int calcularQuantidade() {
        return quantidade;
    }
}