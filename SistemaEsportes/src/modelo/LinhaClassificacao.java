package modelo;

// uma linha da tabela de classificacao do campeonato
public class LinhaClassificacao implements Comparable<LinhaClassificacao> {

    private Equipe equipe;
    private int pontos = 0;
    private int jogos = 0;
    private int vitorias = 0;
    private int empates = 0;
    private int derrotas = 0;
    private int golsPro = 0;
    private int golsContra = 0;

    public LinhaClassificacao(Equipe equipe) {
        this.equipe = equipe;
    }

    public void atualizar(int gp, int gc) {
        jogos++;
        golsPro += gp;
        golsContra += gc;
        if (gp > gc) {
            vitorias++;
            pontos += 3;
        } else if (gp == gc) {
            empates++;
            pontos++;
        } else {
            derrotas++;
        }
    }

    public int getSaldo() {
        return golsPro - golsContra;
    }

    public Equipe getEquipe() { return equipe; }
    public int getPontos() { return pontos; }

    // maior pontuacao primeiro, depois saldo, depois gols pro
    @Override
    public int compareTo(LinhaClassificacao o) {
        if (o.pontos != pontos) {
            return o.pontos - pontos;
        }
        if (o.getSaldo() != getSaldo()) {
            return o.getSaldo() - getSaldo();
        }
        return o.golsPro - golsPro;
    }

    @Override
    public String toString() {
        return String.format("%-18s P:%-3d J:%-2d V:%-2d E:%-2d D:%-2d GP:%-2d GC:%-2d SG:%d",
                equipe.getNome(), pontos, jogos, vitorias, empates, derrotas, golsPro, golsContra, getSaldo());
    }
}
