package com.fidness.web.security;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneradorPassword {

    private static final int LONGITUD_MINIMA = 8;
    private static final int MAXIMO_BYTES_BCRYPT = 72;
    private static final int COSTO_BCRYPT = 10;

    public static void main(String[] args) {

        Console consola = System.console();

        if (consola == null) {

            System.err.println(
                    "Ejecuta esta clase desde una terminal interactiva."
            );

            return;
        }

        System.out.println("==========================================");
        System.out.println(" FIDNESS WEB - GENERADOR DE CONTRASEÑAS");
        System.out.println("==========================================");

        char[] password = null;
        char[] confirmacion = null;
        byte[] passwordBytes = null;

        try {

            // 1. SOLICITAR CONTRASEÑA

            password = consola.readPassword(
                    "Ingresa la contraseña: "
            );

            if (password == null
                    || password.length < LONGITUD_MINIMA) {

                System.err.println(
                        "La contraseña debe tener al menos 8 caracteres."
                );

                return;
            }

            // 2. VALIDAR LÍMITE DE BCRYPT

            passwordBytes = new String(password)
                    .getBytes(StandardCharsets.UTF_8);

            if (passwordBytes.length > MAXIMO_BYTES_BCRYPT) {

                System.err.println(
                        "La contraseña no puede superar los 72 bytes."
                );

                return;
            }

            // 3. CONFIRMAR CONTRASEÑA

            confirmacion = consola.readPassword(
                    "Confirma la contraseña: "
            );

            if (confirmacion == null
                    || !Arrays.equals(password, confirmacion)) {

                System.err.println(
                        "Las contraseñas no coinciden."
                );

                return;
            }

            // 4. GENERAR HASH BCRYPT

            BCryptPasswordEncoder encoder =
                    new BCryptPasswordEncoder(COSTO_BCRYPT);

            String hash = encoder.encode(
                    new String(password)
            );

            // 5. VERIFICAR HASH GENERADO

            boolean coincide = encoder.matches(
                    new String(password),
                    hash
            );

            if (!coincide) {

                System.err.println(
                        "No fue posible verificar el hash generado."
                );

                return;
            }

            // 6. MOSTRAR RESULTADO

            System.out.println();
            System.out.println("Hash generado correctamente.");
            System.out.println();
            System.out.println("HASH BCrypt:");
            System.out.println(hash);
            System.out.println();
            System.out.println("Factor de costo: " + COSTO_BCRYPT);
            System.out.println("Verificación: CORRECTA");

        } finally {

            // 7. LIMPIAR ARREGLOS DE MEMORIA

            if (password != null) {
                Arrays.fill(password, '\0');
            }

            if (confirmacion != null) {
                Arrays.fill(confirmacion, '\0');
            }

            if (passwordBytes != null) {
                Arrays.fill(passwordBytes, (byte) 0);
            }
        }
    }
}