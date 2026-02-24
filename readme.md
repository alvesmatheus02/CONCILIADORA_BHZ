## <span style="color:#6dc96a">Objetivo</span>
Integrar as vendas, pagamentos, cancelamentos e taxas de PV com a empresa Conciliadora.
De modo a baixar e conciliar as vendas de cartão de crédito do Sankhya. 

## <span style="color:#6dc96a">Configuração</span>
 

### Configurar os Estabelecimentos
![Tela de Estabelecimento](docs/imgs/estabelecimento.PNG)
Na tela de "Estabelecimentos" é necessário cadastrar todos os IDs registrados na conciliadora, bem como
o parceiro administrador e a empresa. 

Na aba geral, configurar o código da operadora, ID e senha da empresa, centro de resultado e naturezas para baixa.

Para baixa da Taxa de aluguel devem ser configurados os seguintes campos para gerar corretamenteo o financeiro com a taxa de aluguel:
- Cód. Tipo Titulo Aluguel
- Cód. Tipo Operaçao Aluguel
- Cód. Projeto Aluguel
- Cód. Centro Resultado Aluguel
- Cód. Natureza Aluguel

### Configurar Locação de Ponto de Venda
**Atenção:** Essa configuração é feita para casos específicos, em que 
o parceiro loca seus pontos de vendas para fornecedores.

O terceiro faz a venda e passa o pagamento de seu cliente no ponto de venda da empresa.
Mais tarde, quando essa venda for conciliadora se transformará em um adiantamento de fornecedor. 

Lembre-se que o ponto de venda é a "maquininha" de cartão. 

As configurações necessário são:
* Ligar o parâmetro BH_CONALUPV;
* Talvez seja necessário reiniciar a unidade de dados BH_TCCEST;
* Configurar os pontos de vendas na tela "Estabelecimento", aba "Locação Ponto de Venda";
* Configurar os parceiros em que o ponto de venda está locado, bem como o período.

### Configurar os Tipos de Título
![Tela de Tipo de Títulos](docs/imgs/tiposTitulo.PNG)

Na aba Conciliadora, configurar os De's e Para's entre Sankhya e Conciliadora.
Campos
- Tipo de Título: 
    - (Conciliadora) Participa da Integração com a Conciliadora
    - (Conciliadora) Modalidade Conciliadora
- (Conciliadora) Cód. Meio Captura
- (Conciliadora) Cód. Produto Cartão

### Parâmetros
- BH_CONURIVENDA: Conciliadora URI Envio de Vendas
- BH_CONHOSTVENDA: Conciliadora Host Envio de Vendas
- BH_CONSOAPVENDA: Conciliadora SOAP Action Envio Vendas
- BH_CONTOKENAPI: Conciliadora Token de Acesso API
- BH_CONTOPBAIXA: Conciliadora TOP Baixa Pagamentos
- BH_CONUSUPDR: Conciliadora Cód. Usuário Padão para os Jobs
- BH_CONDRAPI: Conciliadora Dias de retroação na busca de pagamentos, cancelamentos e taxas de aluguel. 

### database
Para flexibilizar a busca de nsu, tid e autorizaçao foi criado 3 funçoes especiais que podem ser customizadas por clientes.
- BH_FC_CON_GET_AUT - Busca Autorizaçao
- BH_FC_CON_GET_NSU - Busca NSU
- BH_FC_CON_GET_TID - Busca TID

Essas 3 funçoes podem ser alteradas para o cliente conforme desejar.

## <span style="color:#6dc96a">Funcionamento</span>
### Enviando Vendas

Após realizar as configurações acima citadas, se inicia o processo operacional. 
 
O envio de vendas busca os dados na view ``BH_VW_CON_GET_FIN_VENDAS`` filtrando os registros por empresa, parceiro adm e estabelecimento.
Estas são as chaves da tela "Estabelecimento", portanto para cada registro na tela, um xml distinto será enviado para a conciliadora.

 
Após o processamento, a aba "Vendas" será preenchida com a resposta da conciliadora. 
Caso ocorra algum erro no processo, haverá detalhes sobre na aba "Logger Conciliadora".

Para conferência, os arquivos enviados são gravados na máquina de aplicação.
Como na imagem abaixo.

![Cópia de Envios](docs/imgs/arquivosrepositorio.PNG)

Vídeo sobre envio de vendas: <https://drive.google.com/file/d/1lJBvUyAwQjZA0KTVq-B5xihbS5jLvhHh/view?usp=sharing>
### Buscando Pagamentos
O sistema busca os pagamentos de forma automaizada.
Po padrão está configurado para buscar os dados as 17:30 de cada dia.

Pode ser acionada pelo botão "Buscar Pagamentos" na tela "Estabelecimento".
O processo precisa ser feito por estabelecimento cadastrado. 

O usuário pode filtrar a busca na Conciliadora por data de pagamento, NSU ou TID. 
Assim que o processamento for finalizado, a aba "Pagamentos" recebe o resultado do processamento. 

Essa aba funciona como um log, portanto registra uma linha para cada vez que um pagamento é processado. 
Nos detalhes de cada linha é possível obter todas as informações sobre a transação, como: os dados na conciliadora, se a baixa foi ou não realizada e o motivo. 

![Aba Pagamento 1](docs/imgs/pagamento1.PNG)
![Aba Pagamento 2](docs/imgs/pagamento2.PNG)

**Se nenhum registro for gerado nesta aba, verifique aba "Logger Conciliadora".**

