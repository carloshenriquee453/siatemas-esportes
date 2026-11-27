package modelo;

import util.Util;

// classe abstrata: cada tipo de espaco (quadra, campo...) herda daqui
public abstract class Espaco {

    private static int contador = 0;

    private int id;
    private String nome;
    private String localizacao;
    private int capacidade;
    private int horaAbre;
    private int horaFecha;
    private StatusEspaco status = StatusEspaco.FUNCIONANDO;

    public Espaco(String nome, String localizacao, int capacidade, int horaAbre, int horaFecha) {
        contador++;
        this.id = contador;
        this.nome = nome;
        this.localizacao = localizacao;
        this.capacidade = capacidade;
        this.horaAbre = horaAbre;
        this.horaFecha = horaFecha;
    }

    public abstract String getTipo();

    // cada subclasse mostra uma informacao extra diferente
    public abstract String getDetalhes();

    public boolean emManutencao() {
        return status == StatusEspaco.MANUTENCAO;
    }

    public boolean horarioValido(int ini, int fim) {
        return ini < fim && ini >= horaAbre && fim <= horaFecha;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String l) { this.localizacao = l; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int c) { this.capacidade = c; }
    public int getHoraAbre() { return horaAbre; }
    public int getHoraFecha() { return horaFecha; }
    public void setHorario(int abre, int fecha) { this.horaAbre = abre; this.horaFecha = fecha; }
    public StatusEspaco getStatus() { return status; }
    public void setStatus(StatusEspaco s) { this.status = s; }

    @Override
    public String toString() {
        return nome + " (" + getTipo() + ") - " + localizacao + " - cap. " + capacidade + " - "
                + Util.hora(horaAbre) + " as " + Util.hora(horaFecha) + " - " + status;
    }
}
