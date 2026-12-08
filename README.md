# LojaCarro

Trabalho final de Desenvolvimento Web para Nuvem. E o back da LojaCarro, uma loja de carros onde o cliente ve o
catalogo, escolhe um veiculo e agenda um test drive de 30 minutos. O administrador cadastra os veiculos com fotos e
cuida dos agendamentos.

Autor: Jose Augusto

O projeto tem 3 repositorios:

- **lojacarro** (este): a API em Spring Boot, entregue como um unico `.jar`
- **lojacarro-frontend**: as telas em Angular
- **lojacarro-log**: o microsservico que recebe os logs pelo RabbitMQ

## 1. O que o sistema faz

- Catalogo publico com busca por marca/modelo e filtro de preco e ano
- Cadastro de cliente e login com JWT (perfis ADMINISTRADOR e CLIENTE)
- Cadastro de veiculos com foto obrigatoria (JPG, PNG ou WebP de ate 5 MB), edicao e exclusao logica
- Agendamento de test drive de 30 minutos, das 07h as 20h, sem deixar dois clientes no mesmo horario
- O cliente ve e cancela so os agendamentos dele
- O administrador filtra os agendamentos por dia, veiculo e situacao e marca como realizado
- Toda operacao vira um log que vai pelo RabbitMQ para o microsservico de log
- Extras: vendas, contabilidade e cadastro de administradores

## 2. Tecnologias

- Java 17, Spring Boot 3.5 (Web, Data JPA, Security, Validation)
- JWT com a biblioteca jjwt e senha com BCrypt
- MySQL 8 (H2 nos testes)
- RabbitMQ (amqp-client)
- Swagger/OpenAPI com springdoc
- JUnit 5, Mockito, MockMvc e JaCoCo
- Angular 22 no front, com testes em Vitest

## 3. Arquitetura

```mermaid
flowchart LR
    navegador[Navegador] --> front[Angular<br/>lojacarro-frontend]
    front -->|REST + JWT| api[API Spring Boot<br/>augusto.jar]
    api --> banco[(MySQL)]
    api --> img[/Pasta IMG<br/>fotos dos veiculos/]
    api -->|"LogOperacaoDTO em JSON, fila augusto"| rabbit[[RabbitMQ]]
    rabbit --> log[lojacarro-log<br/>microsservico]
    log --> arquivo[/operacoes.log/]
    api -.->|"ADM pede os ultimos logs e espera a resposta"| rabbit
```

Dentro da API cada coisa fica na sua camada:

| Pasta | O que tem |
|---|---|
| `controllers` | recebe a requisicao HTTP e devolve a resposta, sem regra de negocio |
| `services` | as regras (conflito de horario, foto valida, BCrypt...) |
| `repository` | acesso ao banco com Spring Data JPA |
| `model` | as entidades do banco |
| `dto` | o que entra e o que sai da API (a senha nunca sai) |
| `security` | JWT, filtro do token e regras de acesso por perfil |
| `exception` | transforma os erros em respostas HTTP com mensagem |
| `rabbitmq` | envio dos logs e consulta do ADM |

### Diagrama entidade-relacionamento

```mermaid
erDiagram
    USUARIO ||--o{ AGENDAMENTO : "agenda"
    VEICULO ||--o{ AGENDAMENTO : "recebe"
    VEICULO ||--|{ FOTO_VEICULO : "tem"
    VEICULO ||--o{ VENDA : "vendido em"

    USUARIO {
        bigint id PK
        varchar nome
        varchar email UK
        varchar senha "hash BCrypt"
        varchar telefone
        enum perfil "ADMINISTRADOR ou CLIENTE"
        datetime criado_em
    }
    VEICULO {
        bigint id PK
        varchar marca
        varchar modelo
        int ano_fabricacao
        int ano_modelo
        varchar cor
        int quilometragem
        enum combustivel
        enum transmissao
        decimal preco
        varchar descricao
        enum situacao "DISPONIVEL, VENDIDO ou INATIVO"
    }
    FOTO_VEICULO {
        bigint id PK
        bigint veiculo_id FK
        varchar arquivo UK "nome UUID na pasta IMG"
        varchar tipo
        bigint tamanho
        bit principal
    }
    AGENDAMENTO {
        bigint id PK
        bigint cliente_id FK
        bigint veiculo_id FK
        datetime inicio
        datetime fim "inicio + 30 min"
        enum situacao "CONFIRMADO, CANCELADO ou REALIZADO"
        datetime criado_em
    }
    VENDA {
        bigint id PK
        bigint veiculo_id FK
        varchar cliente
        decimal valor
        date data_venda
    }
    LANCAMENTO {
        bigint id PK
        varchar descricao
        enum tipo "RECEITA ou DESPESA"
        decimal valor
        date data
    }
```

