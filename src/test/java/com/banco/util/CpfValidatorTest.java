package com.banco.util;

import com.banco.exception.CpfInvalidoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class CpfValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "12345678909", "529.982.247-25", "123.456.789-09"})
    @DisplayName("Deve validar CPFs com checksum correto")
    void deveValidarCpfsValidos(String cpf) {
        assertThat(CpfValidator.isValido(cpf)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"11111111111", "00000000000", "12345678900", "123", "", "abc"})
    @DisplayName("Deve rejeitar CPFs inválidos ou repetidos")
    void deveRejeitarCpfsInvalidos(String cpf) {
        assertThat(CpfValidator.isValido(cpf)).isFalse();
    }

    @Test
    @DisplayName("Deve lançar CpfInvalidoException quando CPF for inválido no validarEFormatar")
    void deveLancarExcecaoParaCpfInvalido() {
        assertThatThrownBy(() -> CpfValidator.validarEFormatar("123"))
                .isInstanceOf(CpfInvalidoException.class)
                .hasMessageContaining("CPF inválido");
    }

    @Test
    @DisplayName("Deve formatar CPF válido com máscara de pontos e hífen")
    void deveFormatarCpfValido() {
        String formatado = CpfValidator.validarEFormatar("52998224725");
        assertThat(formatado).isEqualTo("529.982.247-25");
    }
}
