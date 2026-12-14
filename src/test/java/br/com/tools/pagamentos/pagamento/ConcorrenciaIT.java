package br.com.tools.pagamentos.pagamento;

import br.com.tools.pagamentos.TestcontainersConfiguration;
import br.com.tools.pagamentos.pagamento.exception.EstornoNaoPermitidoException;
import br.com.tools.pagamentos.pagamento.exception.IdTransacaoDuplicadoException;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.model.StatusTransacao;
import br.com.tools.pagamentos.pagamento.repository.PagamentoRepository;
import br.com.tools.pagamentos.pagamento.service.PagamentoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.ID;
import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ConcorrenciaIT {

    private static final int REQUISICOES_SIMULTANEAS = 8;

    @Autowired
    private PagamentoService service;

    @Autowired
    private PagamentoRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    @Test
    void apenasUmPagamentoComOMesmoIdDeveSerAceito() throws Exception {
        SolicitacaoPagamento solicitacao = umPagamento().solicitacao();

        Resultado resultado = executarSimultaneamente(() -> service.pagar(solicitacao));

        assertThat(resultado.sucessos()).isEqualTo(1);
        assertThat(resultado.falhas()).hasSize(REQUISICOES_SIMULTANEAS - 1)
                .allMatch(IdTransacaoDuplicadoException.class::isInstance);
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void apenasUmEstornoSimultaneoDeveSerAceito() throws Exception {
        service.pagar(umPagamento().solicitacao());

        Resultado resultado = executarSimultaneamente(() -> service.estornar(ID));

        assertThat(resultado.sucessos()).isEqualTo(1);
        assertThat(resultado.falhas()).hasSize(REQUISICOES_SIMULTANEAS - 1)
                .allMatch(EstornoNaoPermitidoException.class::isInstance);
        assertThat(repository.findById(ID).orElseThrow().getStatus()).isEqualTo(StatusTransacao.CANCELADO);
    }

    private Resultado executarSimultaneamente(Callable<?> tarefa) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(REQUISICOES_SIMULTANEAS);
        CountDownLatch largada = new CountDownLatch(1);
        try {
            List<Future<?>> futuros = new ArrayList<>();
            for (int i = 0; i < REQUISICOES_SIMULTANEAS; i++) {
                futuros.add(executor.submit(() -> {
                    largada.await();
                    return tarefa.call();
                }));
            }
            largada.countDown();

            int sucessos = 0;
            List<Throwable> falhas = new ArrayList<>();
            for (Future<?> futuro : futuros) {
                try {
                    futuro.get(30, TimeUnit.SECONDS);
                    sucessos++;
                } catch (ExecutionException e) {
                    falhas.add(e.getCause());
                } catch (java.util.concurrent.TimeoutException e) {
                    falhas.add(e);
                }
            }
            return new Resultado(sucessos, falhas);
        } finally {
            executor.shutdownNow();
        }
    }

    private record Resultado(int sucessos, List<Throwable> falhas) {
    }
}
