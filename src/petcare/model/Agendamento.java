package petcare.model;

/**
 * Representa o agendamento de um serviço para um pet em data e horário definidos.
 */
public class Agendamento {

    private int id;
    private String dataHora;
    private String status;
    private double valorFinal;
    private Pet pet;
    private Servico servico;

    public Agendamento() {
    }

    public Agendamento(int id, String dataHora, Pet pet, Servico servico) {
        this.id = id;
        this.dataHora = dataHora;
        this.pet = pet;
        this.servico = servico;
        this.status = "Agendado";
        this.valorFinal = servico.calcularValorPorPorte(pet.getPorte());
    }

    public Agendamento(int id, String dataHora, String status, double valorFinal, Pet pet, Servico servico) {
        this.id = id;
        this.dataHora = dataHora;
        this.status = status;
        this.valorFinal = valorFinal;
        this.pet = pet;
        this.servico = servico;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getValorFinal() {
        return valorFinal;
    }

    public void setValorFinal(double valorFinal) {
        this.valorFinal = valorFinal;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public void concluir() {
        this.status = "Concluído";
    }

    public void cancelar() {
        this.status = "Cancelado";
    }

    public String exibirComprovante() {
        return String.format(
                "Agendamento #%d | Status: %s%nData/Hora: %s%nTutor: %s (%s)%nPet: %s (%s - %s | %.1f kg - Porte %s)%nServico: %s%nValor Final: R$ %.2f",
                id, status, dataHora, pet.getCliente().getNome(), pet.getCliente().getTelefone(),
                pet.getNome(), pet.getEspecie(), pet.getRaca(), pet.getPeso(), pet.getPorte(),
                servico.getNome(), valorFinal
        );
    }
}
