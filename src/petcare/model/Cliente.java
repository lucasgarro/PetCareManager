package petcare.model;

/**
 * Representa o cliente (tutor) responsável pelos pets cadastrados no sistema.
 */
public class Cliente {

    private int id;
    private String nome;
    private String cpf;
    private String telefone;
    private String email;

    public Cliente() {
    }

    public Cliente(int id, String nome, String cpf, String telefone, String email) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String exibirResumo() {
        return String.format("[%d] %s | CPF: %s | Tel: %s", id, nome, cpf, telefone);
    }

    @Override
    public String toString() {
        return nome + " (CPF: " + cpf + ")";
    }
     @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente)) return false;
        Cliente outro = (Cliente) o;
        return this.id == outro.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}