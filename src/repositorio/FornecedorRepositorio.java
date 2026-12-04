package repositorio;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import modelo.Fornecedor;

public class FornecedorRepositorio {

    private final Path caminhoArquivo = Path.of("dados", "fornecedores.txt");

    public void salvar(Fornecedor fornecedor) {
        try {
            if (caminhoArquivo.getParent() != null) {
                Files.createDirectories(caminhoArquivo.getParent());
            }

            String linha = fornecedor.getId() + ";"
                    + fornecedor.getNome() + ";"
                    + fornecedor.getCnpj() + ";"
                    + fornecedor.getTelefone() + ";"
                    + fornecedor.getEmail() + ";"
                    + fornecedor.getEndereco() + ";"
                    + fornecedor.getValorFrete() + "\n";

            Files.writeString(
                    caminhoArquivo,
                    linha,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Erro ao salvar fornecedor: " + e.getMessage());
        }
    }

    public void salvarTodos(List<Fornecedor> fornecedores) {
        List<String> linhas = new ArrayList<>();

        for (Fornecedor fornecedor : fornecedores) {
            String[] campos = {
                fornecedor.getNome(),
                fornecedor.getCnpj(),
                fornecedor.getTelefone(),
                fornecedor.getEmail(),
                fornecedor.getEndereco(),
                String.valueOf(fornecedor.getValorFrete())
            };

            linhas.add(fornecedor.getId() + ";" + String.join(";", campos));
        }

        try {
            Path pasta = Files.createDirectories(caminhoArquivo.getParent());
            Path temporario = Files.createTempFile(pasta, "fornecedores-", ".tmp");

            try {
                Files.write(temporario, linhas);
                Files.move(temporario, caminhoArquivo,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporario);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível salvar os fornecedores.", e);
        }
    }

    public List<Fornecedor> carregarTodos() {
        List<Fornecedor> lista = new ArrayList<>();

        if (Files.notExists(caminhoArquivo)) {
            return lista;
        }

        try {
            List<String> linhas = Files.readAllLines(caminhoArquivo);
            for (String linha : linhas) {
                if (!linha.trim().isEmpty()) {
                    String[] partes = linha.split(";");
                    if (partes.length >= 7) {
                        Integer id = Integer.parseInt(partes[0]);
                        String nome = partes[1];
                        String cnpj = partes[2];
                        String telefone = partes[3];
                        String email = partes[4];
                        String endereco = partes[5];
                        double valorFrete = Double.parseDouble(partes[6]);

                        Fornecedor f = new Fornecedor(id, nome, cnpj, telefone, email, endereco, valorFrete);
                        lista.add(f);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Erro ao ler fornecedores: " + e.getMessage());
        }

        return lista;
    }
}