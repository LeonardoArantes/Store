# Modelo de Prompt — Backend Java

## 0. Como interpretar este documento (LEIA PRIMEIRO)

- Cada campo abaixo é uma **regra obrigatória**.
- `N/A` = não se aplica. Não implemente nada relacionado.
- Campo **ausente ou em branco** = informação não fornecida. **Pare e pergunte**; não infira.
- Regras de negócio, contrato (rotas, campos, status codes) e persistência são **decisões reservadas ao humano**. Não altere, não "melhore" e não complete por conta própria.
- Em caso de conflito entre este documento e o código existente, **pare e pergunte**.

---

## 1. Atividade

**atividade principal:** Criação de endpoint que fará o softdelete   

**objetivo de negócio:** o softdelete serve para remover o produto das buscas de vendas. o softdelete acontece quando um produto deixará de ser vendido, podendo ser reativado

**ator/consumidor:** front

**fora de escopo:** os endpoints já desenvolvidos deverão manter os mesmos comportamentos.

---

## 2. Arquitetura e padrões

**arquitetura:** hexagonal

**desenho do fluxo:** <controller >> usecase >> repository>

**nomenclatura:** usar o deactivate nas nomeclaturas de classes e métodos

**restrições técnicas:** n/a

---

## 3. Contrato HTTP

**método e rota:** PATCH /product/{sku}

**parâmetros:** recebe o `sku` como parâmetro e um body JSON com a chave `isActive`.

**modelo de request:**

```json
{
  "isActive": false
}
```

**modelo de response:**

```json
{
  "code": "0001",
  "message": "The product <nome> is discontinued"
}
```

```json
{
  "code": "0001",
  "message": "The product <nome> is active"
}
```
- `<nome>` deve ser substituído pelo nome do produto.
- Quando `isActive` for `false`, o produto deve ser descontinuado e a mensagem de sucesso deve ser `The product <nome> is discontinued`.
- Quando `isActive` for `true`, o produto deve ser reativado e a mensagem de sucesso deve ser `The product <nome> is active`.

- **status codes esperados:**

| Status | Quando se aplica                    |
|--------|-------------------------------------|
| 200    | `isActive` é `false`: "The product <nome> is discontinued"; `isActive` é `true`: "The product <nome> is active" |
| 400    | the {} field is required            |
| 400    | the {} parameter is required        |
| 404    | The product was not found           |
| 409    | O produto já está no estado solicitado (descontinuado ou ativo) |

**modelo de erro:** 
```json 
{
  "errors": [
    {
      "field": "n/a",
      "message": "The product is already discontinued"
    }
  ]
}
```

```json
{
  "errors": [
    {
      "field": "n/a",
      "message": "The product is already active"
    }
  ]
}
```

```json 
{
  "errors": [
    {
      "field": "n/a",
      "message": "The product was not found"
    }
  ]
}
```

```json 
{
  "errors": [
    {
      "field": "sku",
      "message": "The sku parameter is required"
    }
  ]
}
```

```json 
{
  "errors": [
    {
      "field": "isActive",
      "message": "the {} field is required"
    }
  ]
}
```

Para as mensagens de erro 400, manter o texto abstrato para reutilização em outros campos/parâmetros. Durante a implementação, substituir `{}` pelo campo ou parâmetro correspondente. Neste contrato, usar `isActive` para o campo e `sku` para o parâmetro.

**idempotência:** se a chamada repetir o estado atual do produto, deverá ser retornado erro 409 informando que o produto já está descontinuado ou já está ativo, conforme o estado solicitado.

---

## 4. Validações de entrada

| Campo | tipo    |Obrigatório | Validações |
|-------|---------|-----|------------|
| sku   | string  |sim|não pode ser nulo |
| isActive   | boolean |sim|não pode ser nulo |


---

## 5. Regras de negócio

**regras principais:**

1. Deve salvar no banco
2. deve responder ao usuário com a mensgem de sucesso ou erro

**regras condicionais:** `isActive == false` descontinua o produto; `isActive == true` reativa o produto.

**buscas/listagens existentes:** por enquanto, não alterar o comportamento dos endpoints existentes para filtrar produtos descontinuados.

**cenários de exceção:** <registro não encontrado, já existente, inconsistência>

---

## 6. Persistência

**entidade/tabela:** <nome, colunas, tipos, constraints, índices>

**migração:** <criar script Flyway/Liquibase? sim/não>

**relacionamentos:** <cardinalidade e comportamento de cascade>

**exclusão:** <física ou lógica (soft delete)>

**auditoria:** <campos de criação/alteração: data, usuário>

**transacionalidade:** <o que deve ser atômico e quando fazer rollback>

**concorrência:** <lock otimista/pessimista ou N/A>

---

## 7. Integrações

**sistemas externos:** <APIs, filas, eventos a consumir ou publicar>

**comportamento em falha:** <timeout, retry, fallback>

**eventos de domínio:** <o que publicar após o sucesso>

---

## 8. Segurança e acesso

**autenticação/autorização:** <quem pode chamar, perfis/roles>

**dados sensíveis:** <campos que não podem aparecer em log ou response>

**LGPD:** <campos pessoais, retenção e mascaramento>

---

## 9. Requisitos não funcionais

**paginação/ordenação/filtros:** <se aplicável>

**limites:** <rate limit, tamanho máximo de payload>

**performance esperada:** <volume e tempo de resposta>

**logs/observabilidade:** <o que registrar, nível, dados proibidos>

---

## 10. Qualidade e critérios de aceite

**cenários de teste obrigatórios:** <sucesso e cada caso de erro, unitário/integração>

**cobertura mínima esperada:** 90%

**exemplos de cenários:**

| Cenário | Entrada | Saída esperada |
|---------|---------|----------------|
| Feliz | <entrada> | <saída> |
| Erro | <entrada> | <saída> |

**critérios de aceite (pronto quando...):**

[ ]	cenários de teste obrigatórios: unitário para controller, usecase e repository / integração com a base
[ ]	cobertura mínima esperada: 90% relatório jacoco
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
