# Modelo de Prompt — Backend Java

## 0. Como interpretar este documento (LEIA PRIMEIRO)

- Cada campo abaixo é uma **regra obrigatória**.
- `N/A` = não se aplica. Não implemente nada relacionado.
- Campo **ausente ou em branco** = informação não fornecida. **Pare e pergunte**; não infira.
- Regras de negócio, contrato (rotas, campos, status codes) e persistência são **decisões reservadas ao humano**. Não altere, não "melhore" e não complete por conta própria.
- Em caso de conflito entre este documento e o código existente, **pare e pergunte**.

---

## 1. Atividade

**atividade principal:** 
# No microsserviço: back-stock-management
- configuração do rabbitMQ e instalação no projeto, via POM
- implementação de uma classe listener, que escuta a fila ${STOCK_UPDATE}(esse é o nome da variável no .env, não o nome real da fila)
- criação de tabela `stock`, com os itens
    id (PK)
    SKU(FK) --> conecta com products
    batch string
    amount_stock: int
    unit_value:   BigDecimal
    date: LocalDateTime
- verificar o docker e o compose para que os serviços de stock, product, e o rabbitMQ sobem

# No microsserviço back-product-management
- atualização da tabela `products` para incluir o `sku` como Foreign Key

**objetivo de negócio:** atualização do estoque a partir de uma fila que sairá de um serviço que será fará o gerenciamento dos pedidos de compras 

**ator/consumidor:** front

**fora de escopo:** regras de negócios que serão implementadas nos serviços de gerenciamento de compras, regras de negócios já implementadas no product-management

---

## 2. Arquitetura e padrões

**arquitetura:** hexagonal

**desenho do fluxo:** <Listener(rabbitMQ) >> usecase >> repository:upsert>

**nomenclatura:** 
- Listener: StockListener
- inputPort: UpdateStockInputPort 
- usecase: UpdateStockUsecase implements UpdateStockInputPort 
- repository interface: StockRepository
- repository Adapter: StockAdapter

**restrições técnicas:** 
- java versão 25
- spring versão 4.2.0
- rabbitMQ AMQP 1.0

---

## 3. Contrato Queue

**método e rota:** ${STOCK_UPDATE} variável de ambiente que deverá ser usada no application.yml para fila, outras variáveis de ambiente, pode criar, caso seja estritamente necessário

**modelo de request:**

```json
{
  "SKU": "String",
  "batch"; "string"
  "amount_stock": 123, //Integer
  "unit_value":   12.80 //BigDecimal
}
```

**idempotência:** repetir a chamada não duplicat o registro, nem atualizar o banco, não pode haver essa duplicação de escrita no banco

---

## 4. Validações de entrada

| Campo        | tipo       |Obrigatório | Validações                                  |
|--------------|------------|-----|---------------------------------------------|
| sku          | string     |sim| não pode ser nulo[a-zA-Z0-9-]               |
| batch        | string     |sim| não pode ser nulo[a-zA-Z0-9-]               |
| amount_stock | Integer    |sim| não pode ser nulo<br/>não pode ser negativo |
| unit_value   | BigDecimal |sim| não pode ser nulo<br/>não pode ser negativo |

---

## 5. Regras de negócio

**regras principais:**

1. Deve receber a mensagem pelo listener
2. valida o payload (seção 4)
3. envia esse payload valido para o usecase
4. usecase envia esse payload para o adapter
5. adapter faz uma verificação, se os valores de ``batch`` forem diferentes insere um novo registro para aquele produto, se os valores de ``batch``, forem iguais, soma as ``amount_stock`` e atualiza o registro já existente na coluna `date`
6. caso tenha sido bem sucedido, fazer um acknowledge no listener

**valores default:** todos os campos são obrigatórios

**campos calculados/derivados:** ``amount_stock`` = ``amount_stock`` da tabela + ``amount_stock`` vindo do payload

**regras condicionais:** 

SE ``batch`` existe 

    forem iguais, soma as ``amount_stock`` e atualiza o registro já existente na coluna `date`

ELSE
    
    insere um novo registro para aquele produto, se os valores de ``batch``

**cenários de exceção:** 

---

## 6. Persistência

**entidade/tabela:** 
tabela: stock
colunas:
id (PK)
SKU(FK) --> conecta com products
batch string
amount_stock: int
unit_value:   BigDecimal
date: LocalDateTime

**migração:** criar script Flyway

**relacionamentos:** SKU deve se conectar com a tabela products, que tem esse mesmo valor

**auditoria:** data

---

## 7. Integrações

**sistemas externos:** n/a

**comportamento em falha:** n/a

**eventos de domínio:** acknowledge na fila

---


## 9. Requisitos não funcionais

**logs/observabilidade:** devem existir logs nas principais funções do listener, usecase e adapter

---

## 10. Qualidade e critérios de aceite

**cenários de teste obrigatórios:** 
1. Primeira entrada de um lote

Given que o produto ABC123 existe em products e não há registro em stock para o lote L001
When o listener recebe amount_stock = 10 e unit_value = 12.80
Then um registro é inserido com esses valores e date preenchida, e a mensagem recebe ack

2. Entrada em um lote existente

Given um registro com SKU ABC123, lote L001 e amount_stock = 10
When chega uma nova mensagem do mesmo SKU e lote com amount_stock = 5
Then o registro passa a ter amount_stock = 15, date é atualizada, nenhuma linha nova é criada e há ack

3. Lote novo para um produto existente

Given um registro com SKU ABC123, lote L001 e amount_stock = 10
When chega uma mensagem com o lote L002 e amount_stock = 5
Then um segundo registro é inserido, o de L001 permanece inalterado e há ack

4. Reentrega da mesma mensagem (idempotência)

Given que a mensagem com messageId = M1 já foi processada
When ela é entregue novamente
Then nada é inserido ou atualizado (quantidade e date iguais), há ack e um log registra a duplicata

5. Payload inválido (teste parametrizado)

Given uma mensagem com SKU ou lote nulo, vazio ou com caracteres especiais, ou quantidade ou valor nulo ou negativo
When o listener a recebe
Then o usecase não é chamado, nada é gravado, o erro é logado e a mensagem é rejeitada sem requeue (vai para a DLQ)

6. SKU inexistente

Given que o SKU XYZ999 não existe em products
When chega uma mensagem válida para ele
Then nada é gravado e a mensagem vai para a DLQ

7. Falha na persistência

Given uma mensagem válida e o banco indisponível
When o adapter tenta gravar
Then não há ack de sucesso, a transação sofre rollback e a mensagem é reenfileirada com limite de tentativas

**cobertura mínima esperada:** 90%


**critérios de aceite**

[X]	cenários de teste obrigatórios: unitário para listener, usecase e repository / integração com a base
[X]	cobertura mínima esperada: 90% relatório jacoco
---

## 11. Documentação e entrega

**atualizar documentação:** swagger / readme / todo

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
- Uso de mappers e DTOs auxiliares
- Nomes de métodos privados
- Organização de pacotes dentro do padrão definido