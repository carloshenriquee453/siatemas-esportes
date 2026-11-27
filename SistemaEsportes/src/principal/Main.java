package principal;

import excecoes.*;
import modelo.*;
import sistema.*;
import util.Util;
import javax.swing.*;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

// interface grafica com JOptionPane
public class Main {

    static Sistema s = new Sistema();
    static Relatorios rel = new Relatorios(s);
    static Usuario logado = null;

    public static void main(String[] args) {
        int r = JOptionPane.showConfirmDialog(null,
                "Carregar dados de exemplo?\n\nLogins (senha 123):\ncoord@uni.com (coordenador)\ntec1@uni.com (tecnico)\natleta@uni.com (atleta)",
                "Sistema de Esportes Universitarios", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            DadosExemplo.carregar(s);
        }

        while (true) {
            int op = menu("Sistema de Esportes Universitarios", new String[]{"Entrar", "Cadastrar", "Sair"});
            if (op == -1 || op == 2) {
                break;
            }
            try {
                if (op == 0) {
                    fazerLogin();
                } else {
                    fazerCadastro();
                }
            } catch (RegraNegocioException e) {
                erro(e.getMessage());
            } catch (NumberFormatException e) {
                erro("Digite um numero valido");
            }

            // fica no menu do usuario ate ele sair
            while (logado != null) {
                if (logado instanceof Atleta) {
                    menuAtleta();
                } else if (logado instanceof Tecnico) {
                    menuTecnico();
                } else {
                    menuCoordenador();
                }
            }
        }
        System.exit(0);
    }

    // ============================ funcoes de ajuda ============================

    static int menu(String titulo, String[] ops) {
        Object r = JOptionPane.showInputDialog(null, "Escolha uma opcao:", titulo,
                JOptionPane.QUESTION_MESSAGE, null, ops, ops[0]);
        if (r == null) {
            return -1;
        }
        for (int i = 0; i < ops.length; i++) {
            if (ops[i].equals(r)) {
                return i;
            }
        }
        return -1;
    }

    static String pedir(String msg) {
        return JOptionPane.showInputDialog(msg);
    }

    static Integer pedirInt(String msg) {
        String x = pedir(msg);
        if (x == null) {
            return null;
        }
        return Integer.parseInt(x.trim());
    }

