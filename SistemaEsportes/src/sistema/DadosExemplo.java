package sistema;

import modelo.*;

// cria alguns dados prontos pra nao precisar cadastrar tudo na hora de testar/apresentar
public class DadosExemplo {

    public static void carregar(Sistema s) {
        try {
            Coordenador coord = s.cadastrarCoordenador("Carlos Coordenador", "coord@uni.com", "123", Sistema.CODIGO_COORDENADOR);

            Tecnico marcos = s.cadastrarTecnico("Marcos Tecnico", "tec1@uni.com", "123");
            Tecnico ana = s.cadastrarTecnico("Ana Tecnica", "tec2@uni.com", "123");

            // atletas de futsal
            Atleta joao = s.cadastrarAtleta("Joao", "joao@uni.com", "123", "Futsal", 8, "noite");
            Atleta pedro = s.cadastrarAtleta("Pedro", "pedro@uni.com", "123", "Futsal", 7, "noite");
            Atleta lucas = s.cadastrarAtleta("Lucas", "lucas@uni.com", "123", "Futsal", 6, "noite");
            Atleta mateus = s.cadastrarAtleta("Mateus", "mateus@uni.com", "123", "Futsal", 9, "noite");
            Atleta rafael = s.cadastrarAtleta("Rafael", "rafael@uni.com", "123", "Futsal", 5, "noite");
            Atleta bruno = s.cadastrarAtleta("Bruno", "bruno@uni.com", "123", "Futsal", 7, "tarde");
            Atleta diego = s.cadastrarAtleta("Diego", "diego@uni.com", "123", "Futsal", 6, "tarde");
            Atleta caio = s.cadastrarAtleta("Caio", "caio@uni.com", "123", "Futsal", 8, "tarde");
            Atleta felipe = s.cadastrarAtleta("Felipe", "felipe@uni.com", "123", "Futsal", 5, "tarde");
            s.cadastrarAtleta("Gabriel", "gabriel@uni.com", "123", "Futsal", 7, "tarde"); // sem equipe
            s.cadastrarAtleta("Aluno Teste", "atleta@uni.com", "123", "Futsal", 6, "tarde"); // sem equipe

            // atletas de volei
            Atleta maria = s.cadastrarAtleta("Maria", "maria@uni.com", "123", "Volei", 7, "tarde");
            Atleta julia = s.cadastrarAtleta("Julia", "julia@uni.com", "123", "Volei", 6, "tarde");
            Atleta camila = s.cadastrarAtleta("Camila", "camila@uni.com", "123", "Volei", 8, "tarde");
            Atleta beatriz = s.cadastrarAtleta("Beatriz", "beatriz@uni.com", "123", "Volei", 5, "tarde");
            Atleta larissa = s.cadastrarAtleta("Larissa", "larissa@uni.com", "123", "Volei", 7, "tarde");
            s.cadastrarAtleta("Fernanda", "fernanda@uni.com", "123", "Volei", 6, "manha"); // sem equipe

            // equipes
            Equipe raio = s.criarEquipe(marcos, "Raio FC", "Futsal", "noite");
            Equipe voleiSol = s.criarEquipe(marcos, "Volei Sol", "Volei", "tarde");
            Equipe trovao = s.criarEquipe(ana, "Trovao Futsal", "Futsal", "tarde");

            for (Atleta a : new Atleta[]{joao, pedro, lucas, mateus, rafael}) {
                raio.adicionarAtleta(a);
            }
            for (Atleta a : new Atleta[]{maria, julia, camila, beatriz, larissa}) {
                voleiSol.adicionarAtleta(a);
            }
            for (Atleta a : new Atleta[]{bruno, diego, caio, felipe}) { // so 4: precisa de reforco
                trovao.adicionarAtleta(a);
            }

            // espacos
            s.cadastrarEspaco(coord, new Quadra("Quadra A", "Bloco C", 200, 7, 22, "Madeira"));
            s.cadastrarEspaco(coord, new Ginasio("Ginasio Central", "Campus Sul", 1500, 8, 22, true));
            s.cadastrarEspaco(coord, new Campo("Campo de Futebol", "Atras da biblioteca", 500, 6, 18, "Natural"));
            s.cadastrarEspaco(coord, new Piscina("Piscina Olimpica", "Centro Esportivo", 300, 6, 20, 8));
            Quadra quadraB = new Quadra("Quadra B", "Bloco C", 150, 7, 22, "Cimento");
            s.cadastrarEspaco(coord, quadraB);
            s.mudarStatusEspaco(coord, quadraB, StatusEspaco.MANUTENCAO);

            // campeonatos
            Campeonato copa = s.criarCampeonato(coord, "Copa Reitor de Futsal", "Futsal",
                    "Todos contra todos. Vitoria 3 pts, empate 1 pt.");
            s.inscreverEquipe(marcos, copa, raio);
            s.inscreverEquipe(ana, copa, trovao);
            s.responderInscricao(coord, copa, raio, true);
            s.responderInscricao(coord, copa, trovao, true);

            Campeonato antigo = s.criarCampeonato(coord, "Copa Calouros 2025", "Futsal", "Campeonato do ano passado");
            s.encerrarCampeonato(coord, antigo);

            s.criarCampeonato(coord, "Interlab de Volei", "Volei", "Melhor de 3 sets.");

            // uma reserva ja aprovada
            Reserva r = s.solicitarReserva(marcos, raio, s.getEspacos().get(0), "10/12/2026", 18, 20);
            s.responderReserva(coord, r, true);

        } catch (Exception e) {
            System.out.println("Erro ao carregar dados de exemplo: " + e.getMessage());
        }
    }
}
