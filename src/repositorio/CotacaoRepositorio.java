package repositorio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import modelo.Cotacao;
import modelo.Fornecedor;
import modelo.ItemCotacao;
import modelo.SolicitacaoCompra;

public class CotacaoRepositorio {

    private final Path caminhoArquivo = Path.of("dados", "cotacoes.txt");
    private final FornecedorRepositorio fornecedorRepo = new FornecedorRepositorio();
    private final SolicitacaoCompraRepositorio solicitacaoRepo = new SolicitacaoCompraRepositorio();

    public void salvar(Cotacao cotacao) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }

            // Formato do cabeçalho da cotação:
            // ID;ID_FORNECEDOR;ID_SOLICITACAO;DATA_EMISSAO;VALOR_FRETE;QTD_ITENS
            StringBuilder sb = new StringBuilder();
            sb.append(cotacao.getId()).append(";")
              .append(cotacao.getFornecedor() != null ? cotacao.getFornecedor().getId() : "").append(";")
              .append(cotacao.getSolicitacaoCompra() != null ? cotacao.getSolicitacaoCompra().getId() : "").append(";")
              .append(cotacao.getDataEmissao()).append(";")
              .append(cotacao.getValorFrete()).append(";")
              .append(cotacao.getItens().size()).append(";");

            // Gravação dos itens na mesma linha (sem descontos):
            // ID_ITEM;ID_COTACAO;ID_PRODUTO;QUANTIDADE;PRECO_UNITARIO
            for (ItemCotacao item : cotacao.getItens()) {
                sb.append(item.getId()).append(";")
                  .append(cotacao.getId()).append(";")
                  .append(item.getProdutoId()).append(";")
                  .append(item.getQuantidade()).append(";")
                  .append(item.getPrecoUnitario()).append(";");
            }
            sb.append("\n");

            Files.writeString(
                caminhoArquivo,
                sb.toString(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Erro ao salvar cotacao: " + e.getMessage());
        }
    }

    public List<Cotacao> carregarTodas() {
        List<Cotacao> lista = new ArrayList<>();

        if (Files.notExists(caminhoArquivo)) {
            return lista;
        }

        List<Fornecedor> fornecedores = fornecedorRepo.carregarTodos();
        List<SolicitacaoCompra> solicitacoes = solicitacaoRepo.carregarTodas();

        try {
            List<String> linhas = Files.readAllLines(caminhoArquivo);
            for (String linha : linhas) {
                if (!linha.trim().isEmpty()) {
                    String[] partes = linha.split(";");
                    
                    // 6 campos de cabeçalho: 0:ID, 1:Fornecedor, 2:Solicitação, 3:Data, 4:Frete, 5:QtdItens
                    if (partes.length >= 6) {
                        Integer id = Integer.parseInt(partes[0]);
                        Integer idFornecedor = Integer.parseInt(partes[1]);
                        Integer idSolicitacao = Integer.parseInt(partes[2]);
                        double valorFrete = Double.parseDouble(partes[4]);
                        int qtdItens = Integer.parseInt(partes[5]);

                        Fornecedor fornecedorEncontrado = null;
                        for (Fornecedor f : fornecedores) {
                            if (Objects.equals(f.getId(), idFornecedor)) {
                                fornecedorEncontrado = f;
                                break;
                            }
                        }

                        SolicitacaoCompra solicitacaoEncontrada = null;
                        for (SolicitacaoCompra s : solicitacoes) {
                            if (Objects.equals(s.getId(), idSolicitacao)) {
                                solicitacaoEncontrada = s;
                                break;
                            }
                        }

                        Cotacao cotacao = new Cotacao(id, fornecedorEncontrado, solicitacaoEncontrada, valorFrete);

                        // Itens começam a partir do índice 6
                        int indiceAtual = 6;
                        for (int i = 0; i < qtdItens; i++) {
                            if (indiceAtual + 4 < partes.length) {
                                int idItem = Integer.parseInt(partes[indiceAtual]);
                                int idCotacao = Integer.parseInt(partes[indiceAtual + 1]);
                                int idProduto = Integer.parseInt(partes[indiceAtual + 2]);
                                int quantidade = Integer.parseInt(partes[indiceAtual + 3]);
                                double precoUnitario = Double.parseDouble(partes[indiceAtual + 4]);

                                ItemCotacao item = new ItemCotacao(
                                    idItem, idCotacao, idProduto, 
                                    quantidade, precoUnitario
                                );
                                cotacao.adicionarItem(item);

                                indiceAtual += 5;
                            }
                        }

                        lista.add(cotacao);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler cotacoes: " + e.getMessage());
        }

        return lista;
    }
}