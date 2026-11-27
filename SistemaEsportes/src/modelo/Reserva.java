package modelo;

import util.Util;

public class Reserva {

    private static int contador = 0;

    private int id;
    private Espaco espaco;
    private Equipe equipe;
    private String dia; // exemplo: 10/12/2026
    private int horaIni;
    private int horaFim;
    private StatusReserva status = StatusReserva.PENDENTE;

    public Reserva(Espaco espaco, Equipe equipe, String dia, int horaIni, int horaFim) {
        contador++;
        this.id = contador;
        this.espaco = espaco;
        this.equipe = equipe;
        this.dia = dia;
        this.horaIni = horaIni;
        this.horaFim = horaFim;
    }

    // dois horarios batem quando um comeca antes do outro terminar
    public boolean conflita(Espaco esp, String outroDia, int ini, int fim) {
        if (espaco.getId() != esp.getId()) {
            return false;
        }
        if (!dia.equals(outroDia)) {
            return false;
        }
        return horaIni < fim && ini < horaFim;
    }

    public int getId() { return id; }
    public Espaco getEspaco() { return espaco; }
    public Equipe getEquipe() { return equipe; }
    public String getDia() { return dia; }
    public int getHoraIni() { return horaIni; }
    public int getHoraFim() { return horaFim; }
    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva s) { this.status = s; }

    @Override
    public String toString() {
        return "#" + id + " " + espaco.getNome() + " | " + equipe.getNome() + " | " + dia + " "
                + Util.hora(horaIni) + "-" + Util.hora(horaFim) + " | " + status;
    }
}
