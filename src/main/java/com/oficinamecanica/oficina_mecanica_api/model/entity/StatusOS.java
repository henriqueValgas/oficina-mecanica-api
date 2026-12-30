package com.oficinamecanica.oficina_mecanica_api.model.entity;

public enum StatusOS {

    ABERTA, EM_EXECUSAO, FINALIZADA, ENCERRADA, CANCELADA;

    public boolean podeTransicionarPara(StatusOS novoStatus) {

        switch (this) {
            case ABERTA:

                return novoStatus == EM_EXECUSAO
                        || novoStatus == CANCELADA;
            case EM_EXECUSAO:

                return novoStatus == FINALIZADA;
            case FINALIZADA:

                return novoStatus == ENCERRADA;
            case ENCERRADA:
            case CANCELADA:

                return false;
            default:

                return false;
        }
    }
}
