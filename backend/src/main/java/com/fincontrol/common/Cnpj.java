package com.fincontrol.common;

/** Normalização e validação de CNPJ pelos dígitos verificadores. */
public final class Cnpj {

    private Cnpj() {
    }

    /** Remove tudo que não for dígito (pontos, barra, hífen). */
    public static String normalizar(String cnpj) {
        return cnpj == null ? "" : cnpj.replaceAll("\\D", "");
    }

    public static boolean valido(String cnpj) {
        if (cnpj == null || !cnpj.matches("\\d{14}")) {
            return false;
        }
        if (cnpj.chars().distinct().count() == 1) { // 00000000000000, 11111111111111...
            return false;
        }
        return digito(cnpj, 12) == cnpj.charAt(12) - '0'
                && digito(cnpj, 13) == cnpj.charAt(13) - '0';
    }

    private static int digito(String cnpj, int tamanho) {
        int peso = tamanho - 7; // 5 para o 1º dígito, 6 para o 2º
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (cnpj.charAt(i) - '0') * peso--;
            if (peso < 2) {
                peso = 9;
            }
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
