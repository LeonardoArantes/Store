# TODO — Serviço de Estoque

> Detalhes (tabelas, payloads, eventos, SQL, testes) em `ESPECIFICACAO-servico-estoque.md`. As seções entre parênteses apontam para lá.

## Base
- [ ] Projeto e convenções: erro padrão, envelope de eventos (§0)
- [ ] Tabelas `stock`, `purchase_order`, `stock_reservation` com constraints e índices (§1)

## Entrada de mercadoria
- [ ] Criar pedido de compra, com fornecedor embutido (§3.1)
- [ ] Confirmar pedido com nota fiscal e checar NF duplicada (§3.2)
- [ ] Contagem cega com recontagem ilimitada (§3.3)
- [ ] Finalizar recebimento: parcial, excedente e divergência (§3.4)
- [ ] Resolver divergência e cancelar pedido (§3.5)
- [ ] Mock da emissão de NF (§10)

## Saída de mercadoria
- [ ] Reserva de estoque, tudo ou nada, com expiração (§4.1)
- [ ] Devolução: volta ao estoque ou segue para o fornecedor (§4.2)
- [ ] Consumir eventos de pagamento, cancelamento e despacho (§6.1)

## Consulta e ajustes
- [ ] Consultar saldo (físico, reservado, disponível) (§5)
- [ ] Ajuste manual de estoque com motivo (§5)

## Confiabilidade
- [ ] Concorrência na reserva: UPDATE atômico (§8)
- [ ] Idempotência dos eventos e das operações repetidas (§7)
- [ ] Publicar eventos do serviço (§6.2)
- [ ] Job de expiração de reservas e reconciliação (§9)

## Qualidade
- [ ] Testes unitários e de integração (§11)
- [ ] Teste de concorrência na última unidade (§11)
- [ ] Teste de carga e relatório (§12)

## Para decidir depois
- [ ] Histórico de movimentações e outbox (§13)
- [ ] Devolução ao fornecedor ligada à NF de origem (§13)