As chaves estrangeiras impedem agendamento de veiculo ou cliente que nao existe. O e-mail e unico. O veiculo nunca e
apagado de verdade (so fica INATIVO), assim os agendamentos e vendas antigos continuam apontando para ele.

### Regras do agendamento

- O carro precisa estar DISPONIVEL, a data nao pode ter passado e o horario tem que caber entre 07:00 e 20:00
  (o ultimo comeco possivel e 19:30)
- Dois horarios batem quando `inicio existente < meu fim` e `fim existente > meu inicio`. Se bater, a API responde
  **409**. So os CONFIRMADOS contam, entao cancelar libera o horario na hora
- Para dois clientes nao pegarem o mesmo horario ao mesmo tempo, o veiculo e lido com `SELECT ... FOR UPDATE`
  (`@Lock(PESSIMISTIC_WRITE)`). O segundo espera o primeiro terminar e ja enxerga o horario ocupado
- So da para cancelar agendamento futuro. O cliente so cancela o dele, o administrador cancela qualquer um

### Seguranca

- Sem token a API responde 401, com o perfil errado responde 403
- O cadastro publico sempre cria CLIENTE, mesmo que mandem `"perfil": "ADMINISTRADOR"`
- A foto e conferida pelos primeiros bytes do arquivo (nao pela extensao) e salva com nome UUID
- Senha, token e segredos nao aparecem em log nem em resposta
- CORS liberado so para as origens de `CORS_ORIGENS`
- Os segredos vem de variaveis de ambiente

## 4. Rodando o back

Precisa de Java 17 e de um MySQL rodando.

```
./mvnw clean package
SERVER=dev BD_NAME=josecarro BD_USER=root BD_PASS=root java -jar target/augusto.jar
```

A API sobe em http://localhost:8080 e a documentacao dos endpoints fica em
**http://localhost:8080/swagger-ui.html** (o botao Authorize recebe o token do login).

As fotos vao para a pasta `IMG`, criada do lado do `.jar` (fora dele, porque o `.jar` nao pode ser alterado com o
sistema rodando).

Com Docker da para subir tudo junto (MySQL, RabbitMQ, modulo de log, API e front), deixando os 3 repositorios na
mesma pasta:

```
docker compose up --build
```

Front em http://localhost:4200, API em http://localhost:8080 e painel do RabbitMQ em http://localhost:15672.

## 5. Rodando o front

Fica no repositorio `lojacarro-frontend`. Com a API rodando:

```
npm install
npm start
```

Abre em http://localhost:4200. O `proxy.conf.json` manda o que comeca com `/api` para a porta 8080.

## 6. Banco de dados

O Hibernate cria as tabelas sozinho (`ddl-auto=update`). Para comecar com dados de exemplo tem o script
`banco/script-teste.sql`, que recria o banco `josecarro` com as tabelas e os usuarios de demonstracao:

```
mysql -u root -p < banco/script-teste.sql
```

Ele apaga o banco antes, entao e so para teste. Os veiculos sao cadastrados pela tela ou pelo Swagger, porque cada um
precisa de foto.

## 7. Variaveis de ambiente

| Variavel | Para que serve | Padrao |
|---|---|---|
| `SERVER` | perfil: `dev` ou `prod` | obrigatoria |
| `BD_HOST` | host do MySQL (prod) | `localhost` |
| `BD_NAME` | nome do banco | `augusto` no prod |
| `BD_USER` / `BD_PASS` | usuario e senha do MySQL | obrigatorias |
| `JWT_SECRET` | segredo que assina os tokens | obrigatoria no prod |
| `ADMIN_EMAIL` / `ADMIN_SENHA_INICIAL` | cria o primeiro administrador se o banco nao tiver nenhum | `admin@lojacarro.com` / sem senha no prod |
| `CORS_ORIGENS` | enderecos do front que podem chamar a API (aceita `*` na porta) | `http://localhost:*` |
| `PASTA_IMAGENS` | onde salvar as fotos | `IMG` |
| `RABBITMQ_HOST` / `RABBITMQ_USUARIO` / `RABBITMQ_SENHA` | RabbitMQ | `localhost` / `aluno` / sem senha |

