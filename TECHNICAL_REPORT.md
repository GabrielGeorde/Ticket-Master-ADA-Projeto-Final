# Relatorio Tecnico - Decisoes Arquiteturais

## 1. Objetivo
Atender os requisitos de arquitetura `stream + batch`, demonstrar piramide de testes e manter o sistema simples para evolucao futura.

## 2. Contexto Atual
O projeto usa arquitetura de microsservicos:
- `api-gateway` para entrada unificada e autenticacao JWT.
- `event-service` para catalogo/reserva de eventos.
- `order-service` para orquestracao da compra.
- `payment-service` para validacao de pagamento.


## 3. Decisoes Arquiteturais

### 3.1 Stream de pedidos no order-service
Implementado `OrderEventStream` (fila em memoria) para registrar eventos de pedidos concluidos.

Quando `OrderService#createOrder` conclui reserva e pagamento com sucesso:
- publica `OrderStreamEvent` no stream interno;
- desacopla o processamento analitico do caminho sincrono de compra.

### 3.2 Processamento Batch
Implementado `OrderBatchProcessor` para processar lotes do stream:
- drena ate `N` eventos por execucao;
- agrega com `Stream API`:
  - quantidade de eventos processados,
  - valor total do lote,
  - total de eventos distintos.

Implementado `OrderBatchScheduler` para processamento automatico por tempo (`fixedDelay`) e endpoint manual para execucao on-demand.

### 3.3 Exposicao operacional
Novos endpoints no `order-service`:
- `POST /orders/batch/process?maxItems=50`
- `GET /orders/batch/status`

Esses endpoints facilitam operacao, observabilidade e demonstracao academica do modelo Batch.

### 3.4 Consistencia de estoque e pagamento com SAGA
No fluxo de compra, o `order-service` atua como orquestrador da SAGA:
- transacao local 1: reserva de ingresso no `event-service`;
- transacao local 2: pagamento no `payment-service`;
- compensacao: se o pagamento falhar, cancelar reserva no `event-service`.

```mermaid
sequenceDiagram
    participant O as order-service
    participant E as event-service
    participant P as payment-service

    O->>E: Reservar ingresso
    E-->>O: OK
    O->>P: Processar pagamento
    alt sucesso
        P-->>O: OK
    else falha
        P-->>O: Erro
        O->>E: Compensar (cancelar reserva)
        E-->>O: Reserva cancelada
    end
```

Esse padrao evita inconsistencias como "ingresso reservado sem pagamento confirmado".

## 4. Impacto em Escalabilidade e Manutencao

### Escalabilidade
Beneficios:
- reduz trabalho no caminho sincrono do checkout;
- permite processamento em lote controlado;
- prepara terreno para evolucao para broker externo (Kafka/RabbitMQ).

Limitacoes atuais:
- stream em memoria nao sobrevive reinicio e nao escala horizontalmente por si so;
- adequado para prototipo e prova de conceito.

### Manutencao
Beneficios:
- responsabilidades separadas:
  - `OrderService`: regra de negocio da compra,
  - `OrderEventStream`: buffer de eventos,
  - `OrderBatchProcessor`: agregacao em lote,
  - `OrderBatchScheduler`: automacao.
- facilita testes unitarios isolados e evolucao incremental.

## 5. Estrategia de Testes (Piramide)

```mermaid
flowchart TB
    T["Topo: BDD/comportamento"]
    M["Meio: controller/integracao leve"]
    B["Base: unitarios/TDD"]
    T --> M --> B
```

### Base - Testes unitarios (TDD)
- `OrderBatchProcessorTests`
- `SimpleCircuitBreakerTests`
- `PaymentServiceTests`

### Meio - Controller/integracao leve
- `OrderControllerTests`
- `OrderBatchControllerTests`

### Topo - BDD/comportamento
- `OrderCreationBehaviorTests`
- `OrderBatchBehaviorTests`
- cenario em `order-creation.feature`

## 6. Evidencias de Cobertura
Suite executada em `order-service` com JaCoCo:
- Line: `65.52%` (114/174)
- Branch: `52.63%` (20/38)
- Instruction: `60.98%` (447/733)

Relatorio:
- `order-service/build/reports/jacoco/test/html/index.html`

