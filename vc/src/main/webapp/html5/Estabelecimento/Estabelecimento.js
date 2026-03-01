angular
    .module('EstabelecimentoApp', ['snk'])
    .controller('EstabelecimentoController', EstabelecimentoController);

function EstabelecimentoController(ServiceProxy, MessageUtils, Criteria, SkApplicationInstance, ObjectUtils, DateUtils, SkApplication, PopUpParameter) {
    let self = this
    self.onDynaformLoaded = onDynaformLoaded
    self.otherOptionsLoader = otherOptionsLoader

    function onDynaformLoaded(dynaform, dataset) {
        if (dynaform.getEntityName() == 'bhConciliadoraEstabelecimento') {
            self.dynaform = dynaform;
            self.dataset = dataset;
        }
    }

    function otherOptionsLoader(dynaform) {

        if (dynaform.getEntityName() == 'bhConciliadoraEstabelecimento') {
            return [
                { label: '1. Enviar Vendas', action: enviarVen },
                { label: '2. Buscar Pagamentos', action: buscarPag },
                { label: '3. Buscar Cancelamentos', action: buscarCancel },
                { label: '4. Buscar Taxa Aluguel', action: buscarTaxaAluguel },
                { label: '5. Buscar Locação Ponto de Venda', action: buscarLocacaoPontoVenda }
            ];

        }
    }

    function enviarVen() {
        let estabecimentos = getSelecaoMultipla(self.dataset, 
            'ESTABELECIMENTO:estabelecimento, CODEMP:codEmp, CODPARCADMIN:codParcAdmin'
            )
        PopUpParameter.builder()
            .title('Enviar Vendas')
            .size('alert')
            .buildDateParameter('DATA', 'Data Inicial', true)
            .buildDateParameter('DATAFIN', 'Data Final', false)
            .buildStringParameter('TID', 'Tid', false)
            .buildStringParameter('NSU', 'NSU', false)
            .option('okLabel', 'Enviar')
            .show()
            .result.then( function (result) {
                let request = {
                    tid: (result.TID == -9999 ? null : result.TID),
                    nsu: (result.NSU == -9999 ? null : result.NSU),
                    dtIni:  (result.DATA == -9999 ? null : result.DATA),
                    dtFin: (result.DATAFIN == -9999 ? null : result.DATAFIN),
                    estabelecimentos: estabecimentos
                };
                // bhConcEnvioVendaService.enviarVendas({envioVendasPojo: request}).then(function (response) {
                //     MessageUtils.showInfo(response);
                // });
             ServiceProxy.callService("conciliadora@bhConcEnvioVendaSP.enviarVendas", {envioVendasPojo: request})
                 .then(function (response) {
                 MessageUtils.showInfo(response.responseBody.body);
             });

            });
    }

    function formatSankhyaDate(date) {
        const d = new Date(date);
        return d.getFullYear() + "-" +
            String(d.getMonth()+1).padStart(2,'0') + "-" +
            String(d.getDate()).padStart(2,'0') + " " +
            String(d.getHours()).padStart(2,'0') + ":" +
            String(d.getMinutes()).padStart(2,'0') + ":" +
            String(d.getSeconds()).padStart(2,'0');
    }

    function buscarPag() {
        let selecao = getSelecao(undefined, true)
        PopUpParameter.builder()
            .title('Buscar Pagamentos')
            .size('alert')
            .buildDateParameter('DATA', 'Data de Pagamento', true)
            .buildStringParameter('TID', 'Tid', false)
            .buildStringParameter('NSU', 'Nsu', false)
            .option('okLabel', 'Buscar')
            .show()
            .result.then(function (result) {
                let request = {
                    tid: result.TID,
                    nsu: result.NSU,
                    dt: result.DATA,
                    est: selecao[0].ESTABELECIMENTO,
                    codEmp: selecao[0].CODEMP,
                    codParc: selecao[0].CODPARCADMIN
                }
                // bhConcPagamentoService.buscarPagamentos(request).then(function (resposta) {
                //     MessageUtils.showInfo(resposta)
                // })

            ServiceProxy.callService("conciliadora@bhConcPagamentoSP.buscarPagamentos", request)
                .then(function (response) {
                    MessageUtils.showInfo(response.responseBody.body);
                });
            });
    }

    function buscarCancel() {
        let selecao = getSelecao(undefined, true)
        PopUpParameter.builder()
            .title('Buscar Cancelamentos')
            .size('alert')
            .buildDateParameter('DATA', 'Data', true)
            .buildStringParameter('TID', 'Tid', false)
            .buildStringParameter('NSU', 'Nsu', false)

            .option('okLabel', 'Buscar')
            .show()
            .result.then(
            function (result) {
                let request = {
                    tid: result.TID,
                    nsu: result.NSU,
                    dt: result.DATA,
                    est: selecao[0].ESTABELECIMENTO,
                    codEmp: selecao[0].CODEMP,
                    codParc: selecao[0].CODPARCADMIN
                }
                // bhConcCancelamentoService.buscarCancelamentos(request).then(function (resposta) {
                //     MessageUtils.showInfo(resposta)
                // })

                ServiceProxy.callService("conciliadora@bhConcCancelamentoSP.buscarCancelamentos", request)
                    .then(function (response) {
                        MessageUtils.showInfo(response.responseBody.body);
                    });
            });


    }

    function buscarTaxaAluguel() {
            let selecao = getSelecao(undefined, true)
            PopUpParameter.builder()
                .title('Buscar Taxas de Aluguel')
                .size('alert')
                .buildDateParameter('DATA', 'Data da Taxa', true)
                .buildStringParameter('TID', 'Tid', false)
                .buildStringParameter('NSU', 'Nsu', false)
                .option('okLabel', 'Buscar')
                .show()
                .result.then(function (result) {
                    let request = {
                        tid: result.TID,
                        nsu: result.NSU,
                        dt: result.DATA,
                        est: selecao[0].ESTABELECIMENTO,
                        codEmp: selecao[0].CODEMP,
                        codParc: selecao[0].CODPARCADMIN
                    }
                    // bhConcTaxaAluguelService.buscarTaxas(request).then(function (resposta) {
                    //     MessageUtils.showInfo(resposta)
                    // })

                ServiceProxy.callService("conciliadora@bhConcTaxaAluguelSP.buscarTaxas", request)
                    .then(function (response) {
                        MessageUtils.showInfo(response.responseBody.body);
                    });
                });
        }


    function buscarLocacaoPontoVenda() {
        let selecao = getSelecao(undefined, true)
        PopUpParameter.builder()
            .title('Buscar Locação Ponto Venda')
            .size('alert')
            .buildDateParameter('DATAINI', 'Data Inicial da Venda', true)
            .buildDateParameter('DATAFIN', 'Data Final da Venda', true)
            .option('okLabel', 'Buscar')
            .show()
            .result.then(function (result) {
                let request = {
                    dataInicial: result.DATAINI,
                    dataFinal: result.DATAFIN,
                    est: selecao[0].ESTABELECIMENTO,
                    codEmp: selecao[0].CODEMP,
                    codParc: selecao[0].CODPARCADMIN
                }
                // bhConcLocacaoPVService.buscarLocacaoPontoVenda(request).then(function (resposta) {
                //     MessageUtils.showInfo(resposta)
                // })

            ServiceProxy.callService("conciliadora@bhConcLocacaoPvSP.buscarLocacaoPontoVenda", request)
                .then(function (response) {
                    MessageUtils.showInfo(response.responseBody.body);
                });
            });
    }

    function getSelecao(fields, one = false) {
        let itens = self.dataset.getSelectedRecordsAsObjects(fields);
        if (itens.length === 0) {
            let item = self.dataset.getCurrentRowAsObject(fields);
            if (item) {
                itens = [item]
            }
        }

        if (itens.length === 0) {
            MessageUtils.showError(MessageUtils.TITLE_INTERNALERROR, 'Selecione um item a detalhar')
            return
        }
        if (one && itens.length > 1) {
            MessageUtils.showError(MessageUtils.TITLE_INTERNALERROR, 'Selecione apenas um item ')
            return
        }

        return itens

    }

    function getSelecaoMultipla(dataset, fields) {
        let itens = dataset.getSelectedRecordsAsObjects(fields);
        if (itens.length === 0) {
            let item = dataset.getCurrentRowAsObject(fields);
            if (item) {
                itens = [item]
            }
        }
        if (itens.length === 0) {
            MessageUtils.showError(MessageUtils.TITLE_INTERNALERROR, 'Selecione uma linha.')
            return
        }
        return itens
    }

}
