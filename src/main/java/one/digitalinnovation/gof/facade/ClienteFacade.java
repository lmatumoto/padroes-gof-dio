package one.digitalinnovation.gof.facade;

import java.util.Optional;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.service.ClienteService;
import one.digitalinnovation.gof.service.ViaCepService;

/**
 * Facade explícita que abstrai toda a complexidade de integrações 
 * (Banco de Dados H2 e API do ViaCEP) em uma interface simples e coesa.
 */
@Component
public class ClienteFacade {

	private static final Logger logger = Logger.getLogger(ClienteFacade.class.getName());

	@Autowired
	private ClienteService clienteService;

	@Autowired
	private ViaCepService viaCepService;

	/**
	 * Busca todos os clientes cadastrados.
	 * 
	 * @return Iterável contendo todos os clientes
	 */
	public Iterable<Cliente> buscarTodosClientes() {
		logger.info("Buscando todos os clientes");
		return clienteService.buscarTodos();
	}

	/**
	 * Busca um cliente pelo ID.
	 * 
	 * @param id ID do cliente
	 * @return Cliente encontrado
	 * @throws IllegalArgumentException se o cliente não for encontrado
	 */
	public Cliente buscarClientePorId(Long id) {
		logger.info("Buscando cliente com ID: " + id);
		
		if (id == null || id <= 0) {
			throw new IllegalArgumentException("ID do cliente deve ser maior que zero");
		}
		
		Optional<Cliente> cliente = Optional.ofNullable(clienteService.buscarPorId(id));
		return cliente.orElseThrow(() -> 
			new IllegalArgumentException("Cliente não encontrado com ID: " + id));
	}

	/**
	 * Consulta um CEP na API ViaCEP.
	 * 
	 * @param cep CEP a ser consultado
	 * @return Endereço encontrado
	 * @throws IllegalArgumentException se o CEP for inválido
	 */
	public Endereco consultarEndereco(String cep) {
		logger.info("Consultando endereço para CEP: " + cep);
		
		if (cep == null || cep.isEmpty()) {
			throw new IllegalArgumentException("CEP não pode estar vazio");
		}
		
		try {
			Endereco endereco = viaCepService.consultarCep(cep);
			if (endereco == null) {
				throw new IllegalArgumentException("CEP não encontrado: " + cep);
			}
			logger.info("Endereço consultado com sucesso para CEP: " + cep);
			return endereco;
		} catch (Exception e) {
			logger.severe("Erro ao consultar CEP: " + e.getMessage());
			throw new RuntimeException("Erro ao consultar CEP: " + cep, e);
		}
	}

	/**
	 * Insere um novo cliente com validação de endereço.
	 * 
	 * @param cliente Cliente a ser inserido
	 * @return Cliente inserido
	 * @throws IllegalArgumentException se os dados forem inválidos
	 */
	public Cliente inserirClienteComEndereco(Cliente cliente) {
		logger.info("Inserindo novo cliente: " + cliente.getNome());
		
		validarCliente(cliente);
		
		try {
			clienteService.inserir(cliente);
			logger.info("Cliente inserido com sucesso: " + cliente.getId());
			return cliente;
		} catch (Exception e) {
			logger.severe("Erro ao inserir cliente: " + e.getMessage());
			throw new RuntimeException("Erro ao inserir cliente", e);
		}
	}

	/**
	 * Atualiza um cliente existente.
	 * 
	 * @param id ID do cliente
	 * @param cliente Dados atualizados do cliente
	 * @return Cliente atualizado
	 * @throws IllegalArgumentException se o cliente não existir ou dados forem inválidos
	 */
	public Cliente atualizarClienteComEndereco(Long id, Cliente cliente) {
		logger.info("Atualizando cliente com ID: " + id);
		
		if (id == null || id <= 0) {
			throw new IllegalArgumentException("ID do cliente deve ser maior que zero");
		}
		
		validarCliente(cliente);
		
		try {
			clienteService.atualizar(id, cliente);
			logger.info("Cliente atualizado com sucesso: " + id);
			return cliente;
		} catch (Exception e) {
			logger.severe("Erro ao atualizar cliente: " + e.getMessage());
			throw new RuntimeException("Erro ao atualizar cliente", e);
		}
	}

	/**
	 * Deleta um cliente.
	 * 
	 * @param id ID do cliente a ser deletado
	 * @throws IllegalArgumentException se o ID for inválido
	 */
	public void deletarCliente(Long id) {
		logger.info("Deletando cliente com ID: " + id);
		
		if (id == null || id <= 0) {
			throw new IllegalArgumentException("ID do cliente deve ser maior que zero");
		}
		
		try {
			clienteService.deletar(id);
			logger.info("Cliente deletado com sucesso: " + id);
		} catch (Exception e) {
			logger.severe("Erro ao deletar cliente: " + e.getMessage());
			throw new RuntimeException("Erro ao deletar cliente", e);
		}
	}

	/**
	 * Valida os dados básicos de um cliente.
	 * 
	 * @param cliente Cliente a ser validado
	 * @throws IllegalArgumentException se os dados forem inválidos
	 */
	private void validarCliente(Cliente cliente) {
		if (cliente == null) {
			throw new IllegalArgumentException("Cliente não pode ser nulo");
		}
		
		if (cliente.getNome() == null || cliente.getNome().isEmpty()) {
			throw new IllegalArgumentException("Nome do cliente não pode estar vazio");
		}
		
		if (cliente.getEndereco() == null) {
			throw new IllegalArgumentException("Endereço do cliente não pode estar vazio");
		}
		
		if (cliente.getEndereco().getCep() == null || cliente.getEndereco().getCep().isEmpty()) {
			throw new IllegalArgumentException("CEP do endereço não pode estar vazio");
		}
	}
}
