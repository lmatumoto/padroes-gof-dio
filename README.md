


1. Nova Classe ClienteFacade
Responsabilidades:
Centraliza operações de cliente
Abstrai integrações com ViaCEP e Banco de Dados
Valida dados de entrada
Trata exceções
Fornece logging
2. Métodos Públicos na Facade:
buscarTodosClientes()
buscarClientePorId(Long id)
consultarEndereco(String cep)
inserirClienteComEndereco(Cliente cliente)
atualizarClienteComEndereco(Long id, Cliente cliente)
deletarCliente(Long id)
validarCliente(Cliente cliente) (privado)
3. Atualizado ClienteRestController
Agora injeta ClienteFacade em vez de ClienteService
Adicionados handlers de exceção (@ExceptionHandler)
Melhorados códigos HTTP (201 para POST, 204 para DELETE)
Documentação aprimorada
4. Benefícios:
✅ Cada classe tem responsabilidade bem definida
✅ Centralizando lógica de negócio na Facade
✅ Tratamento de exceções robusto
✅ Validações de entrada consistentes
✅ Logging integrado para auditoria
✅ Fácil manutenção e evolução

# Explorando Padrões de Projetos na Prática com Java

Repositório com as implementações dos padrões de projeto explorados no Lab "Explorando Padrões de Projetos na Prática com Java". Especificamente, este projeto explorou alguns padrões usando o Spring Framework, são eles:
- Singleton
- Strategy/Repository
- Facade
