---
name: product-management-workflow
description: Instruções para implementar e revisar mudanças no serviço de gerenciamento de produtos. Use em tarefas relacionadas a endpoints, regras de negócio, persistência ou testes deste projeto.
---

# Fluxo de trabalho do serviço

## Antes de alterar código

- Leia as instruções de `../SKILL.md`.
- Inspecione o código, os testes e as configurações relevantes para a tarefa.
- Consulte os arquivos em `../references/` que se aplicam à mudança.
- Apresente um plano com os arquivos afetados e os testes previstos.
- Aguarde aprovação antes de modificar arquivos.

## Durante a implementação

- Siga a arquitetura e os padrões já existentes no projeto.
- Mantenha regras de negócio em `core` e detalhes de infraestrutura nos adapters.
- Não altere arquivos fora do escopo aprovado.
- Não mude `application.properties`, exclusões do JaCoCo ou migrações já aplicadas.

## Ao concluir

- Revise as alterações para identificar mudanças não intencionais.
- Informe o que foi implementado, quais arquivos foram afetados e quais verificações foram executadas.
- Não declare testes ou builds como aprovados sem executá-los.
