package repositorio;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import modelo.Produto;
import modelo.Categoria;

public class ProdutoRepositorio {

    private final Path caminhoArquivo = Path.of("dados", "produtos.txt");

    public void salvar(Produto produto) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }

            // Formato de gravação: ID;NOME;DESCRICAO;CATEGORIA;PRECO_UNITARIO;FORNECEDOR_ID
            String linha = produto.getId() + ";"
                    + produto.getNome() + ";"
                    + produto.getDescricao() + ";"
                    + produto.getCategoria().name() + ";"
                    + produto.getPrecoUnitario() + ";"
                    + produto.getFornecedorId() + "\n";

            Files.writeString(
                    caminhoArquivo,
                    linha,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Erro ao salvar produto: " + e.getMessage());
        }
    }

    public void salvarTodos(List<Produto> produtos) {
        List<String> linhas = new ArrayList<>();

        for (Produto produto : produtos) {
            String[] campos = {
                produto.getNome(),
                produto.getDescricao(),
                produto.getCategoria().name(),
                String.valueOf(produto.getPrecoUnitario()),
                String.valueOf(produto.getFornecedorId())
            };

            linhas.add(produto.getId() + ";" + String.join(";", campos));
        }

        try {
            Path pasta = Files.createDirectories(caminhoArquivo.getParent());
            Path temporario = Files.createTempFile(pasta, "produtos-", ".tmp");

            try {
                Files.write(temporario, linhas);
                Files.move(temporario, caminhoArquivo,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporario);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível salvar os produtos.", e);
        }
    }

    public List<Produto> carregarTodos() {
        List<Produto> lista = new ArrayList<>();

        if (Files.notExists(caminhoArquivo)) {
            return lista;
        }

        try {
            List<String> linhas = Files.readAllLines(caminhoArquivo);
            for (String linha : linhas) {
                if (!linha.trim().isEmpty()) {
                    String[] partes = linha.split(";");
                    if (partes.length >= 6) {
                        int id = Integer.parseInt(partes[0]);
                        String nome = partes[1];
                        String descricao = partes[2];
                        Categoria categoria = Categoria.valueOf(partes[3].trim());
                        double preco = Double.parseDouble(partes[4]);
                        int fornecedorId = Integer.parseInt(partes[5]);

                        lista.add(new Produto(id, nome, descricao, categoria, preco, fornecedorId));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Erro ao ler produtos: " + e.getMessage());
        }

        return lista;
    } 
}