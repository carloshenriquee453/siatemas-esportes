package sistema;

import interfaces.Pontuavel;
import modelo.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Relatorios {

    // a taxa de ocupacao e calculada em cima de 30 dias de funcionamento
    public static final int DIAS_PERIODO = 30;

    private Sistema sis;

    public Relatorios(Sistema sis) {
        this.sis = sis;
    }

    public int qtdAtletas() {
        return sis.getAtletas().size();
    }

    public int qtdEquipesAtivas() {
        return sis.getEquipesAtivas().size();
    }

    private int horasReservadas(Espaco esp) {
        int horas = 0;
        for (Reserva r : sis.getReservas()) {
            if (r.getEspaco() == esp && r.getStatus() == StatusReserva.APROVADA) {
                horas += r.getHoraFim() - r.getHoraIni();
            }
        }
        return horas;
    }

    public String utilizacaoEspacos() {
        String s = "UTILIZACAO DOS ESPACOS\n";
        for (Espaco esp : sis.getEspacos()) {
            int qtd = 0;
            for (Reserva r : sis.getReservas()) {
                if (r.getEspaco() == esp && r.getStatus() == StatusReserva.APROVADA) {
                    qtd++;
                }
            }
            s += "- " + esp.getNome() + ": " + qtd + " reservas aprovadas, " + horasReservadas(esp) + "h de uso\n";
        }
        return s;
    }

    public String taxaOcupacao() {
        String s = "TAXA DE OCUPACAO (periodo de " + DIAS_PERIODO + " dias)\n";
        for (Espaco esp : sis.getEspacos()) {
            int horasTotais = (esp.getHoraFecha() - esp.getHoraAbre()) * DIAS_PERIODO;
            double taxa = (double) horasReservadas(esp) / horasTotais * 100;
            s += String.format("- %s: %.1f%%\n", esp.getNome(), taxa);
        }
        return s;
    }

    public String jogosPorModalidade() {
        Map<String, Integer> mapa = new HashMap<>();
        for (Campeonato c : sis.getCampeonatos()) {
            for (Jogo j : c.getJogos()) {
                if (j.isRealizado()) {
                    int atual = mapa.getOrDefault(c.getModalidade(), 0);
                    mapa.put(c.getModalidade(), atual + 1);
                }
            }
        }
        String s = "JOGOS REALIZADOS POR MODALIDADE\n";
        if (mapa.isEmpty()) {
            return s + "Nenhum jogo realizado ainda.\n";
        }
        for (String mod : mapa.keySet()) {
            s += "- " + mod + ": " + mapa.get(mod) + "\n";
        }
        return s;
    }

    // serve para equipes e atletas, porque os dois sao Pontuavel (polimorfismo)
    private String ranking(String titulo, List<? extends Pontuavel> lista) {
        List<Pontuavel> copia = new ArrayList<>(lista);
        copia.sort((a, b) -> b.getPontos() - a.getPontos());
        String s = titulo + "\n";
        int pos = 1;
        for (Pontuavel p : copia) {
            s += pos + ". " + p.getNome() + " - " + p.getPontos() + " pts\n";
            pos++;
            if (pos > 10) {
                break;
            }
        }
        return s;
    }

    public String rankingEquipes() {
        return ranking("RANKING DE EQUIPES (top 10)", sis.getEquipesAtivas());
    }

    public String rankingAtletas() {
        return ranking("RANKING DE ATLETAS (top 10)", sis.getAtletas());
    }

    public String completo() {
        return "Atletas cadastrados: " + qtdAtletas()
                + "\nEquipes ativas: " + qtdEquipesAtivas()
                + "\n\n" + utilizacaoEspacos()
                + "\n" + taxaOcupacao()
                + "\n" + jogosPorModalidade()
                + "\n" + rankingEquipes()
                + "\n" + rankingAtletas();
    }
}
