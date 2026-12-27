package br.com.dbu.experimental.core.combat;

/** Resposta do servidor a um pedido. Só OK altera Ki. */
public enum ActionResult {
    OK, TICK_INVALIDO, DADOS_INVALIDOS, BLOQUEADA, EM_ESPERA, ATORDOADO, GUARDA_QUEBRADA,
    JA_ATIVO, NAO_ATIVO, DEFENDENDO, ESQUIVANDO, CARREGANDO, KI_INSUFICIENTE,
    CARGA_CANCELADA, CARGA_INTERROMPIDA, CARGA_EXPIRADA, DISPARO_RECUSADO, EXAUSTO, NAO_PERMITIDO, STAMINA_INSUFICIENTE;
    public boolean ok() { return this == OK; }
}
