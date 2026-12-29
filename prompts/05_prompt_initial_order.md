# Prompt — back-order-management: endpoint POST /order/events

## 0. Como interpretar este documento (LEIA PRIMEIRO)

- Cada campo abaixo é uma **regra obrigatória**.
- `N/A` = não se aplica. Não implemente nada relacionado.
- Campo **ausente ou em branco** = informação não fornecida. **Pare e pergunte**; não infira.
- Regras de negócio, contrato (rotas, campos, status codes) e persistência são **decisões reservadas ao humano**. Não altere, não "melhore" e não complete por conta própria.
- Em caso de conflito entre este documento e o código existente, **pare e pergunte**.
- Itens marcados com **(CONFIRMAR)** ainda não foram validados pelo humano: **pare e pergunte antes de implementar**.

---

## 1. Atividade

**atividade principal:** Criação do endpoint genérico de eventos do pedido de compra (`POST /order/events`) no microserviço **back-order-management**. Um único endpoint trata todo o fluxo do pedido, de acordo com o tipo de evento enviado no corpo.

**objetivo de negócio:** Gerenciar o fluxo de compra dos produtos que serão vendidos na loja (pedido de compra ao fornecedor, recebimento com conferência, aprovação para pagamento e pagamento). Ao final do fluxo (pedido pago), o serviço avisa o estoque, via RabbitMQ, para inserir os itens no estoque.

**ator/consumidor:** Front.

**fora de escopo (NÃO implementar):**

- Quarentena do excesso de itens recebidos.
- Padrão outbox para reenvio da mensagem ao estoque.
- Lock otimista / controle de concorrência.
- Autenticação/autorização.
- Qualquer item não descrito neste documento: **pergunte**.

---

## 2. Arquitetura e padrões

**arquitetura:** Hexagonal, igual ao Back Product Management e ao Back Stock Management (adapter/input/controller com dto e mapper; adapter/output com logger, mapper e repository; config; core com exception, model e usecase; port input e output).

**desenho do fluxo:** `controller >> usecase >> repository`. O usecase, além de salvar o pedido na base de order, **publica mensagem no RabbitMQ** somente no evento `ORDER_FINALIZED`.

**nomenclatura:** Seguir o que já existe no projeto (pacote base `br.com.back.order.management`) e o padrão de Product e Stock.

**restrições técnicas:**

- Java 25, Spring 4.2.0 (versões informadas pelo humano; se houver incompatibilidade, **pare e pergunte**).
- **Proibido MapStruct**: mappers escritos à mão.
- Usar Resilience4j (retry), Feign (chamada ao Product) e Flyway (migração).

---

## 3. Contrato HTTP

**método e rota:** `POST /order/events`

**headers:** `Idempotency-Key`, chave gerada pelo front a cada envio, obrigatória no `ORDER_ISSUED`.

**tipos de evento (campo `eventType`):**

`ORDER_ISSUED`, `ORDER_RECEIVED`, `ORDER_WAITING_PAYMENT`, `ORDER_FINALIZED`, `ORDER_CANCELED`.

Os status `ORDER_APPROVED`, `ORDER_APPROVED_LESS_ITEMS` (nome provisório) e `ORDER_REJECTED` são **resultados da conferência** feita no `ORDER_RECEIVED`, não eventos enviados pelo front.

**modelo de request:**

`ORDER_ISSUED` (não leva id; id do pedido e dos itens são gerados pelo sistema):

```json
{
   "eventType": "ORDER_ISSUED",
   "supplier": "string",
   "items": [
      { "sku": "string", "quantity": 1, "unitPrice": 10.50 }
   ]
}
```

`ORDER_RECEIVED` (itens da nota, para conferência com o pedido):

```json
{
   "eventType": "ORDER_RECEIVED",
   "supplier": "string",
   "orderId": 1,
   "items": [
      { "sku": "string", "quantity": 1 }
   ]
}
```

`ORDER_WAITING_PAYMENT`, `ORDER_FINALIZED` e `ORDER_CANCELED`:

