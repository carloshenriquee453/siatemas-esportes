package modelo;

import excecoes.AtletaSuspensoException;
import excecoes.JogoSemEquipesException;
import excecoes.RegraNegocioException;
import util.Util;
import java.util.ArrayList;
import java.util.List;

public class Jogo {

    private static int contador = 0;

    private int id;
    private Equipe equipe1;
    private Equipe equipe2;
    private int gols1 = 0;
    private int gols2 = 0;
    private boolean realizado = false;
    private String dia = null;
    private int hora = -1;

    private List<Atleta> escalacao1 = new ArrayList<>();
    private List<Atleta> escalacao2 = new ArrayList<>();

    // regra: jogo nao pode existir sem as duas equipes
    public Jogo(Equipe e1, Equipe e2) throws JogoSemEquipesException {
        if (e1 == null || e2 == null) {
            throw new JogoSemEquipesException("Nao e possivel criar um jogo sem as duas equipes");
        }
        if (e1 == e2) {
            throw new JogoSemEquipesException("Uma equipe nao pode jogar contra ela mesma");
        }
        contador++;
        this.id = contador;
        this.equipe1 = e1;
        this.equipe2 = e2;
    }

    // escalacao: o tecnico escolhe quem joga
    public void escalar(Equipe e, Atleta a) throws RegraNegocioException {
        if (realizado) {
            throw new RegraNegocioException("O jogo ja foi realizado");
        }
        if (e != equipe1 && e != equipe2) {
            throw new RegraNegocioException("Essa equipe nao joga nesta partida");
        }
        if (a.isSuspenso()) {
            throw new AtletaSuspensoException("O atleta " + a.getNome() + " esta suspenso e nao pode ser escalado");
        }
        if (!e.getAtletas().contains(a)) {
            throw new RegraNegocioException("O atleta " + a.getNome() + " nao pertence a equipe " + e.getNome());
        }
        List<Atleta> lista = escalacao1;
        if (e == equipe2) {
            lista = escalacao2;
        }
        if (lista.contains(a)) {
            throw new RegraNegocioException("Atleta ja escalado");
        }
        lista.add(a);
    }

    public void registrarPlacar(int g1, int g2) throws RegraNegocioException {
        if (realizado) {
            throw new RegraNegocioException("O placar desse jogo ja foi registrado");
        }
        if (g1 < 0 || g2 < 0) {
            throw new RegraNegocioException("Placar nao pode ser negativo");
        }
        gols1 = g1;
        gols2 = g2;
        realizado = true;

        equipe1.registrarResultado(g1, g2);
        equipe2.registrarResultado(g2, g1);

        String texto = equipe1.getNome() + " " + g1 + " x " + g2 + " " + equipe2.getNome();
        equipe1.addHistorico("Jogo: " + texto);
        equipe2.addHistorico("Jogo: " + texto);

        int res1 = 0;
        if (g1 > g2) res1 = 1;
        if (g1 < g2) res1 = -1;

        for (Atleta a : escalacao1) {
            a.registrarJogo(res1, "Jogou: " + texto);
        }
        for (Atleta a : escalacao2) {
            a.registrarJogo(-res1, "Jogou: " + texto);
        }
    }

    // avisa todo mundo das duas equipes que o horario mudou
    public void alterarHorario(String novoDia, int novaHora) {
        this.dia = novoDia;
        this.hora = novaHora;
        String aviso = "Horario alterado: " + equipe1.getNome() + " x " + equipe2.getNome() + " agora e " + novoDia + " as " + Util.hora(novaHora);
        for (Atleta a : equipe1.getAtletas()) a.receberNotificacao(aviso);
        for (Atleta a : equipe2.getAtletas()) a.receberNotificacao(aviso);
        equipe1.getTecnico().receberNotificacao(aviso);
        equipe2.getTecnico().receberNotificacao(aviso);
    }

    public int getId() { return id; }
    public Equipe getEquipe1() { return equipe1; }
    public Equipe getEquipe2() { return equipe2; }
    public int getGols1() { return gols1; }
    public int getGols2() { return gols2; }
    public boolean isRealizado() { return realizado; }
    public String getDia() { return dia; }
    public int getHora() { return hora; }
    public List<Atleta> getEscalacao1() { return escalacao1; }
    public List<Atleta> getEscalacao2() { return escalacao2; }

    public boolean envolve(Equipe e) {
        return e == equipe1 || e == equipe2;
    }

    @Override
    public String toString() {
        String s = "Jogo " + id + ": " + equipe1.getNome() + " x " + equipe2.getNome();
        if (realizado) {
            s = s + " (" + gols1 + " x " + gols2 + ")";
        } else if (dia != null) {
            s = s + " - " + dia + " " + Util.hora(hora);
        } else {
            s = s + " - horario a definir";
        }
        return s;
    }
}