É normal que um determinado financeiro não seja baixado por falha. As mais comuns são: divergência de Nsu e/ou Tid, divergência de parcelas e valores. 
O operador de conciliação deve entender a falha com as informações dessa aba e buscar a correção na tela "Mov. Financeira" ou na Conciliadora. 

**Nota:** O processo é preparado para baixar um financeiro a cada transação na conciliadora. Ou seja, não é possível
baixar mais de um financeiro com uma transação da conciliadora. Com transação da conciliadora queremos dizer NSU ou TID/parcela.
Empresas que pagam mais de uma nota fiscal com o mesmo cartão devem formar duplicadas ou algo neste sentido.

### Buscando Cancelamentos
A busca de cancelamento é espelho da de pagamentos, com apenas uma diferença, ao ínves dos dados serem baixados e conciliados, eles são persistos na aba de "Cancelamentos".
O cancelamento de vendas não é um processo trivial, possui particularidades que precisam ser analisadas caso a caso pela equipe operacional. 
Regularmente, essa aba deve ser consultada.

### Buscando Taxa de Aluguel
As taxas de aluguel sao baixadas juntamente com o pagamento, nao sendo necessario tomar nenhuma açao extra.
Os financeiros da taxa sao gerados com os dados informados na aba aluguel


{{PARAMETROS}}

{{DICIONARIO}}

## <span style="color:#6dc96a">Chagelog</span>
- **08/06/2022**  
    - por adamo.meirelles  
        - Criação tela help.   

- **08/06/2022**  
    - por guilherme.alves  
        - Fazer com que o financeiro seja encontrado somente pelo Id de Pagamento.
        - Corrige função de gerar zeros a esquerda no oracle. Em alguns casos o valor estava sendo zerado. 
        - Altera pojo's para que seja possível enviar as vendas de vários estabelecimentos.
        - Restaura arquivos de sql perdidos em merge.

- **28/06/2022**  
    - por guilherme.alves  
        - Retira todos os apelidos dos scritps sql; Isso não pode ocorrer, 
        caso contrário ele força o usuário sankhya e se usado na teste ou outra base, teremos problemas.

- **19/07/2022**
    - por guilherme.alves
        - Atualizando versão da Lugh (5.4.55) para evitar erros de compatibilidade com o RetrofitLugh.
    
- **21/07/2022**
  - por guilherme.alves
    - Atualiza timeout na busca de pagamentos. Evita que a falha de envio para uma empresa aborte as demais.

- **22/07/2022**
    - por guilherme.alves
        - O parceiro origem deve ser o da nota e não do financeiro. Motivo: O Sankhya, nativamente, troca o parceiro do 
          financeiro para o administrador em alguns casos.

- **27/07/2022**
    - por guilherme.alves
        - Inverte a regra de correção do parceiro adm. para JOB. Motivo: Movimentos vindos do Fast não estão sendo contemplados pelo listener.

- **08/09/2022**
    - por guilherme.alves
        - Correções no envio de vendas via JOB.
        - Evitar que o processamento seja feito infinitamente no minuto configurado pela expressão CRON.

- **12/09/2022**
  - por guilherme.alves
      - Corrige script oracle função completa com zeros a esquerda.

- **29/11/2022**
    - por guilherme.alves
        - Melhorias gerais após homologação na Pneubras, como: tratamento do desmembramento e NPE em taxa de aluguel.
        - Corrige UI nos campos da conciliadora no tipo de título. Nome e aba.
        - Criação de campo descrição na tela de Estabelecimento.

- **06/12/2022**
    - por guilherme.alves
        - Soma/Subtrai o desconto no valor do desdobramento. Funcionalidade importante para corrigir erros operacionais. Nestes casos o valor do desdobramento não pode ser alterado.
        - Aprimora o tratamento de parceiro adm para lidar com grandes volumes.
        - Força o valor líquido para 2 casas decimais arredondando.
- **19/01/2023**
  - por guilherme.alves
    - Cria cadastro de exceção de estabelecimento por tipo de título. Ou seja, determinado tipo de título só poderá ser enviado
    se a venda for de determinado estabelecimento. Necessário quando uma mesma empresa/adquirente têm mais de um estabelecimento.
    - Cria botão no financeiro para buscar o status de conciliação com base no Id. Pagamento.
    - orreção na operação de buscar o status das vendas enviadas através do financeiro. Estratégia de utilizar classes genêricas foi revertida.

- **11/02/2022**
  - por guilherme.alves
    - Melhoria: Adiciona parâmetro BH_DIASLIMLOG para definir se o "Estabelecimento" será usado como filtro nas buscas da API de pagamentos.
    O CNPJ sempre é usado e é mais abrangente que o "Estabelecimento". O cliente pode optar por não cadastrar todos os estabelecimentos e buscar
    por CPNJ. As vendas não levam em consideração o Estabelecimento e sim o IdEmpresa Conciliadora que é 1 por CNPJ.

- **22/02/2023**
    - por guilherme.alves
      - Melhoria: Enviar vendas com o atributo "Lote" como sendo o cód. parceiro adquirente. Assim para registros de mesmo IdEmpresa
      as vendas não serão substituídas ao serem enviadas de forma separada.
      - Melhoria: Adiciona botão na tela "Mov. Financeira" para consultar o status da venda na Conciliadora.
      Isso evitará que o operador tenha que acessar o portal da conciliadora para obter essas informações.

<div style="position:absolute;right:0;padding:10px">
    <img src="https://www.sankhya.com.br/wp-content/uploads/2021/07/logo-horizontal-primary-color-dark.svg">
</div> 
