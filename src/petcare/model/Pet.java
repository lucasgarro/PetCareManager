package petcare.model;

/**
 * Representa o animal de estimação vinculado a um cliente.
 */
public class Pet {

    private int id;
    private String nome;
    private String especie;
    private String raca;
    private double peso;
    private Cliente cliente;

    public Pet() {
    }

    public Pet(int id, String nome, String especie, String raca, double peso, Cliente cliente) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.peso = peso;
        this.cliente = cliente;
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

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = raca;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /**
     * RN02: Classifica automaticamente o porte do pet com base no peso.
     */
    public String getPorte() {
        if (peso <= 10.0) {
            return "Pequeno";
        } else if (peso <= 25.0) {
            return "Medio";
        } else {
            return "Grande";
        }
    }

    @Override
    public String toString() {
        return nome + " — Tutor: " + cliente.getNome() + " (Porte " + getPorte() + ")";
    }
     @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pet)) return false;
        Pet outro = (Pet) o;
        return this.id == outro.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}