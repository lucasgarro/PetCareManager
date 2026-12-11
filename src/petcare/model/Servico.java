package petcare.model;

/**
 * Representa um serviço oferecido pelo pet shop (ex: Banho, Tosa).
 */
public class Servico {

    private int id;
    private String nome;
    private String descricao;
    private double valorBase;

    public Servico() {
    }

    public Servico(int id, String nome, String descricao, double valorBase) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.valorBase = valorBase;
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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValorBase() {
        return valorBase;
    }

    public void setValorBase(double valorBase) {
        this.valorBase = valorBase;
    }

    /**
     * RN03: Calcula o valor final do serviço conforme o porte do pet.
     */
    public double calcularValorPorPorte(String porte) {
        if (porte.equalsIgnoreCase("Medio")) {
            return valorBase * 1.20;
        } else if (porte.equalsIgnoreCase("Grande")) {
            return valorBase * 1.40;
        }
        return valorBase;
    }

    @Override
    public String toString() {
        return String.format("%s — Base: R$ %.2f", nome, valorBase);
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Servico)) return false;
        Servico outro = (Servico) o;
        return this.id == outro.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