```json
{
   "eventType": "ORDER_WAITING_PAYMENT",
   "supplier": "string",
   "orderId": 1
}
```

**modelo de response:**

```json
{
   "orderId": 1,
   "status": "ORDER_ISSUED",
   "orderValue": 105.00
}
```

**status codes esperados:**

| Status | Quando se aplica |
|--------|------------------|
| 201 | Pedido criado (`ORDER_ISSUED`). Com a mesma chave de idempotência, devolve o pedido já criado. |
| 200 | Demais eventos processados com sucesso. |
| 400 | Payload inválido (falha de validação), incluindo SKU repetido na mesma requisição. |
| 404 | Pedido inexistente, ou SKU inexistente/inativo no serviço de Product. |
| 409 | Transição de status não permitida, incluindo evento repetido (transição já ocorrida). |
| 422 | Itens da nota diferentes dos itens do pedido: entrega rejeitada, pedido continua em aberto. |
| 503 | Serviço de Product indisponível, ou falha na publicação no RabbitMQ após esgotar o retry. |

**modelo de erro:** Mesmo formato padrão de corpo de erro do Product e do Stock.

**idempotência:**

- `ORDER_ISSUED` duplicado (mesma chave de idempotência) **não cria novo pedido**: devolve o pedido já criado.
- Pedidos iguais enviados em momentos diferentes (chaves diferentes) são permitidos.
- Demais eventos repetidos devolvem 409 (a transição já ocorreu).
- A chave fica na coluna `idempotency_key` de `order_table`, com constraint UNIQUE.

---

## 4. Validações de entrada

| Campo | tipo | Obrigatório | Validações |
|-------|------|-------------|------------|
| eventType | string (enum) | sim | Deve ser um dos tipos de evento listados |
| supplier | string | sim (todos os eventos) | Não nulo, não vazio |
| items | lista | sim (`ORDER_ISSUED` e `ORDER_RECEIVED`) | Pelo menos 1 item; **sem SKU repetido** (400) |
| items[].sku | string | sim | Não vazio; deve existir e estar ativo no serviço de Product |
| items[].quantity | inteiro | sim | Maior que zero |
| items[].unitPrice | decimal | sim (`ORDER_ISSUED`) | Maior que zero |
| orderId | número | sim (demais eventos) | Não nulo |

**validação de SKU:** via Feign client, `GET` por SKU no serviço de Product. Esse endpoint **ainda não existe e será criado no Product** (hoje o Product só tem listagem paginada). SKU inexistente ou **inativo** conta como inexistente → 404. Product fora do ar → 503. Contrato exato do GET: **CONFIRMAR** com o humano ao criar no Product.

---

## 5. Regras de negócio

**regras principais (por evento):**

1. `ORDER_ISSUED`: valida SKUs no Product, calcula o valor do pedido, salva pedido e itens com status `ORDER_ISSUED`.
2. `ORDER_RECEIVED`: **um passo só**. Não existe estado `ORDER_RECEIVED` persistido. O evento traz os itens da nota, o sistema compara com os itens do pedido e já decide:
   - Itens e quantidades batem → `ORDER_APPROVED`.
   - Quantidade menor → `ORDER_APPROVED_LESS_ITEMS`: sobrescreve a quantidade do item com a recebida e recalcula o valor do pedido.
   - Quantidade maior → aceita só o acordado (`ORDER_APPROVED`); o excesso é ignorado por enquanto (quarentena fora de escopo).
   - Itens diferentes do pedido → entrega rejeitada, retorna 422, pedido continua em aberto. **Não persiste `ORDER_REJECTED`**: mantém o status anterior, não altera o pedido e registra o ocorrido no log.
3. `ORDER_WAITING_PAYMENT`: pedido aprovado passa a aguardar pagamento.
4. `ORDER_FINALIZED`: pedido pago e concluído. Salva o status e **publica no RabbitMQ uma mensagem por item** (ver seção 7).
5. `ORDER_CANCELED`: encerra o pedido. O pedido **permanece no banco** (histórico mantido, nada é apagado).

