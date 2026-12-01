package com.fincontrol.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CnpjTest {

    @Test
    void aceitaCnpjValido() {
        assertThat(Cnpj.valido("11222333000181")).isTrue();
    }

    @Test
    void rejeitaDigitoVerificadorErrado() {
        assertThat(Cnpj.valido("11222333000182")).isFalse();
    }

    @Test
    void rejeitaSequenciaRepetida() {
        assertThat(Cnpj.valido("11111111111111")).isFalse();
    }

    @Test
    void rejeitaTamanhoErradoENulo() {
        assertThat(Cnpj.valido("123")).isFalse();
        assertThat(Cnpj.valido(null)).isFalse();
    }

    @Test
    void normalizaRemovendoPontuacao() {
        assertThat(Cnpj.normalizar("11.222.333/0001-81")).isEqualTo("11222333000181");
    }
}
