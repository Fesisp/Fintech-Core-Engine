package com.banco.util;

import com.banco.exception.CpfInvalidoException;

public class CpfValidator {

    public static String limpar(String cpf) {
        if (cpf == null) {
            return "";
        }
        return cpf.replaceAll("\\D", "");
    }

    public static boolean isValido(String cpf) {
        String cleanCpf = limpar(cpf);
        if (cleanCpf.length() != 11) {
            return false;
        }

        // Check for known invalid repeated CPFs (00000000000, 11111111111, etc)
        if (cleanCpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        try {
            int soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += (cleanCpf.charAt(i) - '0') * (10 - i);
            }
            int digito1 = 11 - (soma % 11);
            if (digito1 >= 10) {
                digito1 = 0;
            }

            soma = 0;
            for (int i = 0; i < 10; i++) {
                soma += (cleanCpf.charAt(i) - '0') * (11 - i);
            }
            int digito2 = 11 - (soma % 11);
            if (digito2 >= 10) {
                digito2 = 0;
            }

            return (cleanCpf.charAt(9) - '0' == digito1) && (cleanCpf.charAt(10) - '0' == digito2);
        } catch (Exception e) {
            return false;
        }
    }

    public static String validarEFormatar(String cpf) {
        String cleanCpf = limpar(cpf);
        if (!isValido(cleanCpf)) {
            throw new CpfInvalidoException("CPF inválido: '" + cpf + "'. Forneça um CPF válido com 11 dígitos.");
        }
        return String.format("%s.%s.%s-%s",
                cleanCpf.substring(0, 3),
                cleanCpf.substring(3, 6),
                cleanCpf.substring(6, 9),
                cleanCpf.substring(9, 11));
    }
}
