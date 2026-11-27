# Sistema de Gerenciamento de Espaços Esportivos e Campeonatos Universitários

Trabalho final de POO (Java). Interface gráfica com `JOptionPane`.

**Integrantes / quem fez cada parte:** (preencher)
**Repositório Git:** (colocar o link)

## Como rodar

IDE (Eclipse / IntelliJ / VS Code): importar a pasta `src` e rodar `principal.Main`.

Pelo terminal (precisa do JDK 11+):

```
javac -d out $(find src -name "*.java")
java -cp out principal.Main
```

No Windows (PowerShell): `javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`

Ao abrir, o programa pergunta se quer carregar **dados de exemplo**. Logins de teste (senha `123`):

| Perfil | Email |
|---|---|
| Coordenador | coord@uni.com |
| Técnico | tec1@uni.com (Raio FC e Vôlei Sol) / tec2@uni.com (Trovão Futsal) |
| Atleta sem equipe | atleta@uni.com |

Para cadastrar um coordenador novo, o código é `admin123` (constante em `Sistema`).

`principal.Demo` roda no console e mostra cada regra de negócio gerando erro (útil pra testar).

## Pacotes

| Pacote | Conteúdo |
|---|---|
| `modelo` | Usuario (abstrata), Atleta, Tecnico, Coordenador, Equipe, Espaco (abstrata), Quadra, Campo, Ginasio, Piscina, Reserva, Jogo, Campeonato, LinhaClassificacao e os enums de status |
| `excecoes` | RegraNegocioException e as exceções de cada regra |
| `interfaces` | Notificavel, Pontuavel |
| `sistema` | Sistema (listas + regras), Relatorios, DadosExemplo |
| `util` | Util (métodos estáticos) |
| `principal` | Main (interface gráfica) e Demo (console) |

## Onde está cada conceito de POO

| Conceito | Onde |
|---|---|
| Classes e objetos | todas as classes de `modelo` |
| Encapsulamento | atributos `private` com getters/setters. Ex: senha do `Usuario` só é acessada por `verificarSenha()` |
| Escopo e pacotes | 6 pacotes; `private` nos atributos, `public` só no que é usado fora |
| Constantes | `Sistema.CODIGO_COORDENADOR`, `Equipe.MIN_ATLETAS`, `Usuario.MAX_NOTIFICACOES`, `Relatorios.DIAS_PERIODO` |
| Atributos e métodos estáticos | contador de id em `Usuario`, `Equipe`, `Espaco`...; `Util.hora()`, `Util.vazio()`, `Usuario.getTotalUsuarios()` |
| Herança | `Atleta/Tecnico/Coordenador extends Usuario`; `Quadra/Campo/Ginasio/Piscina extends Espaco` |
| Polimorfismo | `getTipo()`, `getPermissoes()` e `getDetalhes()` diferentes em cada subclasse; rankings usam a interface `Pontuavel` para equipes e atletas ao mesmo tempo |
| Classes abstratas | `Usuario` e `Espaco` |
| Interfaces | `Notificavel` (Usuario), `Pontuavel` (Atleta, Equipe), `Comparable` (LinhaClassificacao) |
| Tratamento de exceções | pacote `excecoes` (checked, todas filhas de `RegraNegocioException`); `try/catch` no `Main` mostra o erro em uma janela |

## Onde está cada regra de negócio

| Regra | Onde é verificada | Exceção |
|---|---|---|
| 1. Atleta não pode estar em 2 equipes da mesma modalidade | `Equipe.adicionarAtleta()` | AtletaJaTemEquipeException |
| 2. Reservas conflitantes | `Sistema.solicitarReserva()` / `Reserva.conflita()` | ReservaConflitanteException |
| 3. Só coordenador cadastra campeonato | `Sistema.criarCampeonato()` | PermissaoNegadaException |
| 4. Jogo precisa de equipes | construtor de `Jogo` | JogoSemEquipesException |
| 5. Espaço em manutenção não reserva | `Sistema.solicitarReserva()` | EspacoEmManutencaoException |
| 6. Campeonato encerrado sem inscrição | `Campeonato.solicitarInscricao()` | CampeonatoEncerradoException |
| 7. Atleta suspenso não é escalado | `Jogo.escalar()` | AtletaSuspensoException |
| Só o técnico responsável gerencia a equipe | `Sistema.exigirDono()` | PermissaoNegadaException |

## Funcionalidades por perfil

- **Atleta:** cadastro, ver campeonatos, pedir vaga em equipe, ver sugestão de equipes (extra), histórico, jogos e resultados, estatísticas, notificações.
- **Técnico:** criar equipe, ver elenco, convocar, aceitar pedidos, remover atleta, inscrever em campeonato, reservar espaço, escalação, estatísticas, buscar espaços.
- **Coordenador:** CRUD de campeonatos e espaços, aprovar inscrições e reservas, gerar tabela (todos contra todos), registrar placar (classificação atualiza sozinha), alterar horário de jogo, suspender atleta, comunicados, relatórios.

## Extras implementados

- **Sistema inteligente de formação de equipes:** `Sistema.calcularScore()` / `sugerirEquipes()`. Pontua por modalidade favorita, histórico, nível parecido com a média da equipe, horário de disponibilidade e se a equipe precisa de reforço.
- **Interface gráfica com JOptionPane:** classe `Main`.

## Observações

- Os dados ficam em listas na memória (`Sistema`), então somem ao fechar o programa.
- Os textos estão sem acento de propósito, pra não dar problema de codificação em algumas IDEs.
- Taxa de ocupação = horas reservadas aprovadas ÷ (horas de funcionamento × 30 dias).
