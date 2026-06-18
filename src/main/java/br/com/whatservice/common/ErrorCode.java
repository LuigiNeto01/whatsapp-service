package br.com.whatservice.common;

public enum ErrorCode {
    ERROR_AUTH_001("ERROR_AUTH_001", "Usuario ou senha invalidos."),
    ERROR_AUTH_002("ERROR_AUTH_002", "Token Bearer obrigatorio."),
    ERROR_AUTH_003("ERROR_AUTH_003", "Token invalido."),
    ERROR_RATE_LIMIT_001("ERROR_RATE_LIMIT_001", "Limite de envio excedido. Tente novamente em alguns instantes."),
    ERROR_BUCKET_001("ERROR_BUCKET_001", "Bucket indisponivel."),
    ERROR_BUCKET_002("ERROR_BUCKET_002", "Bucket S3 indisponivel."),
    ERROR_BUCKET_003("ERROR_BUCKET_003", "Falha ao salvar arquivo no bucket."),
    ERROR_BUCKET_004("ERROR_BUCKET_004", "Falha ao excluir arquivo do bucket."),
    ERROR_REQUISICAO_001("ERROR_REQUISICAO_001", "Requisicao invalida."),
    ERROR_VALIDACAO_001("ERROR_VALIDACAO_001", "Erro de validacao da requisicao."),
    ERROR_RECURSO_001("ERROR_RECURSO_001", "Recurso nao encontrado."),
    ERROR_INTERNO_001("ERROR_INTERNO_001", "Erro interno do servidor.");

    private final String value;
    private final String template;

    ErrorCode(String value, String template) {
        this.value = value;
        this.template = template;
    }

    public String value() {
        return value;
    }

    public String template() {
        return template;
    }
}
