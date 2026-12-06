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
import modelo.SolicitacaoCompra;

public class SolicitacaoCompraRepositorio {

    private final Path caminhoArquivo = Path.of("dados", "solicitacoes.txt");

    public void salvar(SolicitacaoCompra solicitacao) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }

            // Formato de gravação: ID;PRODUTO_ID;QUANTIDADE;DATA_CRIACAO
            String linha = solicitacao.getId() + ";"
                    + solicitacao.getProdutoId() + ";"
                    + solicitacao.getQuantidade() + ";"
                    + solicitacao.getDataCriacao() + "\n";

            Files.writeString(
                    caminhoArquivo,
                    linha,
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
            String linha = solicitacao.getId() + ";"
                    + solicitacao.getProdutoId() + ";"
                    + solicitacao.getQuantidade() + ";"
                    + solicitacao.getDataCriacao();

            linhas.add(linha);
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

        try {
            List<String> linhas = Files.readAllLines(caminhoArquivo);
            for (String linha : linhas) {
                if (!linha.trim().isEmpty()) {
                    String[] partes = linha.split(";");
                    if (partes.length >= 4) {
                        int id = Integer.parseInt(partes[0].trim());
                        int produtoId = Integer.parseInt(partes[1].trim());
                        int quantidade = Integer.parseInt(partes[2].trim());
                        LocalDate dataCriacao = LocalDate.parse(partes[3].trim());

                        lista.add(new SolicitacaoCompra(id, produtoId, quantidade, dataCriacao));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Erro ao ler solicitações de compra: " + e.getMessage());
        }

        return lista;
    }
}