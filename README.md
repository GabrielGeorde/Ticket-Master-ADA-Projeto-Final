# EventMaster - Sistema de Gestao de Eventos Escalavel

Prototipo de migracao de monolito para microsservicos com foco em resiliencia, seguranca e manutenibilidade.

## Visao Geral
- Servicos: `api-gateway`, `event-service`, `order-service`, `payment-service`.
- Entrada unica via Gateway com JWT.
- Fluxo principal: reserva de ingresso -> pagamento -> compensacao em falha.
- UI local basica para teste manual: `http://localhost:8084/`.

## Arquitetura (Monolito -> Microsservicos)

```mermaid
flowchart LR
    subgraph A[Antes - Monolito]
        U1[Usuario] --> M[EventMaster Monolito]
        M --> DB1[(Base de dados unica)]
    end

    subgraph B[Depois - Microsservicos]
        U2[Usuario] --> GW[API Gateway]
        GW --> ES[event-service]
        GW --> OS[order-service]
        GW --> PS[payment-service]
        ES --> EDB[(Event DB)]
        OS --> ODB[(Order DB - evolucao)]
        PS --> PDB[(Payment DB - evolucao)]
        OS -->|reservar/cancelar| ES
        OS -->|pagar| PS
    end

    A --> B
```

## Arquitetura Stream + Batch (implementada)
implementada em `order-service`.

- Stream:
  cada pedido concluido publica um evento no stream interno (`OrderEventStream`).
- Batch:
  os eventos sao drenados em lotes por `OrderBatchProcessor`, com agregacao via `Stream API` (soma de valores, quantidade processada e quantidade de eventos distintos).
- Processamento batch:
  pode ser acionado por scheduler (`OrderBatchScheduler`) e tambem por endpoint sob demanda.

```mermaid
flowchart LR
    C[Cliente] --> O[POST /orders/create]
    O --> S[OrderService]
    S --> Q[(OrderEventStream)]
    Q --> B[OrderBatchProcessor]
    B --> R[Resumo do lote]
    B --> E[GET /orders/batch/status]
```

## Consistencia com SAGA (estoque x pagamento)
O fluxo de compra usa SAGA orquestrada no `order-service` para manter consistencia entre estoque de ingressos e pagamento.

- Passo 1 (transacao local): reservar ingresso no `event-service`.
- Passo 2 (transacao local): cobrar pagamento no `payment-service`.
- Se o passo 2 falhar, o orquestrador executa a compensacao: cancelar reserva no `event-service`.
- Resultado: evita ficar com ingresso reservado sem pagamento confirmado.

```mermaid
sequenceDiagram
    participant C as Cliente
    participant O as order-service (orquestrador)
    participant E as event-service (estoque)
    participant P as payment-service

    C->>O: POST /orders/create
    O->>E: Reservar ingresso
    E-->>O: Reserva OK
    O->>P: Processar pagamento

    alt Pagamento aprovado
        P-->>O: Pagamento OK
        O-->>C: 201 Pedido concluido
    else Pagamento recusado ou falha tecnica
        P-->>O: Erro (402/503)
        O->>E: Compensar: cancelar reserva
        E-->>O: Reserva cancelada
        O-->>C: Erro coerente + compensacao aplicada
    end
```

Para ambiente de producao, a evolucao recomendada e persistir estados da saga + retry idempotente da compensacao.

## DDD - Bounded Contexts
- Catalogo de Eventos: cadastro, listagem, reserva e cancelamento de ingressos.
- Venda e Pagamento: criacao de pedido, aprovacao/recusa de pagamento e compensacao.

## Diagnostico Rapido do Projeto

### Seguranca contra injection
Status: `Parcialmente atendido (bom para prototipo; insuficiente para producao)`.

Ja implementado:
- Persistencia com Spring Data JPA (sem SQL concatenado manualmente no fluxo principal).
- Query parametrizada no repositorio de eventos.
- Validacao de entrada em endpoints criticos (`@Valid` no cadastro de evento e validacoes de valor).
- JWT no gateway para proteger rotas privadas.

Gaps principais:
- Sem rate limiting e sem hardening completo de headers HTTP.
- Sem mTLS/identidade entre servicos (zero trust completo ainda nao implementado).
- Credenciais de login em memoria e em texto simples (MVP).

### Clean code
Status: `Bom nivel para prototipo`.

Pontos fortes:
- Separacao por camadas (`controller`/`service`/`repository`).
- Injecao por construtor.
- Strategy (GoF) em `payment-service`.
- Circuit Breaker simples em `order-service`.
- Stream + Batch desacoplados em componentes dedicados.
- Testes unitarios, controller tests e cenarios de comportamento (BDD).

