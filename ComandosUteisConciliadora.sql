1. Quais são os dados de estabelecimento fornecediros pela Conciliadora?
    - Normalmente, enviado em excel após negociação comercial com a Conciliadora
    - Quem solicita? Empresa
    - De posso dos dados, criar, junto ao cliente, os dados de estabelecimento.
2. Verificar preferências que comecem com BH_CON;
3. Cadastro de tipo de título:
    - Alinhar sobre:
        - Separação dos tipos de título por adquirente (obrigatório), bandeira, operação, x parcelas e meio de captura;
        - Alinhar sobre as provisões em relação a traxa de transação.
        - Financeiro de cartão precisa estar em nome da adquirente;
4. Configuração da View de vendas.
    - Executar o SELECT "SELECT * FROM WHERE DATAVENDA =  '10/02/2023' AND CODEMP = 1", isso para ter noção
      se a configuração padrão vai atender o cliente ou teremos de fazer adaptações.
    - As informações mais importantes são Data da venda, empresa, NSU e Autorização. Se esses dados não vierem nos registros
      precisamos verificar o motivo. Pode ser erro operacional ou necessidade de adaptação na view.
      Hoje coletamos o NSU e Autorização na tabela TGFTEF - tabela antiva de cartão Sankhya.
5. Iniciar os testes:
     - Envio de vendas;
     - Busca de pagamentos;
     Segundo momento:
     - Busca de cancelamentos;
     - Busca de taxas de aluguel.
