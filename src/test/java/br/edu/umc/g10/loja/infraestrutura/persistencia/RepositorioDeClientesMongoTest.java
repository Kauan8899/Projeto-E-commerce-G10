package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Cpf;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;

@TesteDePersistencia
class RepositorioDeClientesMongoTest {

    @Autowired
    private RepositorioDeClientesMongo repositorio;

    @Autowired
    private MongoTemplate mongo;

    @Autowired
    private CriadorDeIndices criadorDeIndices;

    @BeforeEach
    void limparColecao() {
        mongo.dropCollection(RepositorioDeClientesMongo.COLECAO);
        criadorDeIndices.run(new DefaultApplicationArguments());
    }

    @Test
    void gravaUmClienteNovoComEnderecoEmbutidoELeDeVolta() {
        Cliente salvo = repositorio.salvar(DadosDeTeste.cliente().comId(null));

        assertThat(salvo.id()).hasSize(24);
        assertThat(repositorio.buscarPorId(salvo.id())).contains(salvo);
        Document documento = mongo.getCollection(RepositorioDeClientesMongo.COLECAO).find().first();
        assertThat(documento.getString("email")).isEqualTo("maria@example.com");
        assertThat(documento.getString("cpf")).isEqualTo("52998224725");
        assertThat(documento.get("endereco", Document.class).getString("cidade")).isEqualTo("Mogi das Cruzes");
    }

    @Test
    void atualizarMantemOMesmoIdentificador() {
        Cliente salvo = repositorio.salvar(DadosDeTeste.cliente().comId(null));

        repositorio.salvar(salvo.registrarAcesso(DadosDeTeste.MOMENTO));

        assertThat(mongo.getCollection(RepositorioDeClientesMongo.COLECAO).countDocuments()).isEqualTo(1);
        assertThat(repositorio.buscarPorId(salvo.id())).get().extracting(Cliente::dataUltimoAcesso)
                .isEqualTo(DadosDeTeste.MOMENTO);
    }

    @Test
    void encontraPorEmailEConfereEmailECpfExistentes() {
        Cliente salvo = repositorio.salvar(DadosDeTeste.cliente().comId(null));

        assertThat(repositorio.buscarPorEmail(new Email("maria@example.com"))).contains(salvo);
        assertThat(repositorio.buscarPorEmail(new Email("outra@example.com"))).isEmpty();
        assertThat(repositorio.existeComEmail(new Email("maria@example.com"))).isTrue();
        assertThat(repositorio.existeComEmail(new Email("outra@example.com"))).isFalse();
        assertThat(repositorio.existeComCpf(new Cpf(DadosDeTeste.CPF_VALIDO))).isTrue();
        assertThat(repositorio.existeComCpf(new Cpf(DadosDeTeste.OUTRO_CPF_VALIDO))).isFalse();
        assertThat(repositorio.buscarPorId("000000000000000000000000")).isEmpty();
    }

    @Test
    void indiceUnicoImpedeDoisClientesComOMesmoEmail() {
        repositorio.salvar(DadosDeTeste.cliente().comId(null));
        repositorio.salvar(DadosDeTeste.administrador().comId(null));

        assertThatThrownBy(() -> repositorio.salvar(DadosDeTeste.cliente().comId(null)))
                .isInstanceOf(DuplicateKeyException.class);
        assertThat(mongo.getCollection(RepositorioDeClientesMongo.COLECAO).countDocuments()).isEqualTo(2);
    }
}
