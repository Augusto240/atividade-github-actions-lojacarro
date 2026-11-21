# Testes da LojaCarro

## Como rodar

Back (na pasta deste repositorio):

```
./mvnw clean verify
```

Relatorio de cobertura: `target/site/jacoco/index.html`

Front (na pasta do `lojacarro-frontend`):

```
npx ng test --watch=false --coverage
```

Relatorio de cobertura: `coverage/lojacarro-web/index.html`

## Resultado

| Parte | Testes | Resultado | Cobertura |
|---|---|---|---|
| Back - unitarios (JUnit 5 + Mockito) | 42 | todos passando | 88,7% das linhas, 72,8% dos desvios (JaCoCo) |
| Back - integracao (Spring Boot Test + MockMvc + H2) | 27 | todos passando | (junto com os unitarios) |
| Front (Vitest) | 19 | todos passando | 57% das linhas |

O `verify` falha se a cobertura do back ficar abaixo de 80%.

## Cenarios do back

### Unitarios

`AgendamentoServiceTest`
- agendar em horario livre salva com 30 minutos de duracao
- agendar em horario ocupado da 409 e nao salva nada
- agendar no passado e recusado
- agendar fora do horario da loja (06:30 e 19:45) e recusado
- agendar carro vendido e recusado
- cancelar agendamento futuro muda para CANCELADO
- cancelar agendamento que ja passou e recusado
- cliente nao cancela agendamento de outro cliente (403)
- a lista de horarios do dia marca como ocupado o que bate com um agendamento

`VeiculoServiceTest`
- cadastro salva o veiculo com a foto principal
- ano do modelo antes do ano de fabricacao e recusado
- atualizacao troca os dados do veiculo
- desativar o veiculo cancela os test drives futuros
- nao deixa remover a unica foto

`ArmazenamentoFotosTest`
- PNG valido e salvo com nome aleatorio na pasta
- JPG e WebP reconhecidos pelos primeiros bytes
- PDF com extensao `.jpg` e recusado
- extensao que nao e de imagem e recusada
- foto com mais de 5 MB e recusada
- envio sem foto e recusado
- nome de arquivo com `../` nao sai da pasta de imagens

`UsuarioServiceTest`
- cadastro publico sempre cria CLIENTE com a senha em BCrypt
- e-mail repetido e recusado
- login com senha certa e senha errada
- administrador nao exclui a propria conta

`JwtTokenProviderTest`
- o token gerado guarda o id do usuario
- token assinado com outro segredo e recusado
- token vencido e recusado
- a aplicacao nao sobe sem segredo

Tambem tem os testes do `InputValidator` (validacao usada em vendas e contabilidade), do `Enviar` (RabbitMQ fora do ar
nao derruba a operacao) e do JSON do `LogOperacaoDTO`.

### Integracao

`AutenticacaoIntegrationTest`
- cadastro publico ignora o perfil enviado e cria CLIENTE, sem devolver a senha
- login devolve um token que abre rota protegida
- login com senha errada da 401
- rota protegida sem token da 401
- token falso da 401
- cliente em rota de administrador da 403
- documentacao do Swagger e publica

`VeiculoIntegrationTest`
- administrador cadastra veiculo com foto e a imagem fica publica
- cadastro sem foto ou com arquivo que nao e imagem da 400
- catalogo publico filtra e nao mostra veiculo desativado
- dados enviados sem tipo tambem sao lidos como JSON (como o Swagger manda)

`AgendamentoIntegrationTest`
- horario ocupado da 409 ate 30 minutos depois (10:00 e 10:15 batem, 10:30 passa)
- cancelar libera o horario para outro cliente
- cliente so ve e so cancela os proprios agendamentos
- a lista de horarios do dia mostra o ocupado
- administrador filtra por dia e veiculo e marca como realizado
- veiculo vendido nao aceita agendamento

`GestaoVeiculoIntegrationTest`
- administrador edita veiculo
- edicao com campo vazio da 400 com o motivo
- administrador adiciona e remove fotos (a principal passa para a proxima)
- administrador ve os inativos e reativa
- imagem que nao existe da 404

`ModulosBonusIntegrationTest`
- venda marca o veiculo como vendido e excluir a venda devolve ele para o catalogo
- nao vende o mesmo veiculo duas vezes
- contabilidade cadastra, edita e exclui
- ADM cria e exclui outro administrador
- logs do ADM sem RabbitMQ da 503

## Cenarios do front

- `Catalogo`: mostra um cartao para cada veiculo que a API devolve e avisa quando nao encontra nada
- `Login`: nao chama a API com o formulario vazio e mostra os erros; com os dados preenchidos faz o login
- `AdminVeiculos`: recusa arquivo que nao e imagem e foto com mais de 5 MB antes de enviar, e nao salva veiculo novo
  sem foto
- `VeiculoService`: manda so os filtros preenchidos e cadastra mandando os dados e a foto juntos
- `Agendar`: horario ocupado fica desabilitado e o botao de confirmar so libera depois de escolher um horario livre
- `MeusAgendamentos`: so oferece cancelar para test drive confirmado e no futuro
- Guards: quem nao esta logado vai para o login, cliente e barrado no painel e o administrador entra
- `tokenInterceptor`: coloca o token no cabecalho, nao manda nada sem login e desloga quando a API responde 401
- `AuthService`: guarda o token depois do login e apaga tudo ao sair
