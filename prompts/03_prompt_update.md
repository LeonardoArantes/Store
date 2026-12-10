# Modelo de Prompt — Backend Java

## 0. Como interpretar este documento (LEIA PRIMEIRO)

- Cada campo abaixo é uma **regra obrigatória**.
- `N/A` = não se aplica. Não implemente nada relacionado.
- Campo **ausente ou em branco** = informação não fornecida. **Pare e pergunte**; não infira.
- Regras de negócio, contrato (rotas, campos, status codes) e persistência são **decisões reservadas ao humano**. Não altere, não "melhore" e não complete por conta própria.
- Em caso de conflito entre este documento e o código existente, **pare e pergunte**.

---

## 1. Atividade

**atividade principal:** atualização dos produtos já existentes na base de dados

**objetivo de negócio:** caso o produto precise de alguma atualização de nome, peso, preços, devemos poder atualiza-lo com as informações mais atuais e/ou corretas

**ator/consumidor:** front

**fora de escopo:** nenhum dos fluxos já implementados como o de cadastro, lista e softDelete deverão ser tocados

---

## 2. Arquitetura e padrões

**arquitetura:** hexagonal

**desenho do fluxo:** controller >> usecase >> repository

**nomenclatura:** Controller: updateProduct, usecase: Class: UpdateproductUsecase/method: updateProduct, repository: update 

**restrições técnicas:** não é necessária nenhuma lib externa e/ou dependência para essa atividade

---

## 3. Contrato HTTP

**método e rota:** (PUT /product/update)

**parâmetros:** todos os campos deverão seguir o padrão de validação encontrado no ProductRequest
```
{
    "sku": String,
    "name": String,
    "description": String,
    "category": String,
    "brand": String,
    "barCode": String,
    "costPrice": BigDecimal,
    "sellPrice": BigDecimal,
    "weight": BigDecimal
}
``` 

> **Decisão humana (2026-12-10):** `costPrice`, `sellPrice` e `weight` são `BigDecimal`, como no `ProductRequest` e modelo existentes. Manter `ProductRequest` intacto; reutilizar sua validação sem alterar esse request.
> **Decisão de implementação registrada (2026-12-10):** o SKU recebido identifica o produto existente e permanece inalterado durante a atualização.
**modelo de request:**

```json
{
  "sku": "CAR-PARTS-004",
  "name": "Sample car part",
  "description": "simple car parte for replacement",
  "category": "Wheel",
  "brand": "Wheely",
  "barCode": "123456890",
  "costPrice": 10.00,
  "sellPrice": 90.90,
  "weight": 1.850
}
```

**modelo de response:**

```json
{
  "message": "product updated"
}
```

> **Decisão humana (2026-12-10):** a resposta de atualização deve conter somente `message`, conforme o modelo acima. Não incluir `code`; o usuário pretende removê-lo das demais respostas no futuro.

**status codes esperados:**

| Status | Quando se aplica  |
|-----|-------------------|
| 200 | product updated   |
| 400 | validation errors |
| 404 | product not found |

**modelo de erro:** 
```json 
{
  "errors": [
    {
      "field": "field",
      "message": "Error"
    }
  ]
}
```

**idempotência:** o PUT é idempotente

---

## 4. Validações de entrada

- As validações deverão ser as mesmas usadas em ProductRequest.java

---

## 5. Regras de negócio

**regras principais:**

1. recebe o request 
2. faz a validação do DTO(já implementado)
3. processa no usecase e envia para o repository
4. o adapter busca se existe o produto.
    se sim, atualiza o produto
    se não, lança um erro: "product not found" 
5. retorna a resposta

**regras de unicidade:** na

**valores default:** as validações estão no ProductRequest.java.

**regras condicionais:** descritas on item 4. 

**cenários de exceção:** quando não encontra um produto, o resultado deverá ser "Product not found" e nenhum registro deverá ser adicionado

---

## 6. Persistência

**entidade/tabela:** tabela do banco products, entidade no código ProductEntity.java

**migração:** criar nova migração para ajustar `products.weight` a 3 casas decimais; não editar migrações existentes

**relacionamentos:** não

**exclusão:** não

**auditoria:** não

**transacionalidade:** não

**concorrência:** n/a

> **Decisão humana (2026-12-10):** ajustar a persistência para preservar as 3 casas decimais de `weight`. Criar nova migração e alinhar a escala JPA; não alterar `ProductRequest` nem migrações já existentes.

---

## 7. Integrações

**sistemas externos:** não

**comportamento em falha:** não

**eventos de domínio:** não

---

## 8. Segurança e acesso

**autenticação/autorização:** não

**dados sensíveis:** não

**LGPD:** não

---

## 9. Requisitos não funcionais

**paginação/ordenação/filtros:** não

**limites:** não

**performance esperada:** não

**logs/observabilidade:** um log por camada, ou seja, um log no controller, um log no usecase e um log no repository, use o SKU para a rastreabilidade

---

## 10. Qualidade e critérios de aceite

**cenários de teste obrigatórios:** 

- cenário onde o produto é atualizado, caminho feliz
- cenário onde o produto não é encontrado, retorna exception
- cenário de erros de validação dos produtos 

**cobertura mínima esperada:** 90%

**critérios de aceite (pronto quando...):**

[X]	cenários de teste obrigatórios: unitário para controller, usecase e repository / 
    integração com a base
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
