package sistema;

import excecoes.*;
import modelo.*;
import util.Util;
import java.util.ArrayList;
import java.util.List;

// aqui ficam as listas (memoria) e as regras de negocio
public class Sistema {

    // constante: codigo que precisa digitar pra se cadastrar como coordenador
    public static final String CODIGO_COORDENADOR = "admin123";

    private List<Usuario> usuarios = new ArrayList<>();
    private List<Equipe> equipes = new ArrayList<>();
    private List<Espaco> espacos = new ArrayList<>();
    private List<Campeonato> campeonatos = new ArrayList<>();
    private List<Reserva> reservas = new ArrayList<>();

    // ================= verificacoes de permissao =================

    private void exigirCoordenador(Usuario u) throws PermissaoNegadaException {
        if (!(u instanceof Coordenador)) {
            throw new PermissaoNegadaException("Apenas coordenadores esportivos podem fazer isso");
        }
    }

    private void exigirDono(Tecnico t, Equipe e) throws PermissaoNegadaException {
        if (e.getTecnico() != t) {
            throw new PermissaoNegadaException("Apenas o tecnico responsavel pode gerenciar a equipe " + e.getNome());
        }
    }

    // ================= usuarios =================

    private void validarCadastro(String nome, String email, String senha) throws RegraNegocioException {
        if (Util.vazio(nome) || Util.vazio(email) || Util.vazio(senha)) {
            throw new RegraNegocioException("Preencha nome, email e senha");
        }
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                throw new RegraNegocioException("Ja existe um usuario com esse email");
            }
        }
    }

    public Atleta cadastrarAtleta(String nome, String email, String senha, String modalidade, int nivel, String disp)
            throws RegraNegocioException {
        validarCadastro(nome, email, senha);
        if (Util.vazio(modalidade)) {
            throw new RegraNegocioException("Informe a modalidade favorita");
        }
        if (nivel < 1 || nivel > 10) {
            throw new RegraNegocioException("O nivel precisa ser de 1 a 10");
        }
        Atleta a = new Atleta(nome, email, senha, modalidade, nivel, disp);
        usuarios.add(a);
        return a;
    }

    public Tecnico cadastrarTecnico(String nome, String email, String senha) throws RegraNegocioException {
        validarCadastro(nome, email, senha);
        Tecnico t = new Tecnico(nome, email, senha);
        usuarios.add(t);
        return t;
    }

    public Coordenador cadastrarCoordenador(String nome, String email, String senha, String codigo)
            throws RegraNegocioException {
        if (!CODIGO_COORDENADOR.equals(codigo)) {
            throw new PermissaoNegadaException("Codigo de coordenador invalido");
        }
        validarCadastro(nome, email, senha);
        Coordenador c = new Coordenador(nome, email, senha);
        usuarios.add(c);
        return c;
    }

    public Usuario login(String email, String senha) throws RegraNegocioException {
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email) && u.verificarSenha(senha)) {
                return u;
            }
        }
        throw new RegraNegocioException("Email ou senha incorretos");
    }

    // ================= equipes =================

    public Equipe criarEquipe(Usuario u, String nome, String modalidade, String horario) throws RegraNegocioException {
        if (!(u instanceof Tecnico)) {
            throw new PermissaoNegadaException("Apenas tecnicos podem criar equipes");
        }
        if (Util.vazio(nome) || Util.vazio(modalidade)) {
            throw new RegraNegocioException("Informe o nome e a modalidade da equipe");
        }
        Tecnico t = (Tecnico) u;
        Equipe e = new Equipe(nome, modalidade, horario, t);
        equipes.add(e);
        t.addEquipe(e);
        return e;
    }

    public void desativarEquipe(Tecnico t, Equipe e) throws PermissaoNegadaException {
        exigirDono(t, e);
        e.setAtiva(false);
    }

    // o atleta pede vaga, o tecnico decide depois
    public void solicitarParticipacao(Atleta a, Equipe e) throws RegraNegocioException {
        if (a.temEquipeNaModalidade(e.getModalidade())) {
            throw new AtletaJaTemEquipeException("Voce ja esta em uma equipe de " + e.getModalidade());
        }
        if (e.getSolicitacoes().contains(a)) {
            throw new RegraNegocioException("Voce ja pediu vaga nessa equipe");
        }
        e.getSolicitacoes().add(a);
        e.getTecnico().receberNotificacao(a.getNome() + " pediu para entrar na equipe " + e.getNome());
    }

    public void responderSolicitacao(Tecnico t, Equipe e, Atleta a, boolean aceitar) throws RegraNegocioException {
        exigirDono(t, e);
        e.getSolicitacoes().remove(a);
        if (aceitar) {
            e.adicionarAtleta(a);
            a.receberNotificacao("Voce foi aceito na equipe " + e.getNome());
        } else {
            a.receberNotificacao("Seu pedido para a equipe " + e.getNome() + " foi recusado");
        }
    }

    public void convocarAtleta(Tecnico t, Equipe e, Atleta a) throws RegraNegocioException {
        exigirDono(t, e);
        e.adicionarAtleta(a);
        a.receberNotificacao("Voce foi convocado para a equipe " + e.getNome() + " (" + e.getModalidade() + ")");
    }

    public void removerAtleta(Tecnico t, Equipe e, Atleta a) throws PermissaoNegadaException {
        exigirDono(t, e);
        e.removerAtleta(a);
        a.receberNotificacao("Voce saiu da equipe " + e.getNome());
    }

    // ================= espacos =================

    public void cadastrarEspaco(Usuario u, Espaco esp) throws RegraNegocioException {
        exigirCoordenador(u);
        if (Util.vazio(esp.getNome())) {
            throw new RegraNegocioException("O espaco precisa de um nome");
        }
        if (esp.getHoraAbre() >= esp.getHoraFecha()) {
            throw new RegraNegocioException("Horario de funcionamento invalido");
        }
        espacos.add(esp);
    }

    public void editarEspaco(Usuario u, Espaco esp, String nome, String local, int cap, int abre, int fecha)
            throws RegraNegocioException {
        exigirCoordenador(u);
        if (abre >= fecha) {
            throw new RegraNegocioException("Horario de funcionamento invalido");
        }
        esp.setNome(nome);
        esp.setLocalizacao(local);
        esp.setCapacidade(cap);
        esp.setHorario(abre, fecha);
    }

    public void removerEspaco(Usuario u, Espaco esp) throws PermissaoNegadaException {
        exigirCoordenador(u);
        espacos.remove(esp);
        reservas.removeIf(r -> r.getEspaco() == esp);
    }

    public void mudarStatusEspaco(Usuario u, Espaco esp, StatusEspaco novo) throws PermissaoNegadaException {
        exigirCoordenador(u);
        esp.setStatus(novo);
        // se entrou em manutencao, as reservas pendentes sao rejeitadas
        if (novo == StatusEspaco.MANUTENCAO) {
            for (Reserva r : reservas) {
                if (r.getEspaco() == esp && r.getStatus() == StatusReserva.PENDENTE) {
                    r.setStatus(StatusReserva.REJEITADA);
                    r.getEquipe().getTecnico().receberNotificacao(
                            "Reserva rejeitada: " + esp.getNome() + " entrou em manutencao");
                }
            }
        }
    }

    // filtros: texto vazio = nao filtra
    public List<Espaco> buscarEspacos(String nome, String tipo, boolean soDisponiveis) {
        List<Espaco> achados = new ArrayList<>();
        for (Espaco e : espacos) {
            if (!Util.vazio(nome) && !e.getNome().toLowerCase().contains(nome.toLowerCase())) {
                continue;
            }
            if (!Util.vazio(tipo) && !e.getTipo().equalsIgnoreCase(tipo)) {
                continue;
            }
            if (soDisponiveis && e.emManutencao()) {
                continue;
            }
            achados.add(e);
        }
        return achados;
    }

    // ================= campeonatos =================

    // regra: so coordenador cadastra campeonato
    public Campeonato criarCampeonato(Usuario u, String nome, String modalidade, String regulamento)
            throws RegraNegocioException {
        exigirCoordenador(u);
        if (Util.vazio(nome) || Util.vazio(modalidade)) {
            throw new RegraNegocioException("Informe nome e modalidade do campeonato");
        }
        Campeonato c = new Campeonato(nome, modalidade, regulamento);
        campeonatos.add(c);
        for (Usuario x : usuarios) {
            x.receberNotificacao("Novo campeonato: " + nome + " (" + modalidade + ")");
        }
        return c;
    }

    public void editarCampeonato(Usuario u, Campeonato c, String nome, String regulamento) throws PermissaoNegadaException {
        exigirCoordenador(u);
        c.setNome(nome);
        c.setRegulamento(regulamento);
    }

    public void removerCampeonato(Usuario u, Campeonato c) throws PermissaoNegadaException {
        exigirCoordenador(u);
        campeonatos.remove(c);
    }

    public void encerrarCampeonato(Usuario u, Campeonato c) throws PermissaoNegadaException {
        exigirCoordenador(u);
        c.encerrar();
    }

    public void inscreverEquipe(Tecnico t, Campeonato c, Equipe e) throws RegraNegocioException {
        exigirDono(t, e);
        c.solicitarInscricao(e);
        for (Usuario u : usuarios) {
            if (u instanceof Coordenador) {
                u.receberNotificacao("Nova inscricao de " + e.getNome() + " no campeonato " + c.getNome());
            }
        }
    }

    public void responderInscricao(Usuario u, Campeonato c, Equipe e, boolean aprovar) throws RegraNegocioException {
        exigirCoordenador(u);
        if (aprovar) {
            c.aprovarInscricao(e);
            e.getTecnico().receberNotificacao("A inscricao de " + e.getNome() + " em " + c.getNome() + " foi APROVADA");
        } else {
            c.rejeitarInscricao(e);
            e.getTecnico().receberNotificacao("A inscricao de " + e.getNome() + " em " + c.getNome() + " foi rejeitada");
        }
    }

    public void gerarTabela(Usuario u, Campeonato c) throws RegraNegocioException {
        exigirCoordenador(u);
        c.gerarTabela();
        for (Equipe e : c.getInscritas()) {
            for (Atleta a : e.getAtletas()) {
                a.receberNotificacao("A tabela de jogos do campeonato " + c.getNome() + " foi gerada");
            }
        }
    }

    public Jogo adicionarJogo(Usuario u, Campeonato c, Equipe e1, Equipe e2) throws RegraNegocioException {
        exigirCoordenador(u);
        return c.adicionarJogo(e1, e2);
    }

    public void registrarPlacar(Usuario u, Campeonato c, Jogo j, int g1, int g2) throws RegraNegocioException {
        exigirCoordenador(u);
        c.registrarPlacar(j, g1, g2);
    }

    public void alterarHorarioJogo(Usuario u, Jogo j, String dia, int hora) throws RegraNegocioException {
        exigirCoordenador(u);
        if (!dia.matches("\\d{2}/\\d{2}/\\d{4}") || hora < 0 || hora > 23) {
            throw new RegraNegocioException("Data (dd/mm/aaaa) ou hora invalida");
        }
        j.alterarHorario(dia, hora);
    }

    // ================= escalacao e suspensao =================

    public void escalarAtleta(Tecnico t, Jogo j, Equipe e, Atleta a) throws RegraNegocioException {
        exigirDono(t, e);
        j.escalar(e, a);
        a.receberNotificacao("Voce foi escalado para: " + j.getEquipe1().getNome() + " x " + j.getEquipe2().getNome());
    }

    public void suspenderAtleta(Usuario u, Atleta a, boolean suspender) throws PermissaoNegadaException {
        exigirCoordenador(u);
        a.setSuspenso(suspender);
        if (suspender) {
            a.receberNotificacao("Voce foi suspenso pela coordenacao");
        } else {
            a.receberNotificacao("Sua suspensao foi encerrada");
        }
    }

    // ================= reservas =================

    private void verificarConflito(Espaco esp, String dia, int ini, int fim) throws ReservaConflitanteException {
        for (Reserva r : reservas) {
            if (r.getStatus() == StatusReserva.REJEITADA) {
                continue;
            }
            if (r.conflita(esp, dia, ini, fim)) {
                throw new ReservaConflitanteException("Conflito de horario com a reserva " + r);
            }
        }
    }

    public Reserva solicitarReserva(Tecnico t, Equipe e, Espaco esp, String dia, int ini, int fim)
            throws RegraNegocioException {
        exigirDono(t, e);
        // regra: espaco em manutencao nao pode ser reservado
        if (esp.emManutencao()) {
            throw new EspacoEmManutencaoException("O espaco " + esp.getNome() + " esta em manutencao");
        }
        if (dia == null || !dia.matches("\\d{2}/\\d{2}/\\d{4}")) {
            throw new RegraNegocioException("Data invalida, use dd/mm/aaaa");
        }
        if (!esp.horarioValido(ini, fim)) {
            throw new RegraNegocioException("Horario fora do funcionamento do espaco ("
                    + Util.hora(esp.getHoraAbre()) + " as " + Util.hora(esp.getHoraFecha()) + ")");
        }
        // regra: reservas nao podem conflitar
        verificarConflito(esp, dia, ini, fim);

        Reserva r = new Reserva(esp, e, dia, ini, fim);
        reservas.add(r);
        for (Usuario u : usuarios) {
            if (u instanceof Coordenador) {
                u.receberNotificacao("Nova reserva pendente: " + r);
            }
        }
        return r;
    }

    public void responderReserva(Usuario u, Reserva r, boolean aprovar) throws RegraNegocioException {
        exigirCoordenador(u);
        if (r.getStatus() != StatusReserva.PENDENTE) {
            throw new RegraNegocioException("Essa reserva ja foi respondida");
        }
        if (aprovar) {
            if (r.getEspaco().emManutencao()) {
                throw new EspacoEmManutencaoException("O espaco " + r.getEspaco().getNome() + " esta em manutencao");
            }
            r.setStatus(StatusReserva.APROVADA);
            r.getEquipe().getTecnico().receberNotificacao("Reserva aprovada: " + r);
        } else {
            r.setStatus(StatusReserva.REJEITADA);
            r.getEquipe().getTecnico().receberNotificacao("Reserva rejeitada: " + r);
        }
    }

    public List<Reserva> getReservasPendentes() {
        List<Reserva> lista = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.getStatus() == StatusReserva.PENDENTE) {
                lista.add(r);
            }
        }
        return lista;
    }

    public String historicoDoEspaco(Espaco esp) {
        String s = "Historico de uso: " + esp.getNome() + "\n\n";
        int cont = 0;
        for (Reserva r : reservas) {
            if (r.getEspaco() == esp) {
                s += r + "\n";
                cont++;
            }
        }
        if (cont == 0) {
            s += "Nenhuma reserva ainda.";
        }
        return s;
    }

    // ================= notificacoes =================

    public void enviarComunicado(Usuario u, String msg) throws RegraNegocioException {
        exigirCoordenador(u);
        if (Util.vazio(msg)) {
            throw new RegraNegocioException("Digite o comunicado");
        }
        for (Usuario x : usuarios) {
            x.receberNotificacao("COMUNICADO: " + msg);
        }
    }

    // ================= sugestao de equipes (extra) =================

    // quanto maior a pontuacao, melhor a equipe pro atleta. -1 = nao pode entrar
    public int calcularScore(Atleta a, Equipe e) {
        if (!e.isAtiva() || a.temEquipeNaModalidade(e.getModalidade())) {
            return -1;
        }
        int score = 0;

        // 1) modalidade favorita
        if (a.getModalidadeFavorita().equalsIgnoreCase(e.getModalidade())) {
            score += 5;
        }

        // 2) historico de participacao nessa modalidade
        for (String h : a.getHistorico()) {
            if (h.toLowerCase().contains(e.getModalidade().toLowerCase())) {
                score += 2;
                break;
            }
        }

        // 3) nivel parecido com o da equipe
        if (e.getAtletas().isEmpty()) {
            score += 1;
        } else {
            double diferenca = Math.abs(a.getNivel() - e.nivelMedio());
            if (diferenca <= 1) {
                score += 3;
            } else if (diferenca <= 2.5) {
                score += 1;
            }
        }

        // 4) horario
        if (a.getDisponibilidade() != null && a.getDisponibilidade().equalsIgnoreCase(e.getHorarioTreino())) {
            score += 3;
        }

        // 5) equipe precisando de reforco
        if (e.precisaReforco()) {
            score += 2;
        }
        return score;
    }

    public List<Equipe> sugerirEquipes(Atleta a) {
        List<Equipe> lista = new ArrayList<>();
        for (Equipe e : equipes) {
            if (calcularScore(a, e) > 0) {
                lista.add(e);
            }
        }
        lista.sort((x, y) -> calcularScore(a, y) - calcularScore(a, x));
        return lista;
    }

    // ================= consultas =================

    public List<Atleta> getAtletas() {
        List<Atleta> lista = new ArrayList<>();
        for (Usuario u : usuarios) {
            if (u instanceof Atleta) {
                lista.add((Atleta) u);
            }
        }
        return lista;
    }

    public List<Equipe> getEquipesAtivas() {
        List<Equipe> lista = new ArrayList<>();
        for (Equipe e : equipes) {
            if (e.isAtiva()) {
                lista.add(e);
            }
        }
        return lista;
    }

    public List<Campeonato> getCampeonatosAbertos() {
        List<Campeonato> lista = new ArrayList<>();
        for (Campeonato c : campeonatos) {
            if (!c.isEncerrado()) {
                lista.add(c);
            }
        }
        return lista;
    }

    public List<Jogo> getJogosDoAtleta(Atleta a) {
        List<Jogo> lista = new ArrayList<>();
        for (Campeonato c : campeonatos) {
            for (Jogo j : c.getJogos()) {
                for (Equipe e : a.getEquipes()) {
                    if (j.envolve(e) && !lista.contains(j)) {
                        lista.add(j);
                    }
                }
            }
        }
        return lista;
    }

    public List<Jogo> getJogosDaEquipe(Equipe e) {
        List<Jogo> lista = new ArrayList<>();
        for (Campeonato c : campeonatos) {
            for (Jogo j : c.getJogos()) {
                if (j.envolve(e)) {
                    lista.add(j);
                }
            }
        }
        return lista;
    }

    public List<Jogo> getTodosJogos() {
        List<Jogo> lista = new ArrayList<>();
        for (Campeonato c : campeonatos) {
            lista.addAll(c.getJogos());
        }
        return lista;
    }

    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Equipe> getEquipes() { return equipes; }
    public List<Espaco> getEspacos() { return espacos; }
    public List<Campeonato> getCampeonatos() { return campeonatos; }
    public List<Reserva> getReservas() { return reservas; }
}