    static String pedirSenha() {
        JPasswordField campo = new JPasswordField();
        int r = JOptionPane.showConfirmDialog(null, campo, "Senha:", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String(campo.getPassword());
    }

    static void msg(String m) {
        JOptionPane.showMessageDialog(null, m);
    }

    static void erro(String m) {
        JOptionPane.showMessageDialog(null, m, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    static boolean confirmar(String m) {
        return JOptionPane.showConfirmDialog(null, m, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static void mostrarTexto(String titulo, String texto) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(640, 340));
        JOptionPane.showMessageDialog(null, sp, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    // mostra uma lista num combo e devolve o objeto escolhido (null se cancelar)
    @SuppressWarnings("unchecked")
    static <T> T escolher(String titulo, List<T> lista) {
        if (lista.isEmpty()) {
            msg("Nao ha nada para escolher aqui.");
            return null;
        }
        Object[] vetor = lista.toArray();
        Object r = JOptionPane.showInputDialog(null, titulo, "Escolher", JOptionPane.QUESTION_MESSAGE, null, vetor, vetor[0]);
        return (T) r;
    }

    static String escolherHorario() {
        String[] h = {"manha", "tarde", "noite"};
        int i = menu("Horario", h);
        if (i == -1) {
            return "tarde";
        }
        return h[i];
    }

    static void mostrarNotificacoes() {
        List<String> lista = logado.getNotificacoes();
        if (lista.isEmpty()) {
            msg("Voce nao tem notificacoes.");
            return;
        }
        String texto = "";
        for (int i = lista.size() - 1; i >= 0; i--) { // mais nova primeiro
            texto += "- " + lista.get(i) + "\n";
        }
        mostrarTexto("Notificacoes", texto);
    }

    static String textoLista(List<?> lista, String vazio) {
        if (lista.isEmpty()) {
            return vazio;
        }
        String t = "";
        for (Object o : lista) {
            t += o + "\n";
        }
        return t;
    }

    // ============================ login e cadastro ============================

    static void fazerLogin() throws RegraNegocioException {
        String email = pedir("Email:");
        if (email == null) return;
        String senha = pedirSenha();
        if (senha == null) return;
        logado = s.login(email, senha);
        msg("Bem-vindo, " + logado.getNome() + "!\nPerfil: " + logado.getTipo());
    }

    static void fazerCadastro() throws RegraNegocioException {
        int tipo = menu("Cadastrar como...", new String[]{"Atleta", "Tecnico", "Coordenador Esportivo"});
        if (tipo == -1) return;

        String nome = pedir("Nome:");
        if (nome == null) return;
        String email = pedir("Email:");
        if (email == null) return;
        String senha = pedirSenha();
        if (senha == null) return;

        if (tipo == 0) {
            String mod = pedir("Modalidade favorita (ex: Futsal, Volei):");
            if (mod == null) return;
            Integer nivel = pedirInt("Seu nivel de desempenho (1 a 10):");
            if (nivel == null) return;
            String disp = escolherHorario();
            s.cadastrarAtleta(nome, email, senha, mod, nivel, disp);
        } else if (tipo == 1) {
            s.cadastrarTecnico(nome, email, senha);
        } else {
            String codigo = pedir("Codigo de coordenador:");
            if (codigo == null) return;
            s.cadastrarCoordenador(nome, email, senha, codigo);
        }
        msg("Cadastro realizado! Agora faca login.");
    }

    // ============================ menu do atleta ============================

    static void menuAtleta() {
        Atleta a = (Atleta) logado;
        String[] ops = {"Ver campeonatos", "Pedir vaga em uma equipe", "Sugestao de equipes",
                "Meu historico esportivo", "Meus jogos e resultados", "Minhas estatisticas",
                "Notificacoes (" + a.getNotificacoes().size() + ")", "Sair"};
        int op = menu("Atleta: " + a.getNome(), ops);
        if (op == -1 || op == 7) {
            logado = null;
            return;
        }
        try {
            switch (op) {
                case 0:
                    String t = "";
                    for (Campeonato c : s.getCampeonatos()) {
                        t += c + "\n   Regulamento: " + c.getRegulamento() + "\n\n";
                    }
                    mostrarTexto("Campeonatos", t);
                    break;
                case 1:
                    Equipe e = escolher("Em qual equipe quer entrar?", s.getEquipesAtivas());
                    if (e != null) {
                        s.solicitarParticipacao(a, e);
                        msg("Pedido enviado ao tecnico " + e.getTecnico().getNome());
                    }
                    break;
                case 2:
                    sugestoes(a);
                    break;
                case 3:
                    String h = "Equipes atuais:\n" + textoLista(a.getEquipes(), "(nenhuma)")
                            + "\nHistorico:\n" + textoLista(a.getHistorico(), "(vazio)");
                    mostrarTexto("Meu historico", h);
                    break;
                case 4:
                    mostrarTexto("Meus jogos", textoLista(s.getJogosDoAtleta(a), "Voce ainda nao tem jogos."));
                    break;
                case 5:
                    mostrarTexto("Minhas estatisticas", a.getEstatisticas());
                    break;
                case 6:
                    mostrarNotificacoes();
                    break;
            }
        } catch (RegraNegocioException ex) {
            erro(ex.getMessage());
        }
    }

    static void sugestoes(Atleta a) throws RegraNegocioException {
        List<Equipe> lista = s.sugerirEquipes(a);
        if (lista.isEmpty()) {
            msg("Nenhuma equipe disponivel para sugerir.");
            return;
        }
        String t = "Equipes sugeridas pra voce (maior pontuacao = melhor combinacao):\n\n";
        for (Equipe e : lista) {
            t += e + "\n   Pontuacao: " + s.calcularScore(a, e) + " | Treino: " + e.getHorarioTreino()
                    + " | Nivel medio: " + String.format("%.1f", e.nivelMedio());
            if (e.precisaReforco()) {
                t += " | PRECISA DE REFORCO";
            }
            t += "\n\n";
        }
        mostrarTexto("Sugestao de equipes", t);
        if (confirmar("Quer pedir vaga em alguma delas?")) {
            Equipe e = escolher("Escolha a equipe:", lista);
            if (e != null) {
                s.solicitarParticipacao(a, e);
                msg("Pedido enviado ao tecnico " + e.getTecnico().getNome());
            }
        }
    }

    // ============================ menu do tecnico ============================

    static void menuTecnico() {
        Tecnico t = (Tecnico) logado;
        String[] ops = {"Criar equipe", "Ver elenco da equipe", "Convocar atleta", "Pedidos de atletas",
                "Remover atleta", "Inscrever equipe em campeonato", "Solicitar reserva de espaco",
                "Minhas reservas", "Cadastrar escalacao", "Estatisticas da equipe", "Buscar espacos",
                "Notificacoes (" + t.getNotificacoes().size() + ")", "Sair"};
        int op = menu("Tecnico: " + t.getNome(), ops);
        if (op == -1 || op == 12) {
            logado = null;
            return;
        }
        try {
            switch (op) {
                case 0: tecnicoCriarEquipe(t); break;
                case 1: tecnicoVerElenco(t); break;
                case 2: tecnicoConvocar(t); break;
                case 3: tecnicoPedidos(t); break;
                case 4: tecnicoRemover(t); break;
                case 5: tecnicoInscrever(t); break;
                case 6: tecnicoReservar(t); break;
                case 7: tecnicoMinhasReservas(t); break;
                case 8: tecnicoEscalar(t); break;
                case 9: tecnicoEstatisticas(t); break;
                case 10: buscarEspacos(); break;
                case 11: mostrarNotificacoes(); break;
            }
        } catch (RegraNegocioException ex) {
            erro(ex.getMessage());
        } catch (NumberFormatException ex) {
            erro("Digite um numero valido");
        }
    }

    static void tecnicoCriarEquipe(Tecnico t) throws RegraNegocioException {
        String nome = pedir("Nome da equipe:");
        if (nome == null) return;
        String mod = pedir("Modalidade (ex: Futsal, Volei):");
        if (mod == null) return;
        String horario = escolherHorario();
        s.criarEquipe(t, nome, mod, horario);
        msg("Equipe criada!");
    }

    static void tecnicoVerElenco(Tecnico t) {
        Equipe e = escolher("Escolha a equipe:", t.getEquipes());
        if (e == null) return;
        String texto = e + "\nTreino: " + e.getHorarioTreino() + "\n\nELENCO:\n"
                + textoLista(e.getAtletas(), "(sem atletas)")
                + "\nHISTORICO DA EQUIPE:\n" + textoLista(e.getHistorico(), "(vazio)");
        mostrarTexto("Equipe " + e.getNome(), texto);
    }

    static void tecnicoConvocar(Tecnico t) throws RegraNegocioException {
        Equipe e = escolher("Convocar para qual equipe?", t.getEquipes());
        if (e == null) return;
        Atleta a = escolher("Qual atleta?", s.getAtletas());
        if (a == null) return;
        s.convocarAtleta(t, e, a);
        msg(a.getNome() + " foi convocado!");
    }

    static void tecnicoPedidos(Tecnico t) throws RegraNegocioException {
        Equipe e = escolher("Ver pedidos de qual equipe?", t.getEquipes());
        if (e == null) return;
        Atleta a = escolher("Pedidos de vaga:", new ArrayList<>(e.getSolicitacoes()));
        if (a == null) return;
        boolean aceitar = confirmar("Aceitar " + a.getNome() + " na equipe?\n(Nao = recusar)");
        s.responderSolicitacao(t, e, a, aceitar);
        msg("Resposta enviada.");
    }

    static void tecnicoRemover(Tecnico t) throws RegraNegocioException {
        Equipe e = escolher("Remover atleta de qual equipe?", t.getEquipes());
        if (e == null) return;
        Atleta a = escolher("Qual atleta?", new ArrayList<>(e.getAtletas()));
        if (a == null) return;
        s.removerAtleta(t, e, a);
        msg("Atleta removido.");
    }

    static void tecnicoInscrever(Tecnico t) throws RegraNegocioException {
        Equipe e = escolher("Qual equipe vai se inscrever?", t.getEquipes());
        if (e == null) return;
        Campeonato c = escolher("Em qual campeonato?", s.getCampeonatos());
        if (c == null) return;
        s.inscreverEquipe(t, c, e);
        msg("Inscricao enviada! Aguarde a aprovacao do coordenador.");
    }

    static void tecnicoReservar(Tecnico t) throws RegraNegocioException {
        Equipe e = escolher("Reserva para qual equipe?", t.getEquipes());
        if (e == null) return;
        Espaco esp = escolher("Qual espaco?", s.getEspacos());
        if (esp == null) return;
        String dia = pedir("Dia (dd/mm/aaaa):");
        if (dia == null) return;
        Integer ini = pedirInt("Hora de inicio (so a hora, ex: 18):");
        if (ini == null) return;
        Integer fim = pedirInt("Hora de fim (ex: 20):");
        if (fim == null) return;
        s.solicitarReserva(t, e, esp, dia, ini, fim);
        msg("Reserva solicitada! Aguarde a aprovacao do coordenador.");
    }

    static void tecnicoMinhasReservas(Tecnico t) {
        List<Reserva> minhas = new ArrayList<>();
        for (Reserva r : s.getReservas()) {
            if (r.getEquipe().getTecnico() == t) {
                minhas.add(r);
            }
        }
        mostrarTexto("Minhas reservas", textoLista(minhas, "Voce nao tem reservas."));
    }

    static void tecnicoEscalar(Tecnico t) throws RegraNegocioException {
        Equipe e = escolher("Escalar qual equipe?", t.getEquipes());
        if (e == null) return;
        List<Jogo> pendentes = new ArrayList<>();
        for (Jogo j : s.getJogosDaEquipe(e)) {
            if (!j.isRealizado()) {
                pendentes.add(j);
            }
        }
        Jogo j = escolher("Escolha o jogo:", pendentes);
        if (j == null) return;

        do {
            Atleta a = escolher("Escalar qual atleta?", new ArrayList<>(e.getAtletas()));
            if (a == null) break;
            try {
                s.escalarAtleta(t, j, e, a);
                msg(a.getNome() + " escalado!");
            } catch (RegraNegocioException ex) {
                erro(ex.getMessage()); // erro numa escalacao nao derruba o resto
            }
        } while (confirmar("Escalar outro atleta?"));
    }

    static void tecnicoEstatisticas(Tecnico t) {
        Equipe e = escolher("Estatisticas de qual equipe?", t.getEquipes());
        if (e == null) return;
        String texto = e.getEstatisticas() + "\nNivel medio do elenco: " + String.format("%.1f", e.nivelMedio())
                + "\n\nJOGOS:\n" + textoLista(s.getJogosDaEquipe(e), "(nenhum jogo)");
        mostrarTexto("Estatisticas", texto);
    }

    // ============================ menu do coordenador ============================

    static void menuCoordenador() {
        Coordenador c = (Coordenador) logado;
        String[] ops = {"Cadastrar campeonato", "Editar campeonato", "Remover campeonato",
                "Aprovar inscricoes", "Gerar tabela de jogos", "Adicionar jogo manual",
                "Registrar placar", "Alterar horario de jogo", "Ver classificacao", "Encerrar campeonato",
                "Cadastrar espaco", "Editar espaco", "Manutencao do espaco", "Remover espaco",
                "Buscar espacos", "Historico de uso do espaco", "Aprovar/rejeitar reservas",
                "Suspender/liberar atleta", "Enviar comunicado", "Relatorios e estatisticas",
                "Notificacoes (" + c.getNotificacoes().size() + ")", "Sair"};
        int op = menu("Coordenador: " + c.getNome(), ops);
        if (op == -1 || op == 21) {
            logado = null;
            return;
        }
        try {
            switch (op) {
                case 0: coordCriarCampeonato(c); break;
                case 1: coordEditarCampeonato(c); break;
                case 2: coordRemoverCampeonato(c); break;
                case 3: coordInscricoes(c); break;
                case 4: coordGerarTabela(c); break;
                case 5: coordAdicionarJogo(c); break;
                case 6: coordPlacar(c); break;
                case 7: coordHorario(c); break;
                case 8: coordClassificacao(); break;
                case 9: coordEncerrar(c); break;
                case 10: coordCriarEspaco(c); break;
                case 11: coordEditarEspaco(c); break;
                case 12: coordManutencao(c); break;
                case 13: coordRemoverEspaco(c); break;
                case 14: buscarEspacos(); break;
                case 15: coordHistoricoEspaco(); break;
                case 16: coordReservas(c); break;
                case 17: coordSuspender(c); break;
                case 18: coordComunicado(c); break;
                case 19: coordRelatorios(); break;
                case 20: mostrarNotificacoes(); break;
            }
        } catch (RegraNegocioException ex) {
            erro(ex.getMessage());
        } catch (NumberFormatException ex) {
            erro("Digite um numero valido");
        }
    }

    static void coordCriarCampeonato(Coordenador c) throws RegraNegocioException {
        String nome = pedir("Nome do campeonato:");
        if (nome == null) return;
        String mod = pedir("Modalidade (ex: Futsal, Volei):");
        if (mod == null) return;
        String reg = pedir("Regulamento:");
        if (reg == null) return;
        s.criarCampeonato(c, nome, mod, reg);
        msg("Campeonato criado! Todos os usuarios foram notificados.");
    }

    static void coordEditarCampeonato(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        String nome = JOptionPane.showInputDialog("Novo nome:", camp.getNome());
        if (nome == null) return;
        String reg = JOptionPane.showInputDialog("Novo regulamento:", camp.getRegulamento());
        if (reg == null) return;
        s.editarCampeonato(c, camp, nome, reg);
        msg("Campeonato atualizado.");
    }

    static void coordRemoverCampeonato(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Remover qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        if (confirmar("Tem certeza que quer remover " + camp.getNome() + "?")) {
            s.removerCampeonato(c, camp);
            msg("Removido.");
        }
    }

    static void coordInscricoes(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        Equipe e = escolher("Inscricoes pendentes:", new ArrayList<>(camp.getPendentes()));
        if (e == null) return;
        boolean aprovar = confirmar("Aprovar a equipe " + e.getNome() + "?\n(Nao = rejeitar)");
        s.responderInscricao(c, camp, e, aprovar);
        msg("Feito.");
    }

    static void coordGerarTabela(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Gerar tabela de qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        s.gerarTabela(c, camp);
        mostrarTexto("Tabela de jogos", textoLista(camp.getJogos(), ""));
    }

    static void coordAdicionarJogo(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        if (camp.getInscritas().size() < 2) {
            msg("O campeonato precisa de pelo menos 2 equipes aprovadas.");
            return;
        }
        // se cancelar a escolha vira null e o Jogo lanca a excecao (regra 4)
        Equipe e1 = escolher("Equipe 1:", new ArrayList<>(camp.getInscritas()));
        Equipe e2 = escolher("Equipe 2:", new ArrayList<>(camp.getInscritas()));
        Jogo j = s.adicionarJogo(c, camp, e1, e2);
        msg("Jogo criado: " + j);
    }

    static Jogo escolherJogo(Campeonato camp, boolean soPendentes) {
        List<Jogo> lista = new ArrayList<>();
        for (Jogo j : camp.getJogos()) {
            if (!soPendentes || !j.isRealizado()) {
                lista.add(j);
            }
        }
        return escolher("Escolha o jogo:", lista);
    }

    static void coordPlacar(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        Jogo j = escolherJogo(camp, true);
        if (j == null) return;
        Integer g1 = pedirInt("Gols de " + j.getEquipe1().getNome() + ":");
        if (g1 == null) return;
        Integer g2 = pedirInt("Gols de " + j.getEquipe2().getNome() + ":");
        if (g2 == null) return;
        s.registrarPlacar(c, camp, j, g1, g2);
        mostrarTexto("Classificacao atualizada", camp.getTabelaTexto());
    }

    static void coordHorario(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        Jogo j = escolherJogo(camp, true);
        if (j == null) return;
        String dia = pedir("Novo dia (dd/mm/aaaa):");
        if (dia == null) return;
        Integer hora = pedirInt("Nova hora (ex: 19):");
        if (hora == null) return;
        s.alterarHorarioJogo(c, j, dia, hora);
        msg("Horario alterado e atletas notificados.");
    }

    static void coordClassificacao() {
        Campeonato camp = escolher("Qual campeonato?", s.getCampeonatos());
        if (camp == null) return;
        mostrarTexto("Classificacao", camp.getTabelaTexto() + "\nJOGOS:\n" + textoLista(camp.getJogos(), "(sem jogos)"));
    }

    static void coordEncerrar(Coordenador c) throws RegraNegocioException {
        Campeonato camp = escolher("Encerrar qual campeonato?", s.getCampeonatosAbertos());
        if (camp == null) return;
        s.encerrarCampeonato(c, camp);
        msg("Campeonato encerrado. Nao aceita mais inscricoes.");
    }

    static void coordCriarEspaco(Coordenador c) throws RegraNegocioException {
        int tipo = menu("Tipo de espaco", new String[]{"Quadra", "Campo", "Ginasio", "Piscina"});
        if (tipo == -1) return;
        String nome = pedir("Nome do espaco:");
        if (nome == null) return;
        String local = pedir("Localizacao:");
        if (local == null) return;
        Integer cap = pedirInt("Capacidade:");
        if (cap == null) return;
        Integer abre = pedirInt("Abre as (hora, ex: 7):");
        if (abre == null) return;
        Integer fecha = pedirInt("Fecha as (hora, ex: 22):");
        if (fecha == null) return;

        Espaco esp;
        if (tipo == 0) {
            String piso = pedir("Tipo de piso:");
            esp = new Quadra(nome, local, cap, abre, fecha, piso);
        } else if (tipo == 1) {
            String grama = pedir("Tipo de grama:");
            esp = new Campo(nome, local, cap, abre, fecha, grama);
        } else if (tipo == 2) {
            esp = new Ginasio(nome, local, cap, abre, fecha, confirmar("Tem arquibancada?"));
        } else {
            Integer raias = pedirInt("Numero de raias:");
            if (raias == null) return;
            esp = new Piscina(nome, local, cap, abre, fecha, raias);
        }
        s.cadastrarEspaco(c, esp);
        msg("Espaco cadastrado!");
    }

    static void coordEditarEspaco(Coordenador c) throws RegraNegocioException {
        Espaco esp = escolher("Editar qual espaco?", s.getEspacos());
        if (esp == null) return;
        String nome = JOptionPane.showInputDialog("Nome:", esp.getNome());
        if (nome == null) return;
        String local = JOptionPane.showInputDialog("Localizacao:", esp.getLocalizacao());
        if (local == null) return;
        Integer cap = pedirInt("Capacidade (atual " + esp.getCapacidade() + "):");
        if (cap == null) return;
        Integer abre = pedirInt("Abre as (atual " + esp.getHoraAbre() + "):");
        if (abre == null) return;
        Integer fecha = pedirInt("Fecha as (atual " + esp.getHoraFecha() + "):");
        if (fecha == null) return;
        s.editarEspaco(c, esp, nome, local, cap, abre, fecha);
        msg("Espaco atualizado.");
    }

    static void coordManutencao(Coordenador c) throws RegraNegocioException {
        Espaco esp = escolher("Qual espaco?", s.getEspacos());
        if (esp == null) return;
        if (esp.emManutencao()) {
            s.mudarStatusEspaco(c, esp, StatusEspaco.FUNCIONANDO);
            msg(esp.getNome() + " voltou a funcionar.");
        } else {
            s.mudarStatusEspaco(c, esp, StatusEspaco.MANUTENCAO);
            msg(esp.getNome() + " esta em manutencao (reservas pendentes foram rejeitadas).");
        }
    }

    static void coordRemoverEspaco(Coordenador c) throws RegraNegocioException {
        Espaco esp = escolher("Remover qual espaco?", s.getEspacos());
        if (esp == null) return;
        if (confirmar("Remover " + esp.getNome() + "?")) {
            s.removerEspaco(c, esp);
            msg("Removido.");
        }
    }

    static void coordHistoricoEspaco() {
        Espaco esp = escolher("Qual espaco?", s.getEspacos());
        if (esp == null) return;
        mostrarTexto("Historico", s.historicoDoEspaco(esp));
    }

    static void coordReservas(Coordenador c) throws RegraNegocioException {
        Reserva r = escolher("Reservas pendentes:", s.getReservasPendentes());
        if (r == null) return;
        boolean aprovar = confirmar("Aprovar a reserva?\n" + r + "\n(Nao = rejeitar)");
        s.responderReserva(c, r, aprovar);
        msg("Feito.");
    }

    static void coordSuspender(Coordenador c) throws RegraNegocioException {
        Atleta a = escolher("Qual atleta?", s.getAtletas());
        if (a == null) return;
        s.suspenderAtleta(c, a, !a.isSuspenso());
        if (a.isSuspenso()) {
            msg(a.getNome() + " foi SUSPENSO.");
        } else {
            msg(a.getNome() + " foi liberado.");
        }
    }

    static void coordComunicado(Coordenador c) throws RegraNegocioException {
        String m = pedir("Comunicado para todos:");
        if (m == null) return;
        s.enviarComunicado(c, m);
        msg("Comunicado enviado.");
    }

    static void coordRelatorios() {
        String[] ops = {"Completo", "Utilizacao dos espacos", "Taxa de ocupacao", "Jogos por modalidade",
                "Ranking de equipes", "Ranking de atletas"};
        int op = menu("Relatorios", ops);
        String texto = "";
        switch (op) {
            case 0: texto = rel.completo(); break;
            case 1: texto = rel.utilizacaoEspacos(); break;
            case 2: texto = rel.taxaOcupacao(); break;
            case 3: texto = rel.jogosPorModalidade(); break;
            case 4: texto = rel.rankingEquipes(); break;
            case 5: texto = rel.rankingAtletas(); break;
            default: return;
        }
        mostrarTexto("Relatorios", texto);
    }

    // ============================ busca de espacos (tecnico e coordenador) ============================

    static void buscarEspacos() {
        String nome = JOptionPane.showInputDialog("Nome do espaco (deixe vazio para ignorar):");
        if (nome == null) return;
        String[] tipos = {"Todos", "Quadra", "Campo", "Ginasio", "Piscina"};
        int t = menu("Tipo", tipos);
        if (t == -1) return;
        String tipo = "";
        if (t > 0) {
            tipo = tipos[t];
        }
        boolean soDisp = confirmar("Mostrar so espacos disponiveis (sem manutencao)?");

        List<Espaco> achados = s.buscarEspacos(nome, tipo, soDisp);
        String texto = "";
        for (Espaco e : achados) {
            texto += e + "\n   " + e.getDetalhes() + "\n";
        }
        if (achados.isEmpty()) {
            texto = "Nenhum espaco encontrado.";
        }
        mostrarTexto("Espacos encontrados", texto);
    }
}
