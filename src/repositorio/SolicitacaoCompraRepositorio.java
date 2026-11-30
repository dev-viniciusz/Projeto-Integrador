package repositorio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

import modelo.ItemSolicitacao;
import modelo.Produto;
import modelo.SolicitacaoCompra;
import modelo.StatusSolicitacao;

public final class SolicitacaoCompraRepositorio {

    private final Path arquivo;
    private final ProdutoRepositorio produtoRepositorio;

    public SolicitacaoCompraRepositorio(ProdutoRepositorio produtoRepositorio) {
        this(Path.of("solicitacoes.txt"), produtoRepositorio);
    }

    public SolicitacaoCompraRepositorio(Path arquivo, ProdutoRepositorio produtoRepositorio) {
        this.arquivo = arquivo.toAbsolutePath();
        this.produtoRepositorio = produtoRepositorio;
    }

    public SolicitacaoCompra cadastrar(String descricao,
                                       List<ItemSolicitacao> itens) throws IOException {
        List<SolicitacaoCompra> solicitacoes = carregar();

        int maiorId = solicitacoes.stream()
                .mapToInt(SolicitacaoCompra::getId)
                .max()
                .orElse(0);

        SolicitacaoCompra solicitacao = new SolicitacaoCompra(
                Math.incrementExact(maiorId), descricao);

        for (ItemSolicitacao item : itens) {
            solicitacao.adicionarItem(item);
        }

        solicitacoes.add(solicitacao);
        salvar(solicitacoes);
        return solicitacao;
    }

    public List<SolicitacaoCompra> listar() throws IOException {
        return List.copyOf(carregar());
    }

    public Optional<SolicitacaoCompra> buscarPorId(int id) throws IOException {
        return listar().stream()
                .filter(solicitacao -> solicitacao.getId() == id)
                .findFirst();
    }

    public void atualizar(SolicitacaoCompra solicitacao) throws IOException {
        List<SolicitacaoCompra> solicitacoes = carregar();

        for (int i = 0; i < solicitacoes.size(); i++) {
            if (solicitacoes.get(i).getId() == solicitacao.getId()) {
                solicitacoes.set(i, solicitacao);
                salvar(solicitacoes);
                return;
            }
        }

        throw new IllegalArgumentException("Solicitação não encontrada.");
    }

    private List<SolicitacaoCompra> carregar() throws IOException {
        List<String> linhas;

        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return new ArrayList<>();
        }

        Map<Integer, Produto> produtosPorId = carregarProdutosPorId();
        List<SolicitacaoCompra> solicitacoes = new ArrayList<>();

        for (int i = 0; i < linhas.size(); i++) {
            try {
                solicitacoes.add(lerSolicitacao(linhas.get(i), produtosPorId));
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new IOException(
                        "Dados inválidos na linha " + (i + 1) + " de "
                                + arquivo.getFileName() + ". " + e.getMessage(), e);
            }
        }

        return solicitacoes;
    }

    private SolicitacaoCompra lerSolicitacao(String linha, Map<Integer, Produto> produtosPorId) {
        String[] campos = linha.split("\t", -1);

        if (campos.length != 5) {
            throw new IllegalArgumentException("A solicitação deve ter cinco campos.");
        }

        SolicitacaoCompra solicitacao = new SolicitacaoCompra(
                Integer.parseInt(campos[0]),
                LocalDate.parse(campos[1]),
                campos[3],
                StatusSolicitacao.valueOf(campos[2])
        );

        if (campos[4].isEmpty()) {
            return solicitacao;
        }

        for (String itemGravado : campos[4].split(",", -1)) {
            String[] dadosItem = itemGravado.split(":", -1);

            if (dadosItem.length != 2) {
                throw new IllegalArgumentException("Formato inválido no item da solicitação.");
            }

            int idProduto = Integer.parseInt(dadosItem[0]);
            int quantidade = Integer.parseInt(dadosItem[1]);
            Produto produto = produtosPorId.get(idProduto);

            if (produto == null) {
                throw new IllegalArgumentException("Produto de ID " + idProduto + " não encontrado.");
            }

            solicitacao.adicionarItem(new ItemSolicitacao(produto, quantidade));
        }

        return solicitacao;
    }

    private Map<Integer, Produto> carregarProdutosPorId() throws IOException {
        Map<Integer, Produto> produtosPorId = new HashMap<>();

        for (Produto produto : produtoRepositorio.listar()) {
            produtosPorId.put(produto.getId(), produto);
        }

        return produtosPorId;
    }

    private void salvar(List<SolicitacaoCompra> solicitacoes) throws IOException {
        Map<Integer, Produto> produtosPorId = carregarProdutosPorId();
        List<String> linhas = new ArrayList<>();

        for (SolicitacaoCompra solicitacao : solicitacoes) {
            String descricao = solicitacao.getDescricao();

            if (descricao.contains("\t") || descricao.contains("\n") || descricao.contains("\r")) {
                throw new IllegalArgumentException(
                        "Preencha a descrição em uma única linha, sem tabulações.");
            }

            StringJoiner itensGravados = new StringJoiner(",");

            for (ItemSolicitacao item : solicitacao.getItens()) {
                int idProduto = item.getProduto().getId();

                if (!produtosPorId.containsKey(idProduto)) {
                    throw new IllegalArgumentException(
                            "Cadastre o produto de ID " + idProduto + " antes de incluí-lo na solicitação.");
                }

                itensGravados.add(idProduto + ":" + item.calcularQuantidade());
            }

            linhas.add(String.join("\t",
                    Integer.toString(solicitacao.getId()),
                    solicitacao.getDataCriacao().toString(),
                    solicitacao.getStatus().name(),
                    descricao,
                    itensGravados.toString()
            ));
        }

        Path temporario = Files.createTempFile(arquivo.getParent(), "solicitacoes-", ".tmp");

        try {
            Files.write(temporario, linhas, StandardCharsets.UTF_8);

            try {
                Files.move(temporario, arquivo,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }
}