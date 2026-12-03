package controller;

/**
 * Estrutura de retorno composta representando os retornos duplos dos diagramas de colaboração
 * (ex: {@code msgErro, areaRemanescente} em CU04 e {@code msgErro, culturas} em CU05).
 *
 * @param <T> Tipo do valor retornado em caso de sucesso
 */
public record ResultadoOperacao<T>(String msgErro, T valor) {

    public boolean sucesso() {
        return msgErro == null;
    }

    public static <T> ResultadoOperacao<T> sucesso(T valor) {
        return new ResultadoOperacao<>(null, valor);
    }

    public static <T> ResultadoOperacao<T> erro(String msgErro) {
        return new ResultadoOperacao<>(msgErro, null);
    }
}
