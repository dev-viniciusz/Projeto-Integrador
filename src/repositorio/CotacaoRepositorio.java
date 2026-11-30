package repositorio;

import java.io.IOException;
import java.math.BigDecimal;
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
import java.util.StringJoiner;

import modelo.Cotacao;
import modelo.Disponibilidade;
import modelo.Fornecedor;
import modelo.ItemCotacao;
import modelo.ItemSolicitacao;
import modelo.Produto;
import modelo.SolicitacaoCompra;

public final class CotacaoRepositorio {

    private final Path arquivo;
    private final FornecedorRepositorio fornecedorRepositorio;
    private final SolicitacaoCompraRepositorio solicitacaoRepositorio;

    public CotacaoRepositorio(FornecedorRepositorio fornecedorRepositorio,
                               SolicitacaoCompraRepositorio solicitacaoRepositorio) {
        this(Path.of("cotacoes.txt"), fornecedorRepositorio, solicitacaoRepositorio);
    }

    public CotacaoRepositorio(Path arquivo,
                               FornecedorRepositorio fornecedorRepositorio,
                               SolicitacaoCompraRepositorio solicitacaoRepositorio) {
        this.arquivo = arquivo.toAbsolutePath();
        this.fornecedorRepositorio = fornecedorRepositorio;
        this.solicitacaoRepositorio = solicitacaoRepositorio;
    }

    public Cotacao cadastrar(int idFornecedor, int idSolicitacao, LocalDate dataEmissao,
                             int prazoEntregaDias, BigDecimal valorFrete,
                             List<ItemCotacao> itens) throws IOException {
        Fornecedor fornecedor = fornecedorRepositorio.buscarPorId(idFornecedor)
                .orElseThrow(() -> new IllegalArgumentException("Fornecedor não encontrado."));

        SolicitacaoCompra solicitacao = solicitacaoRepositorio.buscarPorId(idSolicitacao)
                .orElseThrow(() -> new IllegalArgumentException("Solicitação não encontrada."));

        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Inclua pelo menos um item na cotação.");
        }

        List<Cotacao> cotacoes = carregar();

        int maiorId = cotacoes.stream()
                .mapToInt(Cotacao::getId)
                .max()
                .orElse(0);

        Cotacao cotacao = new Cotacao(
                Math.incrementExact(maiorId), fornecedor, solicitacao,
                dataEmissao, prazoEntregaDias, valorFrete);

        for (ItemCotacao item : itens) {
            cotacao.adicionarItem(item);
        }

        cotacoes.add(cotacao);
        salvar(cotacoes);
        return cotacao;
    }

    public List<Cotacao> listar() throws IOException {
        return List.copyOf(carregar());
    }

    public List<Cotacao> listarPorSolicitacao(int idSolicitacao) throws IOException {
        return carregar().stream()
                .filter(cotacao -> cotacao.getSolicitacaoCompra().getId() == idSolicitacao)
                .toList();
    }

    public boolean existePorFornecedor(int idFornecedor) throws IOException {
        return carregar().stream()
                .anyMatch(cotacao -> cotacao.getFornecedor().getId() == idFornecedor);
    }

    private List<Cotacao> carregar() throws IOException {
        List<String> linhas;

        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return new ArrayList<>();
        }

        List<Cotacao> cotacoes = new ArrayList<>();

        if (linhas.isEmpty()) {
            return cotacoes;
        }

        Map<Integer, Fornecedor> fornecedoresPorId = new HashMap<>();
        for (Fornecedor fornecedor : fornecedorRepositorio.listar()) {
            fornecedoresPorId.put(fornecedor.getId(), fornecedor);
        }

        Map<Integer, SolicitacaoCompra> solicitacoesPorId = new HashMap<>();
        for (SolicitacaoCompra solicitacao : solicitacaoRepositorio.listar()) {
            solicitacoesPorId.put(solicitacao.getId(), solicitacao);
        }

        for (int i = 0; i < linhas.size(); i++) {
            try {
                cotacoes.add(lerCotacao(linhas.get(i), fornecedoresPorId, solicitacoesPorId));
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new IOException(
                        "Dados inválidos na linha " + (i + 1) + " de "
                                + arquivo.getFileName() + ". " + e.getMessage(), e);
            }
        }

        return cotacoes;
    }

    private Cotacao lerCotacao(String linha, Map<Integer, Fornecedor> fornecedoresPorId,
                               Map<Integer, SolicitacaoCompra> solicitacoesPorId) {
        String[] campos = linha.split("\t", -1);

        if (campos.length != 7 || campos[6].isEmpty()) {
            throw new IllegalArgumentException("A cotação deve ter sete campos e pelo menos um item.");
        }

        Fornecedor fornecedor = fornecedoresPorId.get(Integer.parseInt(campos[1]));
        SolicitacaoCompra solicitacao = solicitacoesPorId.get(Integer.parseInt(campos[2]));

        Cotacao cotacao = new Cotacao(
                Integer.parseInt(campos[0]),
                fornecedor,
                solicitacao,
                LocalDate.parse(campos[3]),
                Integer.parseInt(campos[4]),
                new BigDecimal(campos[5])
        );

        for (String itemGravado : campos[6].split(",", -1)) {
            cotacao.adicionarItem(lerItem(itemGravado, solicitacao));
        }

        return cotacao;
    }

    private ItemCotacao lerItem(String itemGravado, SolicitacaoCompra solicitacao) {
        String[] campos = itemGravado.split(":", -1);

        if (campos.length != 6) {
            throw new IllegalArgumentException("O item cotado deve ter seis campos.");
        }

        int idProduto = Integer.parseInt(campos[0]);

        Produto produto = solicitacao.getItens().stream()
                .map(ItemSolicitacao::getProduto)
                .filter(item -> item.getId() == idProduto)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "O produto de ID " + idProduto + " não está na solicitação."));

        return new ItemCotacao(
                produto,
                Integer.parseInt(campos[1]),
                new BigDecimal(campos[2]),
                Integer.parseInt(campos[3]),
                new BigDecimal(campos[4]),
                Disponibilidade.valueOf(campos[5])
        );
    }

    private void salvar(List<Cotacao> cotacoes) throws IOException {
        List<String> linhas = new ArrayList<>();

        for (Cotacao cotacao : cotacoes) {
            StringJoiner itensGravados = new StringJoiner(",");

            for (ItemCotacao item : cotacao.getItens()) {
                itensGravados.add(String.join(":",
                        Integer.toString(item.getProduto().getId()),
                        Integer.toString(item.getQuantidade()),
                        item.getPrecoUnitario().toPlainString(),
                        Integer.toString(item.getQuantidadeMinimaDesconto()),
                        item.getPercentualDesconto().toPlainString(),
                        item.getDisponibilidade().name()
                ));
            }

            linhas.add(String.join("\t",
                    Integer.toString(cotacao.getId()),
                    Integer.toString(cotacao.getFornecedor().getId()),
                    Integer.toString(cotacao.getSolicitacaoCompra().getId()),
                    cotacao.getDataEmissao().toString(),
                    Integer.toString(cotacao.getPrazoEntregaDias()),
                    cotacao.getValorFrete().toPlainString(),
                    itensGravados.toString()
            ));
        }

        Path temporario = Files.createTempFile(arquivo.getParent(), "cotacoes-", ".tmp");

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