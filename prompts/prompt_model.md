# Modelo de Prompt — Backend Java

## 0. Como interpretar este documento (LEIA PRIMEIRO)

- Cada campo abaixo é uma **regra obrigatória**.
- `N/A` = não se aplica. Não implemente nada relacionado.
- Campo **ausente ou em branco** = informação não fornecida. **Pare e pergunte**; não infira.
- Regras de negócio, contrato (rotas, campos, status codes) e persistência são **decisões reservadas ao humano**. Não altere, não "melhore" e não complete por conta própria.
- Em caso de conflito entre este documento e o código existente, **pare e pergunte**.

---

## 1. Atividade

**atividade principal:** Criação de endpoint genérico

**objetivo de negócio:** <por que o endpoint existe e qual problema resolve>

**ator/consumidor:** <front, outro serviço, job, parceiro externo>

**fora de escopo:** <o que o agente NÃO deve implementar ou alterar>

---

## 2. Arquitetura e padrões

**arquitetura:** hexagonal / MVC

**desenho do fluxo:** controller >> usecase >> repository

**nomenclatura:** <padrão de nomes de classes, métodos, pacotes, rotas e campos>

**restrições técnicas:** <versão do Java/Spring, bibliotecas permitidas e proibidas>

---

## 3. Contrato HTTP

**método e rota:** <verbo, path, versionamento>

**parâmetros:** <path, query e headers, obrigatórios/opcionais>

**modelo de request:**

```json
{
  "exemplo": 001
}
```

**modelo de response:**

```json
{
  "exemploResposta": 001
}
```

**status codes esperados:**

| Status | Quando se aplica |
|--------|------------------|
| 200/201/204 | <cenário> |
| 400 | <cenário> |
| 404 | <cenário> |
| 409 | <cenário> |
| 422 | <cenário> |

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

1. Deve salvar no banco
2. <passo seguinte, em ordem de execução>

**regras de unicidade:** <campos que formam a chave de negócio e o que fazer em duplicidade>

**valores default:** <o que preencher quando o campo não vem>

**campos calculados/derivados:** <fórmulas e origem>

**estados e transições:** <status possíveis e mudanças permitidas>

**regras condicionais:** <se X, então Y; senão Z>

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

**cobertura mínima esperada:** 90% - verificável pelo jacoco instalado no projeto: path: **\store\<nome-do-serviço>\target\site\jacoco

**exemplos de cenários:**

| Cenário | Entrada | Saída esperada |
|---------|---------|----------------|
| Feliz | <entrada> | <saída> |
| Erro | <entrada> | <saída> |

**critérios de aceite (pronto quando...):**

[ ]	cenários de teste obrigatórios: unitário para controller, usecase e repository / integração com a base
[ ]	cobertura mínima esperada: 90% relatório jacoco
[ ]	critérios de aceite: mvn clean install compila e todos os testes passam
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

**protocolo de ambiguidade:** se faltar informação de negócio, **pare e pergunte, sem inferir**. Liste as dúvidas antes de escrever qualquer código.

**formato da entrega:** ao finalizar, informe: arquivos criados/alterados, decisões de código tomadas por você, e qualquer ponto em que ficou em dúvida.