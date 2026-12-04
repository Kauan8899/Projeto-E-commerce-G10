# Sequência: login pela tela (Spring Security)

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant Csrf as CsrfFilter
    participant Filtro as UsernamePasswordAuthenticationFilter
    participant Provedor as DaoAuthenticationProvider
    participant Usuarios as ServicoDeUsuariosAutenticados
    participant Clientes as RepositorioDeClientesMongo
    participant Senhas as PasswordEncoder (BCrypt)
    participant Tratador as TratadorDeLoginBemSucedido
    participant Servico as ServicoDeClientes

    Cliente->>Csrf: POST /entrar (email, senha, _csrf)
    alt token CSRF ausente ou inválido
        Csrf-->>Cliente: 403
    end
    Csrf->>Filtro: segue a cadeia
    Filtro->>Provedor: authenticate(email, senha)
    Provedor->>Usuarios: loadUserByUsername(email)
    Usuarios->>Clientes: buscarPorEmail(Email)
    Clientes-->>Usuarios: Cliente
    Usuarios-->>Provedor: UserDetails (hash, ROLE_CLIENTE ou ROLE_ADMINISTRADOR, ativo)
    Provedor->>Senhas: matches(senha, hash)
    alt senha errada ou e-mail inexistente
        Senhas-->>Provedor: false
        Filtro-->>Cliente: 302 /entrar?erro
    else senha correta
        Senhas-->>Provedor: true
        Note over Filtro: troca o id da sessão<br/>(proteção contra fixação de sessão)
        Filtro->>Tratador: onAuthenticationSuccess
        Tratador->>Servico: registrarAcesso(email)
        Servico->>Clientes: salvar(cliente com dataUltimoAcesso)
        Tratador-->>Cliente: 302 para a página pedida antes do login (ou /)
    end
```
