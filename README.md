# Giro Certo

Controle de estoque para pequeno comércio de bairro, desenvolvido como MVP da
Experiência Prática da disciplina de Projeto de Software.

O parceiro comunitário é a **Casa de Ração – Quase Tudo**, loja de bairro em São
Benedito, Santa Luzia (MG). O problema diagnosticado é a ausência de dado
confiável de estoque: a baixa das vendas é feita de memória, o fiado divide
espaço com a movimentação no mesmo caderno e a ruptura só é descoberta com o
cliente no balcão.

## O que o MVP entrega

- Autenticação com dois perfis (ADMIN e OPERADOR) e senha em hash BCrypt.
- Cadastro de produto com código de barras, unidade (UN/KG), custo, preço,
  estoque mínimo e validade.
- Baixa de venda e entrada de mercadoria em transação única com o saldo.
- Ajuste de inventário com justificativa.
- Alertas automáticos de ruptura, risco de ruptura e validade próxima,
  gerados no instante da movimentação.
- Lista de alertas ordenada por gravidade.
- Relatório de giro do período com classificação ABC.
- Histórico de movimentações por produto.

## Stack

| Item | Escolha |
|---|---|
| Linguagem | Java 21 (compila com release 21; roda em JDKs mais novos) |
| Framework | Spring Boot 3.5 (MVC + Thymeleaf + Validation + Security) |
| Persistência | Spring JDBC (JdbcTemplate) com SQL explícito |
| Banco | SQLite embarcado, arquivo local |
| Build | Maven |
| Testes | JUnit 5 e AssertJ |

Sem front-end separado e sem CDN: o Bootstrap não é usado porque o CSS é
próprio, servido do próprio pacote. O sistema funciona offline.

## Como rodar

Pré-requisito: Java 21 ou superior.

```bash
mvn spring-boot:run
```

Ou gerando o JAR executável:

```bash
mvn clean package
java -jar target/giro-certo-0.1.0.jar
```

Acesse http://localhost:8080.

### Primeiro acesso

Na primeira execução o sistema cria o usuário `admin` com a senha definida em
`girocerto.senha-inicial` (padrão `admin123`). **Troque a senha no primeiro
acesso**, em *Senha*, no menu.

### Dados de demonstração

```bash
java -jar target/giro-certo-0.1.0.jar --girocerto.demo=true
```

O modo demo só carrega dados quando o catálogo está vazio.

## Configuração

Tudo por variável de ambiente ou `application.properties`:

| Propriedade | Variável | Padrão |
|---|---|---|
| `girocerto.db-path` | `GIROCERTO_DB` | `./dados/girocerto.db` |
| `girocerto.senha-inicial` | `GIROCERTO_SENHA_INICIAL` | `admin123` |
| `girocerto.dias-alerta-validade` | `GIROCERTO_DIAS_VALIDADE` | `30` |
| `server.port` | — | `8080` |

A pasta do banco é criada automaticamente na inicialização. O schema é
idempotente (`schema.sql`, com `CREATE TABLE IF NOT EXISTS`) e roda a cada
subida, sem apagar dados.

## Estrutura

```
src/main/java/br/com/girocerto
├── config      SecurityConfig, SeedConfig, DemoSeedConfig
├── domain      Produto, Movimento, Alerta, Usuario
├── repository  JdbcTemplate: produto, movimento, alerta, usuário, parâmetro
├── service     EstoqueService, AlertaService, RelatorioService, UsuarioService
└── web         controllers, formulários e modelos de tela
src/main/resources
├── schema.sql
├── static/css/estilo.css
└── templates   Thymeleaf (login, home, movimentação, produtos, alertas, relatório)
```

Fluxo central: o controller recebe o código de barras, o `EstoqueService` abre
transação, relê o saldo, valida, grava o movimento, atualiza o saldo e chama o
`AlertaService` para abrir ou resolver alerta no mesmo commit.

## Decisões que valem registro

- **SQLite** porque a loja tem uma pessoa no balcão e internet instável. O banco
  é um arquivo, não um serviço.
- **Sem ORM** porque são cinco tabelas e o SQL explícito é auditável.
- **Alertas nascem na transação da movimentação**, não em job. É o que garante o
  diferencial de "controle que se mantém sozinho".
- **Migração** é feita por schema idempotente aplicado na subida. Se o projeto
  crescer, o passo natural é trocar por Flyway mantendo os mesmos scripts.
- **Testes** cobrem a regra de estoque com SQLite temporário por teste, sem subir
  servidor.

## Segurança implementada

- BCrypt com custo 12, salt por senha, campo de 60 caracteres.
- CSRF em todos os POST, sessão renovada no login, `HttpOnly` e `SameSite`.
- Autorização por rota: ajuste de inventário e cadastro exigem ADMIN.
- Consultas parametrizadas em 100% dos acessos.
- Erro tratado sem stack trace, sem SQL e sem caminho de arquivo.
- CSP restritiva, `X-Content-Type-Options` e `X-Frame-Options: DENY`.

## Acessibilidade implementada

- Rótulo persistente em todos os campos, com `for`/`id`.
- Alvos de toque com no mínimo 44 px e foco visível de 3 px.
- Contraste conferido nos pares de cor usados.
- Alertas com texto, ícone e cor, nunca apenas cor.
- Layout em coluna única abaixo de 860 px.

## Limites conhecidos

- Não emite nota fiscal e não integra marketplace, por decisão de escopo.
- Não controla lote: a validade é um campo do produto, o que atende um lote por
  vez. Lotes múltiplos ficam para a próxima iteração.
- O controle de fiado continua no caderno, por minimização de dado pessoal.
- SQLite serializa escrita: serve um balcão, não vários caixas em rede.

## Licença

Uso acadêmico.
