package repositorio;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import modelo.ItemSolicitacao;
import modelo.Produto;
import modelo.SolicitacaoCompra;
import modelo.StatusSolicitacao;

public class SolicitacaoCompraRepositorio {

    private final Path caminhoArquivo = Path.of("dados", "solicitacoes.txt");
    private final ProdutoRepositorio produtoRepo = new ProdutoRepositorio();

    public void salvar(SolicitacaoCompra solicitacao) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }

            // Formato do cabeçalho da solicitação:
            // ID;DATA_CRIACAO;DESCRICAO;STATUS;QTD_ITENS
            StringBuilder sb = new StringBuilder();
            sb.append(solicitacao.getId()).append(";")
                    .append(solicitacao.getDataCriacao()).append(";")
                    .append(solicitacao.getDescricao()).append(";")
                    .append(solicitacao.getStatus() != null ? solicitacao.getStatus().name() : "").append(";")
                    .append(solicitacao.getItens().size()).append(";");

            // Gravação dos itens na mesma linha:
            // ID_PRODUTO;QUANTIDADE
            for (ItemSolicitacao item : solicitacao.getItens()) {
                sb.append(item.getProduto() != null ? item.getProduto().getId() : "").append(";")
                        .append(item.getQuantidade()).append(";");
            }
            sb.append("\n");

            Files.writeString(
                    caminhoArquivo,
                    sb.toString(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Erro ao salvar solicitação de compra: " + e.getMessage());
        }
    }

    public void salvarTodas(List<SolicitacaoCompra> solicitacoes) {
        List<String> linhas = new ArrayList<>();

        for (SolicitacaoCompra solicitacao : solicitacoes) {
            String descricao = solicitacao.getDescricao();

            if (descricao == null || descricao.contains(";")
                    || descricao.contains("\n") || descricao.contains("\r")) {
                throw new IllegalArgumentException(
                        "Preencha a descrição em uma linha e sem ponto e vírgula.");
            }

            StringBuilder linha = new StringBuilder();
            linha.append(solicitacao.getId()).append(';')
                    .append(solicitacao.getDataCriacao()).append(';')
                    .append(descricao).append(';')
                    .append(solicitacao.getStatus().name()).append(';')
                    .append(solicitacao.getItens().size()).append(';');

            for (ItemSolicitacao item : solicitacao.getItens()) {
                Produto produto = item.getProduto();

                if (produto == null) {
                    throw new IllegalArgumentException("A solicitação tem um item sem produto.");
                }

                linha.append(produto.getId()).append(';')
                        .append(item.getQuantidade()).append(';');
            }

            linhas.add(linha.toString());
        }

        try {
            Path pasta = Files.createDirectories(caminhoArquivo.getParent());
            Path temporario = Files.createTempFile(pasta, "solicitacoes-", ".tmp");

            try {
                Files.write(temporario, linhas);
                Files.move(temporario, caminhoArquivo,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporario);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível salvar as solicitações.", e);
        }
    }

    public List<SolicitacaoCompra> carregarTodas() {
        List<SolicitacaoCompra> lista = new ArrayList<>();

        if (Files.notExists(caminhoArquivo)) {
            return lista;
        }

        // Carrega os produtos para associar os objetos pelo ID
        List<Produto> produtos = produtoRepo.carregarTodos();

        try {
            List<String> linhas = Files.readAllLines(caminhoArquivo);
            for (String linha : linhas) {
                if (!linha.trim().isEmpty()) {
                    String[] partes = linha.split(";");
                    if (partes.length >= 5) {
                        Integer id = Integer.parseInt(partes[0]);
                        LocalDate dataCriacao = LocalDate.parse(partes[1]);
                        String descricao = partes[2];
                        StatusSolicitacao status = StatusSolicitacao.valueOf(partes[3]);
                        int qtdItens = Integer.parseInt(partes[4]);

                        SolicitacaoCompra solicitacao = new SolicitacaoCompra();
                        solicitacao.setId(id);
                        solicitacao.setDataCriacao(dataCriacao);
                        solicitacao.setDescricao(descricao);
                        solicitacao.setStatus(status);

                        // Lê os itens salvos na linha
                        int indiceAtual = 5;
                        for (int i = 0; i < qtdItens; i++) {
                            if (indiceAtual + 1 < partes.length) {
                                Integer idProduto = Integer.parseInt(partes[indiceAtual]);
                                double quantidade = Double.parseDouble(partes[indiceAtual + 1]);

                                // Busca o Produto correspondente usando Objects.equals (seguro contra nulos e tipos Integer/int)
                                Produto produtoEncontrado = null;
                                for (Produto p : produtos) {
                                    if (Objects.equals(p.getId(), idProduto)) {
                                        produtoEncontrado = p;
                                        break;
                                    }
                                }

                                if (produtoEncontrado != null) {
                                    ItemSolicitacao item = new ItemSolicitacao(produtoEncontrado, quantidade);
                                    solicitacao.adicionarItem(item);
                                }

                                indiceAtual += 2;
                            }
                        }

                        lista.add(solicitacao);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler solicitações de compra: " + e.getMessage());
        }

        return lista;
    }
}
