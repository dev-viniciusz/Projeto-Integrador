package servico;

import java.util.ArrayList;
import java.util.List;
import modelo.Fornecedor;
import modelo.Produto;
import modelo.SolicitacaoCompra;
import repositorio.FornecedorRepositorio;
import repositorio.ProdutoRepositorio;

public class ComparadorCotacoes {

    private final ProdutoRepositorio produtoRepo = new ProdutoRepositorio();
    private final FornecedorRepositorio fornecedorRepo = new FornecedorRepositorio();

    // Classe auxiliar interna para transportar a linha montada para a Tela
    public static class LinhaCotacao {
        public String fornecedorNome;
        public String telefone;
        public String email;
        public String endereco;
        public double precoUnitario;
        public int quantidade;
        public double subtotal;
        public double frete;
        public double total;

        public LinhaCotacao(String fornecedorNome, String telefone, String email, String endereco,
                            double precoUnitario, int quantidade, double subtotal, double frete, double total) {
            this.fornecedorNome = fornecedorNome;
            this.telefone = telefone;
            this.email = email;
            this.endereco = endereco;
            this.precoUnitario = precoUnitario;
            this.quantidade = quantidade;
            this.subtotal = subtotal;
            this.frete = frete;
            this.total = total;
        }
    }

    public List<LinhaCotacao> gerarCotacoesParaSolicitacao(SolicitacaoCompra solicitacao) {
        List<LinhaCotacao> linhas = new ArrayList<>();
        if (solicitacao == null) return linhas;

        List<Produto> todosProdutos = produtoRepo.carregarTodos();
        List<Fornecedor> todosFornecedores = fornecedorRepo.carregarTodos();

        Produto produtoOriginal = todosProdutos.stream()
                .filter(p -> p.getId() == solicitacao.getProdutoId())
                .findFirst().orElse(null);

        if (produtoOriginal == null) return linhas;

        int quantidade = solicitacao.getQuantidade();

        for (Produto p : todosProdutos) {
            if (p.getNome().equalsIgnoreCase(produtoOriginal.getNome())) {
                Fornecedor f = todosFornecedores.stream()
                        .filter(forn -> forn.getId() == p.getFornecedorId())
                        .findFirst().orElse(null);

                if (f != null) {
                    double precoUnitario = p.getPrecoUnitario();
                    double subtotal = precoUnitario * quantidade;
                    double frete = f.getValorFrete();
                    double total = subtotal + frete;

                    linhas.add(new LinhaCotacao(
                        f.getNome(), f.getTelefone(), f.getEmail(), f.getEndereco(),
                        precoUnitario, quantidade, subtotal, frete, total
                    ));
                }
            }
        }
        return linhas;
    }

    public int identificarMenorPreco(List<Double> totais) {
        if (totais == null || totais.isEmpty()) return -1;
        int indiceMenor = 0;
        for (int i = 1; i < totais.size(); i++) {
            if (totais.get(i) < totais.get(indiceMenor)) {
                indiceMenor = i;
            }
        }
        return indiceMenor;
    }
}