package br.edu.umc.g10.loja.dominio.cliente;

import java.util.Optional;

/**
 * Porta de persistência de clientes (Inversão de Dependência): o domínio e os serviços conhecem só esta
 * interface; a implementação com MongoDB fica na camada de infraestrutura.
 */
public interface RepositorioDeClientes {

    Cliente salvar(Cliente cliente);

    Optional<Cliente> buscarPorId(String id);

    Optional<Cliente> buscarPorEmail(Email email);

    boolean existeComEmail(Email email);

    boolean existeComCpf(Cpf cpf);
}
