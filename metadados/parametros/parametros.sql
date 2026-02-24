--BH_CONURIVENDA
INSERT INTO SANKHYA.TSIPAR
(CHAVE, DESCRICAO, CODUSU, TIPO, MODULO, CLASSE, ABA, LOGICO, INTEIRO, NUMDEC, "DATA", TEXTO)
VALUES('BH_CONURIVENDA', 'Conciliadora URI Envio de Vendas', 0, 'T', 'G', 'Especiais', 'Personalizações BH', 'S', 0, NULL, NULL, 'http://webservice.conciliadora.com.br/WSConciliadoraCliente/WSCACliente.svc');

--BH_CONHOSTVENDA
INSERT INTO SANKHYA.TSIPAR
(CHAVE, DESCRICAO, CODUSU, TIPO, MODULO, CLASSE, ABA, LOGICO, INTEIRO, NUMDEC, "DATA", TEXTO)
VALUES('BH_CONHOSTVENDA', 'Conciliadora Host Envio de Vendas', 0, 'T', 'G', 'Especiais', 'Personalizações BH', 'S', 0, NULL, NULL, 'webservice.conciliadora.com.br');

--BH_CONSOAPVENDA
INSERT INTO SANKHYA.TSIPAR
(CHAVE, DESCRICAO, CODUSU, TIPO, MODULO, CLASSE, ABA, LOGICO, INTEIRO, NUMDEC, "DATA", TEXTO)
VALUES('BH_CONSOAPVENDA', 'Conciliadora SOAP Action Envio Vendas', 0, 'T', 'G', 'Especiais', 'Personalizações BH', 'S', 0, NULL, NULL, 'http://tempuri.org/IWSCACliente/XmlVendaCliente');

--BH_CONTOKENAPI
INSERT INTO SANKHYA.TSIPAR
(CHAVE, DESCRICAO, CODUSU, TIPO, MODULO, CLASSE, ABA, LOGICO, INTEIRO, NUMDEC, "DATA", TEXTO)
VALUES('BH_CONTOKENAPI', 'Conciliadora Token de Acesso API', 0, 'T', 'G', 'Especiais', 'Personalizações BH', 'S', 0, NULL, NULL, 'bccbe2fb-dbac-48e6-851e-d0f8c12c8163');

--BH_CONTOPBAIXA
INSERT INTO SANKHYA.TSIPAR
(CHAVE, DESCRICAO, CODUSU, TIPO, MODULO, CLASSE, ABA, LOGICO, INTEIRO, NUMDEC, "DATA", TEXTO)
VALUES('BH_CONTOPBAIXA', 'Conciliadora TOP Baixa Pagamentos', 0, 'I', 'G', 'Especiais', 'Personalizações BH', 'S', 0, NULL, NULL, NULL);
