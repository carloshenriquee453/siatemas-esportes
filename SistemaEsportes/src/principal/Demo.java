package principal;

import excecoes.*;
import modelo.*;
import sistema.*;

// roda no console e mostra cada regra de negocio dando erro (bom pra testar e pro video)
public class Demo {

    static Sistema s = new Sistema();

    static void titulo(String t) {
        System.out.println("\n=== " + t + " ===");
    }

    public static void main(String[] args) throws Exception {
        DadosExemplo.carregar(s);

        Coordenador coord = (Coordenador) s.login("coord@uni.com", "123");
        Tecnico marcos = (Tecnico) s.login("tec1@uni.com", "123");
        Tecnico ana = (Tecnico) s.login("tec2@uni.com", "123");
        Atleta gabriel = (Atleta) s.login("gabriel@uni.com", "123");
        Atleta joao = (Atleta) s.login("joao@uni.com", "123");
        Atleta felipe = (Atleta) s.login("felipe@uni.com", "123");

        Equipe raio = s.getEquipes().get(0);
        Equipe trovao = s.getEquipes().get(2);
        Campeonato copa = s.getCampeonatos().get(0);
        Campeonato antigo = s.getCampeonatos().get(1);

        titulo("Polimorfismo: cada usuario tem permissoes diferentes");
        for (Usuario u : new Usuario[]{coord, marcos, joao}) {
            System.out.println(u + " -> " + u.getPermissoes());
        }

        titulo("Regra 1: atleta em duas equipes da mesma modalidade");
        try {
            trovao.adicionarAtleta(joao); // joao ja esta no Raio FC (futsal)
        } catch (AtletaJaTemEquipeException e) {
            System.out.println("ERRO: " + e.getMessage());
        }

        titulo("Regra 2: reserva com conflito de horario");
        try {
            Espaco quadraA = s.getEspacos().get(0);
            s.solicitarReserva(ana, trovao, quadraA, "10/12/2026", 19, 21); // bate com a de 18-20
        } catch (ReservaConflitanteException e) {
            System.out.println("ERRO: " + e.getMessage());
        }

        titulo("Regra 3: so coordenador cadastra campeonato");
        try {
            s.criarCampeonato(marcos, "Campeonato Pirata", "Futsal", "...");
        } catch (PermissaoNegadaException e) {
            System.out.println("ERRO: " + e.getMessage());
        }

        titulo("Regra 4: jogo sem equipes");
        try {
            s.adicionarJogo(coord, copa, raio, null);
        } catch (JogoSemEquipesException e) {
            System.out.println("ERRO: " + e.getMessage());
        }

        titulo("Regra 5: espaco em manutencao");
        try {
            Espaco quadraB = s.getEspacos().get(4);
            s.solicitarReserva(marcos, raio, quadraB, "11/12/2026", 10, 12);
        } catch (EspacoEmManutencaoException e) {
            System.out.println("ERRO: " + e.getMessage());
        }

        titulo("Regra 6: campeonato encerrado nao recebe inscricao");
        try {
            s.inscreverEquipe(marcos, antigo, raio);
        } catch (CampeonatoEncerradoException e) {
            System.out.println("ERRO: " + e.getMessage());
        }

        titulo("Regra 7: atleta suspenso nao pode ser escalado");
        s.gerarTabela(coord, copa);
        Jogo jogo = copa.getJogos().get(0);
        s.suspenderAtleta(coord, joao, true);
        try {
            s.escalarAtleta(marcos, jogo, raio, joao);
        } catch (AtletaSuspensoException e) {
            System.out.println("ERRO: " + e.getMessage());
        }
        s.suspenderAtleta(coord, joao, false);

        titulo("Apenas o tecnico dono gerencia a equipe");
        try {
            s.convocarAtleta(ana, raio, gabriel); // ana nao e tecnica do Raio
        } catch (PermissaoNegadaException e) {
            System.out.println("ERRO: " + e.getMessage());
        }

        titulo("Fluxo normal: escalar, jogar e classificacao automatica");
        for (Atleta a : raio.getAtletas()) {
            s.escalarAtleta(marcos, jogo, raio, a);
        }
        for (Atleta a : trovao.getAtletas()) {
            s.escalarAtleta(ana, jogo, trovao, a);
        }
        s.alterarHorarioJogo(coord, jogo, "12/12/2026", 19);
        s.registrarPlacar(coord, copa, jogo, 3, 1);
        System.out.println(jogo);
        System.out.println(copa.getTabelaTexto());
        System.out.println("Notificacoes do Joao: " + joao.getNotificacoes());

        titulo("Sistema de sugestao de equipes para o Gabriel (futsal, tarde, nivel 7)");
        for (Equipe e : s.sugerirEquipes(gabriel)) {
            System.out.println(e.getNome() + " -> pontuacao " + s.calcularScore(gabriel, e));
        }

        titulo("Convocando o Gabriel pro Trovao");
        s.convocarAtleta(ana, trovao, gabriel);
        System.out.println(trovao + " | precisa de reforco? " + trovao.precisaReforco());

        titulo("Relatorios");
        System.out.println(new Relatorios(s).completo());

        titulo("Estatisticas do Joao");
        System.out.println(joao.getEstatisticas());
        System.out.println("Historico: " + joao.getHistorico());
    }
}
