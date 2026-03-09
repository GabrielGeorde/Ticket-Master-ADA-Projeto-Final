Feature: Criacao de pedidos
  Como cliente da plataforma EventMaster
  Quero comprar ingresso para um evento
  Para confirmar minha participacao com pagamento validado

  Scenario: Pedido concluido quando reserva e pagamento sao bem-sucedidos
    Given existe um evento com ingressos disponiveis
    And o pagamento informado e valido
    When o cliente cria um pedido para o evento
    Then o sistema retorna status HTTP 201
    And a mensagem de resposta e "Pedido concluido"

  Scenario: Pedido rejeitado quando valor do pagamento e invalido
    Given existe um evento com ingressos disponiveis
    And o pagamento informado e invalido
    When o cliente cria um pedido para o evento
    Then o sistema retorna status HTTP 400

  Scenario: Processamento batch de pedidos do stream
    Given existem pedidos publicados no stream de pedidos
    When o sistema processa um lote de pedidos
    Then o resumo do lote informa quantidade processada e valor total