**regras de unicidade:** Chave de idempotência única no `ORDER_ISSUED`; mesmo SKU não se repete no mesmo pedido.

**valores default:** status inicial `ORDER_ISSUED`; `order_date` = data de hoje; `update_date` = momento atual, atualizado a cada evento.

**campos calculados/derivados:** `order_value` = soma de (`quantity` × `unit_price`) de cada item. Recalculado na quantidade menor.

**estados e transições:**

```
ORDER_ISSUED > (ORDER_APPROVED | ORDER_APPROVED_LESS_ITEMS) > ORDER_WAITING_PAYMENT > ORDER_FINALIZED
```

A passagem de `ORDER_ISSUED` para aprovado acontece no evento `ORDER_RECEIVED`.

- `ORDER_CANCELED` pode ocorrer a qualquer momento **antes** de `ORDER_FINALIZED`.
- Após `ORDER_FINALIZED` **não é permitido cancelar** (pedido concluído).
- Qualquer outra transição → 409.

**cenários de exceção:** pedido não encontrado (404), SKU inexistente ou inativo (404), SKU repetido (400), transição inválida ou evento repetido (409), itens diferentes na nota (422), Product fora do ar (503), falha na publicação no RabbitMQ após o retry (rollback e 503).

---

## 6. Persistência

**entidade/tabela:**

`order_table`

| Coluna | Tipo / constraints |
|--------|--------------------|
| id | BIGINT, gerado (identity), PK |
| supplier | VARCHAR(255), NOT NULL |
| order_status | VARCHAR(40), NOT NULL |
| order_value | NUMERIC(19,2), NOT NULL |
| order_date | DATE, NOT NULL |
| update_date | TIMESTAMP, NOT NULL |
| idempotency_key | VARCHAR(100), NOT NULL, UNIQUE |

`order_items`

| Coluna | Tipo / constraints |
|--------|--------------------|
| id | BIGINT, gerado (identity), PK |
| order_id | FK → order_table, NOT NULL |
| sku | mesmo tipo e tamanho do SKU do Product, FK → products, NOT NULL |
| quantity | INTEGER, NOT NULL, CHECK > 0 |
| unit_price | NUMERIC(19,2), NOT NULL, CHECK > 0 |

Constraint adicional: UNIQUE (`order_id`, `sku`). Índices em `order_items.order_id` e `order_table.order_status`.

Não criar campo de quantidade recebida nem histórico do pedido original. Se faltar qualquer detalhe de schema, **pare e pergunte**.

**migração:** Sim. Criar script **Flyway**.

**relacionamentos:** Um pedido tem vários itens. Salvar o pedido salva os itens em cascata. **Sem cascade de delete.**

**exclusão:** Lógica; o pedido nunca é apagado fisicamente. Cancelado fica com status `ORDER_CANCELED`.

**auditoria:** `order_date` e `update_date`.

**transacionalidade:** Salvar o status e publicar no RabbitMQ (`ORDER_FINALIZED`) devem ser atômicos. Se o retry esgotar e a publicação falhar, **desfaz tudo (rollback)** e devolve 503.

**concorrência:** N/A (sem lock otimista por enquanto).

---

## 7. Integrações

**sistemas externos:**

- **Product (Feign, GET por SKU):** validação de existência e atividade do SKU.
- **RabbitMQ:** fila de atualização de estoque, mesma configuração usada pelo Stock (variável `${STOCK_UPDATE}`).

**mensagem ao estoque (`ORDER_FINALIZED`): uma mensagem por item do pedido**, no contrato consumido pelo Stock:

| Campo | Origem | Observação |
|-------|--------|------------|
| messageId | UUID gerado pelo order | Obrigatório, não vazio |
| SKU | sku do item | JSON `SKU` (aceita alias `sku`); somente letras, dígitos e hífen |
| batch | gerado automaticamente pelo order | Algo simples; somente letras, dígitos e hífen |
| amount_stock | quantity do item | Na quantidade menor, é a quantidade recebida (já sobrescrita no item). Não pode ser negativo |
| unit_value | unit_price do item | BigDecimal, não negativo |

