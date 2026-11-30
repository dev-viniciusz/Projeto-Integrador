package repositorio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.Produto;

public final class ProdutoRepositorio {

    private final Path arquivo;

    public ProdutoRepositorio() {
        this(Path.of("produtos.txt"));
    }

    public ProdutoRepositorio(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath();
    }

    public Produto cadastrar(String nome, String descricao,
                             String unidadeMedida) throws IOException {
        List<Produto> produtos = carregar();

        int maiorId = produtos.stream()
                .mapToInt(Produto::getId)
                .max()
                .orElse(0);

        Produto produto = new Produto(
                Math.incrementExact(maiorId), nome, descricao, unidadeMedida);

        produtos.add(produto);
        salvar(produtos);

        return produto;
    }

    public List<Produto> listar() throws IOException {
        return List.copyOf(carregar());
    }

    public Optional<Produto> buscarPorId(int id) throws IOException {
        return listar().stream()
                .filter(produto -> produto.getId() == id)
                .findFirst();
    }

    public void atualizar(Produto produto) throws IOException {
        List<Produto> produtos = carregar();

        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getId() == produto.getId()) {
                produtos.set(i, produto);
                salvar(produtos);
                return;
            }
        }

        throw new IllegalArgumentException("Produto não encontrado.");
    }

    private List<Produto> carregar() throws IOException {
        List<String> linhas;

        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return new ArrayList<>();
        }

        List<Produto> produtos = new ArrayList<>();

        for (int i = 0; i < linhas.size(); i++) {
            String[] campos = linhas.get(i).split("\t", -1);

            if (campos.length != 4) {
                throw new IOException("Formato inválido na linha " + (i + 1) + ".");
            }

            try {
                produtos.add(new Produto(
                        Integer.parseInt(campos[0]),
                        campos[1],
                        campos[2],
                        campos[3]
                ));
            } catch (IllegalArgumentException e) {
                throw new IOException("Dados inválidos na linha " + (i + 1) + ".", e);
            }
        }

        return produtos;
    }

    private void salvar(List<Produto> produtos) throws IOException {
        List<String> linhas = new ArrayList<>();

        for (Produto produto : produtos) {
            linhas.add(String.join("\t",
                    Integer.toString(produto.getId()),
                    campoDoArquivo(produto.getNome()),
                    campoDoArquivo(produto.getDescricao()),
                    campoDoArquivo(produto.getUnidadeMedida())
            ));
        }

        Path temporario = Files.createTempFile(arquivo.getParent(), "produtos-", ".tmp");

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

    private String campoDoArquivo(String valor) {
        if (valor.contains("\t") || valor.contains("\n") || valor.contains("\r")) {
            throw new IllegalArgumentException(
                    "Preencha os campos em uma única linha, sem tabulações.");
        }

        return valor;
    }
}