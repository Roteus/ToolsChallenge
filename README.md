# ToolsChallenge - API de Pagamentos

[![CI](https://github.com/Roteus/ToolsChallenge/actions/workflows/ci.yml/badge.svg)](https://github.com/Roteus/ToolsChallenge/actions/workflows/ci.yml)

API REST de pagamento, consulta e estorno de transações de cartão de crédito.

Java 21, Spring Boot 4, Spring Data JPA, Flyway, H2 / PostgreSQL. Testes com JUnit 5, Mockito, MockMvc, Testcontainers e ArchUnit; cobertura com JaCoCo.

## Como executar

Precisa apenas do JDK 21 (o projeto usa o Maven Wrapper).

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8081` com H2 em memória.

- Swagger: http://localhost:8081/swagger-ui/index.html
- Health: http://localhost:8081/actuator/health
- Requisições de exemplo: [`http/pagamentos.http`](http/pagamentos.http) (HTTP Client do IntelliJ)

Com PostgreSQL (precisa de Docker; o container usa a porta 5433):

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

O console do H2 (`/h2-console`) só fica disponível com o perfil `dev`.

## Como testar

```bash
./mvnw test      # unitários e de fatia, sem Docker
./mvnw verify    # inclui os testes de integração (*IT) com PostgreSQL via Testcontainers
```

O `verify` gera o relatório em `target/site/jacoco/index.html` e falha se a cobertura de linhas ou de branches ficar abaixo de 90%. O mesmo comando roda no GitHub Actions a cada push.

## Endpoints

| Operação | Rota | Sucesso |
|---|---|---|
| Pagamento | `POST /pagamentos` | `201` + `Location` |
| Consulta de todos | `GET /pagamentos?pagina=0&tamanho=50` | `200` + `X-Total-Count` |
| Consulta por id | `GET /pagamentos/{id}` | `200` |
| Estorno | `POST /pagamentos/{id}/estorno` | `200` |
| Consulta do estorno | `GET /pagamentos/{id}/estorno` | `200` |

Exemplo de pagamento:

```bash
curl -i -X POST http://localhost:8081/pagamentos \
  -H "Content-Type: application/json" \
  -d '{
    "transacao": {
      "cartao": "4444********1234",
      "id": "100023568900001",
      "descricao": {
        "valor": "500.50",
        "dataHora": "01/05/2021 18:30:00",
        "estabelecimento": "PetShop Mundo cão"
      },
      "formaPagamento": { "tipo": "AVISTA", "parcelas": "1" }
    }
  }'
```

A resposta segue o JSON do enunciado, com `nsu`, `codigoAutorizacao` e `status` preenchidos. O estorno devolve a mesma estrutura com `status` `CANCELADO`.

A listagem é paginada (`tamanho` de 1 a 100, padrão 50) e ordenada da transação mais recente para a mais antiga.

## Regras de negócio

- `id` único: um id repetido retorna `409`. Aceita letras, números, `-` e `_` (até 50), já que vai na URL.
- `tipo`: `AVISTA` (1 parcela), `PARCELADO LOJA` e `PARCELADO EMISSOR` (2 ou mais).
- `valor` positivo, com até 2 casas decimais.
- `dataHora` no formato `dd/MM/aaaa HH:mm:ss`, com data válida (`31/02` é rejeitado).
- `status`: `AUTORIZADO` ou `NEGADO`; após o estorno, `CANCELADO`. Só pagamentos autorizados podem ser estornados, uma vez.
- O cartão é gravado e devolvido sempre mascarado (`4444********1234`).

O autorizador é simulado (`AutorizadorSimulado`): nega valores acima de `pagamentos.autorizador.limite-aprovacao` (10000.00 por padrão) e aprova os demais.

## Erros

Os erros seguem o formato Problem Details (RFC 9457). Erros de validação listam os campos:

```json
{
  "status": 400,
  "title": "Dados inválidos",
  "detail": "Um ou mais campos da requisição são inválidos.",
  "erros": [{ "campo": "transacao.descricao.valor", "mensagem": "deve ser maior que zero" }]
}
```

- `400`: dados inválidos ou JSON malformado
- `404`: pagamento não encontrado, ou consulta de estorno de pagamento não estornado
- `409`: id já usado, estorno não permitido

## Estrutura

```
br.com.tools.pagamentos
├── common       exceções base, handler de erros, configs, MascaraCartao
└── pagamento
    ├── controller, dto, mapper
    ├── service        PagamentoService, interface Autorizador
    ├── integracao     AutorizadorSimulado
    ├── model, repository, exception
```

O `ArquiteturaTest` (ArchUnit) verifica a direção das dependências entre as camadas.

### Fluxo do pagamento

1. Verifica se já existe pagamento com o id; se existir, retorna `409`.
2. Chama o autorizador, fora de transação, para não segurar conexão com o banco durante a chamada externa.
3. Grava o pagamento com o resultado da autorização.

A chave primária de `pagamento` garante a unicidade mesmo com requisições simultâneas: se duas passarem pelo passo 1 ao mesmo tempo, a segunda falha ao gravar e também recebe `409`.

O estorno usa lock otimista (`@Version`), então dois estornos simultâneos resultam em um sucesso e um `409`.

## Testes

- Domínio e utilitários: testes puros, sem Spring.
- Serviços: Mockito, cobrindo a ordem das chamadas e os cenários de falha.
- Controller: `@WebMvcTest`, comparando as respostas com os JSONs do enunciado (`src/test/resources/contratos`).
- Repositório: `@DataJpaTest` contra o schema do Flyway.
- Integração (`PagamentoApiIT`, `ConcorrenciaIT`): fluxo completo e requisições simultâneas (mesmo id e estornos) em PostgreSQL real.

Os dados de teste são montados com builders (`PagamentoFixture`, `RequisicaoJson`).

## Decisões

- **Valor na resposta:** o exemplo do enunciado mostra `"50.00"` na resposta para uma requisição de `"500.50"`. Tratei como erro de digitação e a API devolve o valor recebido.
- **Pagamento negado** retorna `201`: a transação foi processada e registrada, e a negativa aparece no `status`.
- **`codigoAutorizacao`** vem `null` em transações negadas.
- **Cartão:** o contrato já envia o número mascarado. Se vier o número completo, ele é repassado ao autorizador, mas só a versão mascarada é gravada.
- **Estorno:** `POST` para estornar e `GET` para consultar o estorno.
- **H2 como padrão** para rodar sem instalar nada; as mesmas migrações rodam no PostgreSQL.

## Próximos passos

- Autenticação entre sistemas (OAuth2 client credentials ou mTLS).
- Autorizador real com timeout, retry e circuit breaker.
- Evitar autorização em dobro no caso de requisições simultâneas com o mesmo id: hoje as duas podem chegar ao autorizador antes de o banco recusar a segunda. Com um autorizador real, o id seria reservado antes da chamada e a autorização da tentativa recusada seria desfeita.
- Logs estruturados, métricas e tracing.
