package br.com.tools.pagamentos.pagamento.controller;

import br.com.tools.pagamentos.pagamento.dto.request.PagamentoRequest;
import br.com.tools.pagamentos.pagamento.dto.response.PagamentoResponse;
import br.com.tools.pagamentos.pagamento.mapper.PagamentoMapper;
import br.com.tools.pagamentos.pagamento.model.Pagamento;
import br.com.tools.pagamentos.pagamento.service.PagamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pagamentos")
@Tag(name = "Pagamentos", description = "Pagamento, consulta e estorno de transações")
public class PagamentoController {

    static final String CABECALHO_TOTAL = "X-Total-Count";

    // evita estouro de int no offset (pagina * tamanho)
    static final int PAGINA_MAXIMA = 10_000_000;

    private final PagamentoService service;
    private final PagamentoMapper mapper;

    public PagamentoController(PagamentoService service, PagamentoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Realiza um pagamento",
            description = "Retorna 201 também para transações NEGADAS: a transação foi processada e registrada.")
    public ResponseEntity<PagamentoResponse> pagar(@Valid @RequestBody PagamentoRequest request) {
        Pagamento pagamento = service.pagar(mapper.toSolicitacao(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(pagamento.getId())
                .toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(pagamento));
    }

    @GetMapping
    @Operation(summary = "Consulta todos os pagamentos",
            description = "Paginado, do mais recente para o mais antigo. O total de registros vem no cabeçalho X-Total-Count.")
    public ResponseEntity<List<PagamentoResponse>> listar(
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "deve ser maior ou igual a 0")
            @Max(value = PAGINA_MAXIMA, message = "deve ser menor ou igual a " + PAGINA_MAXIMA) int pagina,
            @RequestParam(defaultValue = "50")
            @Min(value = 1, message = "deve ser maior ou igual a 1")
            @Max(value = 100, message = "deve ser menor ou igual a 100") int tamanho) {
        Page<Pagamento> resultado = service.listar(pagina, tamanho);
        return ResponseEntity.ok()
                .header(CABECALHO_TOTAL, String.valueOf(resultado.getTotalElements()))
                .body(resultado.map(mapper::toResponse).getContent());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um pagamento pelo id")
    public PagamentoResponse consultar(@PathVariable String id) {
        return mapper.toResponse(service.consultar(id));
    }

    @PostMapping("/{id}/estorno")
    @Operation(summary = "Estorna um pagamento autorizado")
    public PagamentoResponse estornar(@PathVariable String id) {
        return mapper.toResponse(service.estornar(id));
    }

    @GetMapping("/{id}/estorno")
    @Operation(summary = "Consulta o estorno de um pagamento")
    public PagamentoResponse consultarEstorno(@PathVariable String id) {
        return mapper.toResponse(service.consultarEstorno(id));
    }
}
