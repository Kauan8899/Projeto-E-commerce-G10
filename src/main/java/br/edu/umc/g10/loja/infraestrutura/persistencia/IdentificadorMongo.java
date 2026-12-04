package br.edu.umc.g10.loja.infraestrutura.persistencia;

import org.bson.types.ObjectId;

/** Gera os identificadores dos documentos antes de gravar, já que as entidades do domínio são imutáveis. */
final class IdentificadorMongo {

    private IdentificadorMongo() {
    }

    /** Mantém o identificador existente ou gera um novo {@link ObjectId} para documentos novos. */
    static String garantir(String identificadorAtual) {
        if (identificadorAtual == null) {
            return new ObjectId().toHexString();
        }
        return identificadorAtual;
    }
}
