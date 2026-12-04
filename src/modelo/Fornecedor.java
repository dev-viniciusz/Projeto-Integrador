package modelo;

public class Fornecedor {

    private final int id;
    private String nome;
    private String cnpj;
    private String telefone;
    private String email;
    private String endereco;
    private double valorFrete;

    public Fornecedor(int id, String nome, String cnpj,
                      String telefone, String email, String endereco, double valorFrete) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID deve ser maior que zero.");
        }

        this.id = id;
        atualizar(nome, cnpj, telefone, email, endereco, valorFrete);
    }

    public final void atualizar(String nome, String cnpj, String telefone,
                                String email, String endereco, double valorFrete) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do fornecedor.");
        }

        if (valorFrete < 0) {
            throw new IllegalArgumentException("O valor do frete não pode ser negativo.");
        }

        String cnpjNormalizado = normalizarCnpj(cnpj);

        this.nome = nome.strip();
        this.cnpj = cnpjNormalizado;
        this.telefone = limparCampo(telefone);
        this.email = limparCampo(email);
        this.endereco = limparCampo(endereco);
        this.valorFrete = valorFrete;
    }

    private static String normalizarCnpj(String cnpj) {
        String valor = limparCampo(cnpj);

        boolean formatoValido = valor.matches("[0-9]{14}")
                || valor.matches("[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}/[0-9]{4}-[0-9]{2}");

        if (!formatoValido) {
            throw new IllegalArgumentException("Informe um CNPJ com 14 dígitos.");
        }

        return valor.replace(".", "").replace("/", "").replace("-", "");
    }

    private static String limparCampo(String valor) {
        return valor == null ? "" : valor.strip();
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public String getEndereco() {
        return endereco;
    }

    public double getValorFrete() {
        return valorFrete;
    }

    @Override
    public String toString() {
        return nome + " (CNPJ: " + cnpj + ")";
    }
}