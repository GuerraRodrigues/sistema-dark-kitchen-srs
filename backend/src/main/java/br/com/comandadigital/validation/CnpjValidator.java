package br.com.comandadigital.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Valida CNPJ pelo algoritmo dos dígitos verificadores (RN07). Aceita com ou sem máscara. */
public class CnpjValidator implements ConstraintValidator<CnpjValido, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        return cnpjValido(valor);
    }

    public static boolean cnpjValido(String valor) {
        if (valor == null) return false;
        String cnpj = valor.replaceAll("\\D", "");
        if (cnpj.length() != 14 || cnpj.chars().distinct().count() == 1) return false;
        return digito(cnpj, 12) == cnpj.charAt(12) - '0'
                && digito(cnpj, 13) == cnpj.charAt(13) - '0';
    }

    private static int digito(String cnpj, int tamanho) {
        int soma = 0;
        int peso = tamanho - 7;
        for (int i = 0; i < tamanho; i++) {
            soma += (cnpj.charAt(i) - '0') * peso--;
            if (peso < 2) peso = 9;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    public static String somenteDigitos(String valor) {
        return valor == null ? null : valor.replaceAll("\\D", "");
    }
}