Pontos para evolucao:
- Persistir stream em broker externo (Kafka/RabbitMQ) para escala horizontal.
- Evoluir orquestracao de saga para estado persistido + mensageria.
- Padronizar erros em contrato unico (ex.: `problem+json`).

## Conformidade com a atividade (resumo por fase)
| Fase | Item | Status |
| --- | --- | --- |
| Fase 1 | Diagrama de componentes + transicao monolito -> microservicos | Atende |
| Fase 1 | DDD com 2 bounded contexts | Atende |
| Fase 1 | API Gateway + Circuit Breaker + SAGA | Atende (SAGA parcial via compensacao sincrona) |
| Fase 2 | Modelo Stream e Batch | Atende (implementado no `order-service`) |
| Fase 3 | Fluxo JWT/OAuth2 | Atende (JWT implementado; OAuth2 completo descrito como evolucao) |
| Fase 3 | OWASP Top 10 e Zero Trust | Parcial (controles base implementados) |
| Fase 4 | SOLID + Pattern GoF | Atende |
| Fase 4 | Piramide de testes + BDD | Atende |

## Como rodar
Pre-requisitos:
- Java 17+
- Portas livres: `8081`, `8082`, `8083`, `8084`

Subir todos os servicos:

```powershell
.\start-all-services.bat meu-segredo-jwt
```

Rodar individualmente:

```powershell
cd event-service; .\gradlew.bat bootRun
cd order-service; .\gradlew.bat bootRun
cd payment-service; .\gradlew.bat bootRun
cd api-gateway; $env:JWT_SECRET='meu-segredo-jwt'; .\gradlew.bat bootRun
```

## Endpoints uteis
- UI local: `http://localhost:8084/`
- Gateway health: `http://localhost:8084/actuator/health`
- Swagger Gateway: `http://localhost:8084/swagger-ui/index.html`
- Swagger Event: `http://localhost:8081/swagger-ui/index.html`
- Swagger Order: `http://localhost:8082/swagger-ui/index.html`
- Swagger Payment: `http://localhost:8083/swagger-ui/index.html`
- Batch sob demanda: `POST http://localhost:8082/orders/batch/process?maxItems=50`
- Status do stream/batch: `GET http://localhost:8082/orders/batch/status`

## Fluxo rapido de validacao manual
1. Fazer login (`admin/admin123`) na UI do gateway.
2. Criar evento com poucos ingressos (ex.: 2).
3. Criar pedidos ate atingir o limite.
4. Validar erro `409` ao exceder capacidade.
5. Processar lote manualmente em `POST /orders/batch/process`.
6. Consultar status em `GET /orders/batch/status`.

## Testes e Piramide
Visualizacao da piramide de testes:

```mermaid
flowchart TB
    T["Topo (menos testes)<br/>BDD / Comportamento"]
    M["Meio<br/>Controller tests / Integracao leve"]
    B["Base (mais testes)<br/>Unitarios / TDD"]
    T --> M --> B
```

Base da piramide (unitarios - TDD):
- `order-service/src/test/java/com/example/orderservice/service/OrderBatchProcessorTests.java`
- `order-service/src/test/java/com/example/orderservice/service/SimpleCircuitBreakerTests.java`
- `payment-service/src/test/java/com/example/paymentservice/service/PaymentServiceTests.java`

Camada intermediaria (controller/integracao leve):
- `order-service/src/test/java/com/example/orderservice/controller/OrderControllerTests.java`
- `order-service/src/test/java/com/example/orderservice/controller/OrderBatchControllerTests.java`

Topo (BDD/comportamento):
- `order-service/src/test/java/com/example/orderservice/behavior/OrderCreationBehaviorTests.java`
- `order-service/src/test/java/com/example/orderservice/behavior/OrderBatchBehaviorTests.java`
- `order-service/src/test/resources/features/order-creation.feature`

Executar suite do servico principal:

```powershell
cd order-service
.\gradlew.bat test
```

Cobertura da funcionalidade principal (`order-service`, ultima execucao local):
- Line: `65.52%` (114/174)
- Branch: `52.63%` (20/38)
- Instruction: `60.98%` (447/733)

Relatorio de cobertura:
- `order-service/build/reports/jacoco/test/html/index.html`

## Entregaveis
- Relatorio tecnico:
  `TECHNICAL_REPORT.md`
- Suite de testes e evidencias:
  `order-service/src/test/...`
  `order-service/build/reports/jacoco/test/html/index.html`
