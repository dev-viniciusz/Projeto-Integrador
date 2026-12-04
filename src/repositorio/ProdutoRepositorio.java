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

public class ProdutoRepositorio {

    private final Path caminhoArquivo = Path.of("dados", "produtos.txt");

    public void salvar(Produto produto) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }

            String linha = produto.getId() + ";"
                    + produto.getNome() + ";"
                    + produto.getCategoria() + ";"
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
                    if (partes.length >= 5) {
                        int id = Integer.parseInt(partes[0]);
                        String nome = partes[1];
                        String categoria = partes[2];
                        double preco = Double.parseDouble(partes[3]);
                        int fornecedorId = Integer.parseInt(partes[4]);

                        lista.add(new Produto(id, nome, categoria, preco, fornecedorId));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Erro ao ler produtos: " + e.getMessage());
        }

        return lista;
    }
}