Exemplo do prod:

```
SERVER=prod BD_USER=augusto BD_PASS=... JWT_SECRET=... ADMIN_SENHA_INICIAL=... RABBITMQ_SENHA=... java -jar augusto.jar
```

Sem `JWT_SECRET` a aplicacao nem sobe no prod.

## 8. Testes

```
./mvnw clean verify
```

Roda 69 testes (42 unitarios com JUnit 5 e Mockito, 27 de integracao com MockMvc e H2) e o JaCoCo exige pelo menos
80% de cobertura. O relatorio fica em `target/site/jacoco/index.html`. Os cenarios testados e os resultados estao em
[docs/testes.md](docs/testes.md).

No front: `npx ng test --watch=false --coverage` (19 testes com Vitest).

## 9. Endereco publicado

Na EC2 do professor, tudo na mesma maquina (back, front, MySQL e RabbitMQ):

- Front: http://18.231.138.24:4200
- API: http://18.231.138.24:8080 (Swagger em `/swagger-ui.html`)

Na EC2 o MySQL e o RabbitMQ ficam em `localhost` (usuario `aluno`, banco `augusto`). O back vai como `augusto.jar`, o
modulo de log como `lojacarro-log.jar` e o front como um `.zip` com os arquivos do `ng build`, servido por qualquer
servidor de arquivos (`python3 -m http.server 4200`). O front usa rotas com `#` (`/#/veiculos`), entao nao precisa
configurar nada no servidor, e chama a API no mesmo endereco, na porta 8080. Para criar o banco e os usuarios de
demonstracao na EC2 tem o `banco/script-aws.sql`.

## 10. Usuarios de demonstracao

Criados pelo `banco/script-teste.sql`. Sao so para teste, nao valem para producao:

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador | admin@lojacarro.com | admin123 |
| Cliente | maria@email.com | cliente123 |
| Cliente | joao@email.com | cliente123 |

## Endpoints principais

A lista completa esta no Swagger. Resumo:

| Metodo | Rota | Quem pode |
|---|---|---|
| POST | `/auth/cadastro` | todo mundo (cria CLIENTE) |
| POST | `/auth/login` | todo mundo |
| GET | `/veiculos?busca=&precoMin=&precoMax=&anoMin=&anoMax=` | todo mundo |
| GET | `/veiculos/{id}` | todo mundo |
| GET | `/veiculos/{id}/horarios?data=` | todo mundo |
| GET | `/imagens/{arquivo}` | todo mundo |
| POST | `/agendamentos` | CLIENTE |
| GET | `/agendamentos/meus` | logado |
| PATCH | `/agendamentos/{id}/cancelar` | dono do agendamento ou ADMINISTRADOR |
| GET, POST, PUT, DELETE | `/admin/veiculos` | ADMINISTRADOR |
| POST, DELETE | `/admin/veiculos/{id}/fotos` | ADMINISTRADOR |
| PATCH | `/admin/veiculos/{id}/vendido` e `/reativar` | ADMINISTRADOR |
| GET | `/admin/agendamentos?data=&veiculoId=&situacao=` | ADMINISTRADOR |
| PATCH | `/admin/agendamentos/{id}/realizado` | ADMINISTRADOR |
| CRUD | `/vendas`, `/contabilidade`, `/adm/administradores` | ADMINISTRADOR |
| GET | `/adm/logs` | ADMINISTRADOR |

## Logs pelo RabbitMQ

Toda operacao (login, cadastro de veiculo, agendamento, cancelamento...) vira uma mensagem na fila `augusto`. A
mensagem e o DTO `LogOperacaoDTO` em JSON:

```json
{
  "modulo": "AGENDAMENTO",
  "operacao": "AGENDAMENTO_CRIADO",
  "dataHora": "2026-11-21T10:00:12",
  "usuarioId": 2,
  "usuarioNome": "Maria Oliveira",
  "registroId": 1,
  "descricao": "Test drive do Honda Civic EXL 2022 em 2026-11-22T10:00",
  "requestId": "39097a1c"
}
```

O ADM e o unico que vai e volta: em `GET /adm/logs` ele manda um pedido pela fila e espera a resposta do
`lojacarro-log` com as ultimas operacoes (usando `replyTo` e `correlationId`). Se o RabbitMQ cair, a operacao e salva
do mesmo jeito e so fica um erro no log da API.
