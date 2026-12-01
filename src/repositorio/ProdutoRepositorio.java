package repositorio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

            // Formato do registo: ID;NOME;DESCRICAO;UNIDADE_MEDIDA
            String linha = produto.getId() + ";"
                         + produto.getNome() + ";"
                         + produto.getDescricao() + ";"
                         + produto.getUnidadeMedida() + "\n";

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
                    if (partes.length >= 4) {
                        Integer id = Integer.parseInt(partes[0]);
                        String nome = partes[1];
                        String descricao = partes[2];
                        String unidadeMedida = partes[3];

                        Produto p = new Produto(id, nome, descricao, unidadeMedida);
                        lista.add(p);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler produtos: " + e.getMessage());
        }

        return lista;
    }
}