package repositorio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import modelo.Cotacao;
import modelo.Disponibilidade;
import modelo.Fornecedor;
import modelo.ItemCotacao;
import modelo.Produto;
import modelo.SolicitacaoCompra;

public class CotacaoRepositorio {

    private final Path caminhoArquivo = Path.of("dados", "cotacoes.txt");
    private final FornecedorRepositorio fornecedorRepo = new FornecedorRepositorio();
    private final SolicitacaoCompraRepositorio solicitacaoRepo = new SolicitacaoCompraRepositorio();
    private final ProdutoRepositorio produtoRepo = new ProdutoRepositorio();

    public void salvar(Cotacao cotacao) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }

            // Formato do cabeçalho da cotação:
            // ID;ID_FORNECEDOR;ID_SOLICITACAO;DATA_EMISSAO;PRAZO_DIAS;VALOR_FRETE;QTD_ITENS
            StringBuilder sb = new StringBuilder();
            sb.append(cotacao.getId()).append(";")
              .append(cotacao.getFornecedor() != null ? cotacao.getFornecedor().getId() : "").append(";")
              .append(cotacao.getSolicitacaoCompra() != null ? cotacao.getSolicitacaoCompra().getId() : "").append(";")
              .append(cotacao.getDataEmissao()).append(";")
              .append(cotacao.getPrazoEntregaDias()).append(";")
              .append(cotacao.getValorFrete()).append(";")
              .append(cotacao.getItens().size()).append(";");

            // Gravação dos itens na mesma linha:
            // ID_PRODUTO;QUANTIDADE;PRECO_UNITARIO;QTD_MIN_DESC;PERC_DESC;DISPONIBILIDADE
            for (ItemCotacao item : cotacao.getItens()) {
                sb.append(item.getProduto() != null ? item.getProduto().getId() : "").append(";")
                  .append(item.getQuantidade()).append(";")
                  .append(item.getPrecoUnitario()).append(";")
                  .append(item.getQuantidadeMinimaDesconto()).append(";")
                  .append(item.getPercentualDesconto()).append(";")
                  .append(item.getDisponibilidade().name()).append(";");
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

        // Carrega as listas de referência para vincular os objetos (Fornecedor, Produto, Solicitação)
        List<Fornecedor> fornecedores = fornecedorRepo.carregarTodos();
        List<SolicitacaoCompra> solicitacoes = solicitacaoRepo.carregarTodas();
        List<Produto> produtos = produtoRepo.carregarTodos();

        try {
            List<String> linhas = Files.readAllLines(caminhoArquivo);
            for (String linha : linhas) {
                if (!linha.trim().isEmpty()) {
                    String[] partes = linha.split(";");
                    if (partes.length >= 7) {
                        Integer id = Integer.parseInt(partes[0]);
                        Integer idFornecedor = Integer.parseInt(partes[1]);
                        Integer idSolicitacao = Integer.parseInt(partes[2]);
                        // partes[3] = dataEmissao (LocalDate)
                        int prazoEntregaDias = Integer.parseInt(partes[4]);
                        double valorFrete = Double.parseDouble(partes[5]);
                        int qtdItens = Integer.parseInt(partes[6]);

                        // 1. Busca o Fornecedor correspondente usando Objects.equals
                        Fornecedor fornecedorEncontrado = null;
                        for (Fornecedor f : fornecedores) {
                            if (Objects.equals(f.getId(), idFornecedor)) {
                                fornecedorEncontrado = f;
                                break;
                            }
                        }

                        // 2. Busca a Solicitação de Compra correspondente usando Objects.equals
                        SolicitacaoCompra solicitacaoEncontrada = null;
                        for (SolicitacaoCompra s : solicitacoes) {
                            if (Objects.equals(s.getId(), idSolicitacao)) {
                                solicitacaoEncontrada = s;
                                break;
                            }
                        }

                        Cotacao cotacao = new Cotacao(id, fornecedorEncontrado, solicitacaoEncontrada, prazoEntregaDias, valorFrete);

                        // Lê cada item da cotação armazenado na linha
                        int indiceAtual = 7;
                        for (int i = 0; i < qtdItens; i++) {
                            if (indiceAtual + 5 < partes.length) {
                                Integer idProduto = Integer.parseInt(partes[indiceAtual]);
                                double quantidade = Double.parseDouble(partes[indiceAtual + 1]);
                                double precoUnitario = Double.parseDouble(partes[indiceAtual + 2]);
                                double qtdMinDesc = Double.parseDouble(partes[indiceAtual + 3]);
                                double percDesc = Double.parseDouble(partes[indiceAtual + 4]);
                                Disponibilidade disp = Disponibilidade.valueOf(partes[indiceAtual + 5]);

                                // 3. Busca o Produto do Item pelo ID usando Objects.equals
                                Produto produtoEncontrado = null;
                                for (Produto p : produtos) {
                                    if (Objects.equals(p.getId(), idProduto)) {
                                        produtoEncontrado = p;
                                        break;
                                    }
                                }

                                ItemCotacao item = new ItemCotacao(
                                    produtoEncontrado, quantidade, precoUnitario, 
                                    qtdMinDesc, percDesc, disp
                                );
                                cotacao.adicionarItem(item);

                                indiceAtual += 6;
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