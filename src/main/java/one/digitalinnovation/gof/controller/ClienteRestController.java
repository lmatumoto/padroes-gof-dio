package one.digitalinnovation.gof.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import one.digitalinnovation.gof.facade.ClienteFacade;
import one.digitalinnovation.gof.model.Cliente;

/**
 * Esse {@link RestController} delega para uma <b>Facade</b> explícita ({@link ClienteFacade}),
 * que abstrai toda a complexidade de integrações (Banco de Dados H2 e API do ViaCEP) 
 * em uma interface simples e coesa (API REST).
 * 
 * <b>Benefícios:</b>
 * - Separação clara entre Controller e Facade
 * - Tratamento de exceções centralizado
 * - Responsabilidades bem definidas
 * 
 * @author falvojr
 */
@RestController
@RequestMapping("clientes")
public class ClienteRestController {

	@Autowired
	private ClienteFacade clienteFacade;

	/**
	 * GET /clientes - Busca todos os clientes
	 */
	@GetMapping
	public ResponseEntity<Iterable<Cliente>> buscarTodos() {
		return ResponseEntity.ok(clienteFacade.buscarTodosClientes());
	}

	/**
	 * GET /clientes/{id} - Busca cliente por ID
	 */
	@GetMapping("/{id}")
	public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(clienteFacade.buscarClientePorId(id));
	}

	/**
	 * POST /clientes - Cria um novo cliente
	 */
	@PostMapping
	public ResponseEntity<Cliente> inserir(@RequestBody Cliente cliente) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(clienteFacade.inserirClienteComEndereco(cliente));
	}

	/**
	 * PUT /clientes/{id} - Atualiza um cliente existente
	 */
	@PutMapping("/{id}")
	public ResponseEntity<Cliente> atualizar(@PathVariable Long id, @RequestBody Cliente cliente) {
		return ResponseEntity.ok(clienteFacade.atualizarClienteComEndereco(id, cliente));
	}

	/**
	 * DELETE /clientes/{id} - Deleta um cliente
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		clienteFacade.deletarCliente(id);
		return ResponseEntity.noContent().build();
	}

	/**
	 * Manipulador de exceções para requisições inválidas
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body("Erro na requisição: " + ex.getMessage());
	}

	/**
	 * Manipulador de exceções para erros internos
	 */
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body("Erro interno do servidor: " + ex.getMessage());
	}
}
