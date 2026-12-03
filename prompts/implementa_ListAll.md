# Modelo de Prompt — Backend Java

## 0. Como interpretar este documento (LEIA PRIMEIRO)

- Cada campo abaixo é uma **regra obrigatória**.
- `N/A` = não se aplica. Não implemente nada relacionado.
- Campo **ausente ou em branco** = informação não fornecida. **Pare e pergunte**; não infira.
- Regras de negócio, contrato (rotas, campos, status codes) e persistência são **decisões reservadas ao humano**. Não altere, não "melhore" e não complete por conta própria.
- Em caso de conflito entre este documento e o código existente, **pare e pergunte**.

---

## 1. Atividade

**atividade principal:** criação do endpoint product/list

**objetivo de negócio:** quero que o operador tenha a possíbilidade de listar todos os produtos e que essa lista seja disponibilizada com paginação

**ator/consumidor:** front

**fora de escopo:** outros endpoints desse serviço e regras de negócios implementadas anteriormente

---

## 2. Arquitetura e padrões

**arquitetura:** hexagonal

**desenho do fluxo:** controller >> usecase >> repository

**nomenclatura:** <padrão de nomes de classes, métodos, pacotes, rotas e campos>

**restrições técnicas:** 
- Java 25
- Spring Boot 4.2.0
- Spring Data JPA 
- Hibernate
- PostgreSQL
- Maven
- SLF4J

---

## 3. Contrato HTTP

**método e rota:** GET products/list

**parâmetros:** utilizar o findAll no repository, 

**modelo de request:**

curl "http://localhost:8080/products?page=0&size=10"

**modelo de response:**

```json

{
  "data": [
    {
      "sku": "ddd4",
      "name": "part 1",
      "description": null,
      "category": "parts",
      "brand": "123456",
      "barCode": "123456",
      "costPrice": 10.00,
      "sellPrice": 90.90,
      "weight": 1.850
    },
    {
      "sku": "ddd5",
      "name": "part 2",
      "description": "Peça de reposição",
      "category": "parts",
      "brand": "123456",
      "barCode": "123457",
      "costPrice": 15.50,
      "sellPrice": 120.00,
      "weight": 2.100
    },
    {
      "sku": "ddd6",
      "name": "part 3",
      "description": null,
      "category": "accessories",
      "brand": "654321",
      "barCode": "123458",
      "costPrice": 5.00,
      "sellPrice": 35.90,
      "weight": 0.450
    }
  ],
  "page": 1,
  "size": 10,
  "totalElements": 25,
  "totalPages": 9
}
```

**status codes esperados:**

| Status | Quando se aplica              |
|--------|-------------------------------|
| 200    | encontrou valores             |
| 404    | não encontrou nenhum valor    |
| 500    | não conseguiu acessar o banco |

**modelo de erro:** <formato padrão do corpo de erro e mensagens por cenário>

**idempotência:** <repetir a chamada pode duplicar o registro? comportamento esperado>

---

## 4. Validações de entrada

| Campo | tipo |Obrigatório | Validações |
|-------|-------|-----|------------|
|exemplo|string|sim|não pode ser nulo |

---

## 5. Regras de negócio

**regras principais:**

1. recebe a requisição via http
2. processa a requisição pelo usecase próprio e envia ao adapter
3. adapter recebe a requição e comunica com o banco para retornar a lista
4. retorna a lista para o controller que envia o payload via response

**regras de unicidade:** n/a

**valores default:** n/a

**campos calculados/derivados:** n/a

**estados e transições:** n/a

**regras condicionais:** n/a

**cenários de exceção:** 

- caso de produtos não encontrados
[
errors: {
"field": "n/a",
"message": "Products not found."
}
]

- caso de erro ao acessar base de dados
  [
  errors: {
  "field": "n/a",
  "message": "Error processing the request."
  }
  ]

## 6. Persistência

**entidade/tabela:** product table: products

**migração:** n/a

**relacionamentos:** n/a

**exclusão:** n/a

**auditoria:** n/a

**transacionalidade:** n/a

**concorrência:** n/a

---

## 7. Integrações

**sistemas externos:** n/a

**comportamento em falha:** n/a

**eventos de domínio:** n/a

---

---

## 9. Requisitos não funcionais

**paginação/ordenação/filtros:** 
- paginação deverá ter esses itens: 
   "page": 1,
    "size": 10,
    "totalElements": 25,
    "totalPages": 9
---

## 10. Qualidade e critérios de aceite

**cenários de teste obrigatórios:** para controller usecase e repository testes unitários obrigatórios

**cobertura mínima esperada:** 90%

**exemplos de cenários:**

| Cenário | Entrada | Saída esperada                         |
|---------|--------|----------------------------------------|
| Feliz | ---    | retona uma lista com todos os produtos |
| Erro | ---    | erro "Products not found"              |
| Erro | ---    | erro "Error processing the request"                                  |

**critérios de aceite (pronto quando...):**

[ ]	cenários de teste obrigatórios: unitário para controller, usecase e repository / integração com a base
[ ]	cobertura mínima esperada: 90% relatório jacoco
[ ]	critérios de aceite: mvn clean install compila e todos os testes passam 
---

## 11. Documentação e entrega

**atualizar documentação:** swagger / readme do serviço / todo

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

**protocolo de ambiguidade:** se faltar informação de negócio, **pare e pergunte, sem inferir**. Liste as dúvidas antes de escrever qualquer código.

**formato da entrega:** ao finalizar, informe: arquivos criados/alterados, decisões de código tomadas por você, e qualquer ponto em que ficou em dúvida.