# language: pt
Funcionalidade: Compra de ingressos
  Como cliente autenticado
  Quero comprar ingressos para um evento
  Para garantir meu lugar

  Cenário: Compra bem-sucedida via PIX
    Dado que o evento custa R$150,00 por ingresso
    Quando o cliente comprar 2 ingressos via PIX
    Então o pedido deve estar com status COMPLETED
    E o total deve ser R$300,00

  Cenário: Pagamento falho cancela o pedido
    Dado que o evento custa R$150,00 por ingresso
    Quando o pagamento for recusado
    Então o sistema deve lançar um erro de pagamento
