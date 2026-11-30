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
import modelo.Fornecedor;

public final class FornecedorRepositorio {

    private final Path arquivo;

    public FornecedorRepositorio() {
        this(Path.of("fornecedores.txt"));
    }

    public FornecedorRepositorio(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath();
    }

    public Fornecedor cadastrar(String nome, String cnpj, String telefone,
                                String email, String endereco) throws IOException {
        DadosArquivo dados = carregar();

        Fornecedor fornecedor = new Fornecedor(
                dados.proximoId(), nome, cnpj, telefone, email, endereco);

        verificarCnpjDuplicado(fornecedor, dados.fornecedores());
        dados.fornecedores().add(fornecedor);

        salvar(new DadosArquivo(Math.incrementExact(dados.proximoId()),
                dados.fornecedores()));

        return fornecedor;
    }

    public List<Fornecedor> listar() throws IOException {
        return List.copyOf(carregar().fornecedores());
    }

    public Optional<Fornecedor> buscarPorId(int id) throws IOException {
        return listar().stream()
                .filter(fornecedor -> fornecedor.getId() == id)
                .findFirst();
    }

    public void atualizar(Fornecedor fornecedor) throws IOException {
        DadosArquivo dados = carregar();
        List<Fornecedor> fornecedores = dados.fornecedores();

        for (int i = 0; i < fornecedores.size(); i++) {
            if (fornecedores.get(i).getId() == fornecedor.getId()) {
                verificarCnpjDuplicado(fornecedor, fornecedores);
                fornecedores.set(i, fornecedor);
                salvar(dados);
                return;
            }
        }

        throw new IllegalArgumentException("Fornecedor não encontrado.");
    }

    public boolean excluir(int id) throws IOException {
        DadosArquivo dados = carregar();

        boolean removido = dados.fornecedores()
                .removeIf(fornecedor -> fornecedor.getId() == id);

        if (removido) {
            salvar(dados);
        }

        return removido;
    }

    private void verificarCnpjDuplicado(Fornecedor fornecedor,
                                        List<Fornecedor> fornecedores) {
        for (Fornecedor existente : fornecedores) {
            if (existente.getId() != fornecedor.getId()
                    && existente.getCnpj().equals(fornecedor.getCnpj())) {
                throw new IllegalArgumentException("Já existe um fornecedor com esse CNPJ.");
            }
        }
    }

    private DadosArquivo carregar() throws IOException {
        List<String> linhas;

        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return new DadosArquivo(1, new ArrayList<>());
        }

        if (linhas.isEmpty()) {
            throw new IOException("O arquivo de fornecedores está vazio.");
        }

        int proximoId;
        try {
            proximoId = Integer.parseInt(linhas.get(0));
            if (proximoId <= 0) {
                throw new NumberFormatException("O próximo ID deve ser positivo.");
            }
        } catch (NumberFormatException e) {
            throw new IOException("Próximo ID inválido na primeira linha do arquivo.", e);
        }

        List<Fornecedor> fornecedores = new ArrayList<>();

        for (int i = 1; i < linhas.size(); i++) {
            String[] campos = linhas.get(i).split("\t", -1);

            if (campos.length != 6) {
                throw new IOException("Formato inválido na linha " + (i + 1) + ".");
            }

            try {
                fornecedores.add(new Fornecedor(
                        Integer.parseInt(campos[0]),
                        campos[1],
                        campos[2],
                        campos[3],
                        campos[4],
                        campos[5]
                ));
            } catch (IllegalArgumentException e) {
                throw new IOException("Dados inválidos na linha " + (i + 1) + ".", e);
            }
        }

        return new DadosArquivo(proximoId, fornecedores);
    }

    private void salvar(DadosArquivo dados) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add(Integer.toString(dados.proximoId()));

        for (Fornecedor fornecedor : dados.fornecedores()) {
            linhas.add(String.join("\t",
                    Integer.toString(fornecedor.getId()),
                    campoDoArquivo(fornecedor.getNome()),
                    fornecedor.getCnpj(),
                    campoDoArquivo(fornecedor.getTelefone()),
                    campoDoArquivo(fornecedor.getEmail()),
                    campoDoArquivo(fornecedor.getEndereco())
            ));
        }

        Path temporario = Files.createTempFile(arquivo.getParent(), "fornecedores-", ".tmp");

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

    private record DadosArquivo(int proximoId, List<Fornecedor> fornecedores) {
    }
}