Antes de implementar a publicação, **leia o DTO de mensagem do Stock** e espelhe exatamente os nomes de campo e validações dele.

**comportamento em falha:**

- Retry da publicação com **Resilience4j**.
- Esgotadas as tentativas: rollback e 503 (ver seção 6).
- Product indisponível: 503.

**eventos de domínio:** Publicar a mensagem de atualização de estoque somente após o sucesso do `ORDER_FINALIZED`.

---

## 8. Segurança e acesso

**autenticação/autorização:** Endpoint aberto, sem autenticação por enquanto (igual a Product e Stock).

**dados sensíveis:** Nenhum dado proibido em log por enquanto.

**LGPD:** N/A por enquanto (fornecedor é empresa).

---

## 9. Requisitos não funcionais

**paginação/ordenação/filtros:** N/A (apenas POST).

**limites:** N/A por enquanto.

**performance esperada:** Loja pequena, baixo volume. Sem requisito específico.

**logs/observabilidade:** Seguir o padrão do logger do adapter de output usado em Product e Stock. Registrar cada evento recebido e cada mudança de status.

---

## 10. Qualidade e critérios de aceite

**cenários de teste obrigatórios:** Um caso feliz por evento; evento duplicado; `ORDER_ISSUED` repetido com mesma chave de idempotência; SKU repetido na requisição; SKU inexistente ou inativo; Product fora do ar; itens diferentes na nota; falha do RabbitMQ com rollback.

**cobertura mínima esperada:** 90%

**exemplos de cenários:**

| Cenário | Entrada | Saída esperada |
|---------|---------|----------------|
| Feliz | `ORDER_ISSUED` válido | 201, status `ORDER_ISSUED`, valor calculado |
| Idempotência | `ORDER_ISSUED` com a mesma chave | 201 com o pedido já criado, sem novo registro |
| SKU repetido | `ORDER_ISSUED` com o mesmo SKU duas vezes | 400 |
| SKU inexistente/inativo | `ORDER_ISSUED` com SKU que o Product não reconhece | 404 |
| Product fora do ar | `ORDER_ISSUED` com Product indisponível | 503 |
| Duplicado | `ORDER_WAITING_PAYMENT` repetido | 409 |
| Itens diferentes | `ORDER_RECEIVED` com SKU fora do pedido | 422, pedido mantém status anterior |
| Falha RabbitMQ | `ORDER_FINALIZED` com publicação falhando após retry | Rollback e 503, status anterior preservado |

**critérios de aceite (pronto quando...):**

[ ] cenários de teste obrigatórios: unitário para controller, usecase e repository / integração com a base
[ ] cobertura mínima esperada: 90% relatório jacoco

---

## 11. Documentação e entrega

**atualizar documentação:** swagger / readme / todo

O **todo** deve listar as pendências abaixo.

### TO-DO (pendências a pensar depois)

- Fluxo da quarentena do excesso de itens recebidos.
- Como comparar pedido x recebido e manter histórico do que chegou.
- Nome final do status de quantidade menor (hoje `ORDER_APPROVED_LESS_ITEMS`).
- Padrão outbox para reenvio da mensagem ao estoque.
- Lock otimista / concorrência: reavaliar depois.
- Origem do lote (hoje gerado automaticamente pelo order).
- Criar o `GET` por SKU no Product (SKU inativo = inexistente).

---

## 12. Controle de decisões

**decisões reservadas ao humano (não alterar):**

- Regras de negócio
- Nomes de campos e estrutura do contrato (request/response)
- Rotas, verbos e status codes
- Modelo de dados e constraints
- commit e PR

**decisões delegadas ao agente:**

- Estrutura interna de classes
- Uso de mappers e DTOs auxiliares (sem MapStruct)
- Nomes de métodos privados
- Organização de pacotes dentro do padrão definido
