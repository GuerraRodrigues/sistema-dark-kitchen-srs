package br.com.comandadigital.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CnpjValidatorTest {

    @Test
    void aceitaCnpjValidoComESemMascara() {
        assertTrue(CnpjValidator.cnpjValido("11222333000181"));
        assertTrue(CnpjValidator.cnpjValido("11.222.333/0001-81"));
    }

    @Test
    void rejeitaCnpjInvalido() {
        assertFalse(CnpjValidator.cnpjValido("11222333000182"));
        assertFalse(CnpjValidator.cnpjValido("11111111111111"));
        assertFalse(CnpjValidator.cnpjValido("123"));
        assertFalse(CnpjValidator.cnpjValido(null));
    }
}
