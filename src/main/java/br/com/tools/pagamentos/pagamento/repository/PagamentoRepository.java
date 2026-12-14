package br.com.tools.pagamentos.pagamento.repository;

import br.com.tools.pagamentos.pagamento.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagamentoRepository extends JpaRepository<Pagamento, String> {
}
