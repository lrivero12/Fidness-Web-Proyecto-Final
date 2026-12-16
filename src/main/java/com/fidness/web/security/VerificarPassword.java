package com.fidness.web.security;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Pattern;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class VerificarPassword {

    private static final int MAXIMO_BYTES_BCRYPT = 72;

    private static final Pattern FORMATO_BCRYPT =
            Pattern.compile(
                    "^\\$2[aby]\\$(0[4-9]|[12][0-9]|3[01])\\$"
                    + "[./A-Za-z0-9]{53}$"
            );

    public static void main(String[] args) {

        Console consola = System.console();

        if (consola == null) {

            System.err.println(
                    "Ejecuta esta clase desde una terminal interactiva."
            );

            return;
        }

        System.out.println("==========================================");
        System.out.println(" FIDNESS WEB - VERIFICADOR DE CONTRASEÑAS");
        System.out.println("==========================================");

        char[] password = null;
        byte[] passwordBytes = null;

        try {

            // 1. SOLICITAR HASH

            String hash = consola.readLine(
                    "Ingresa el hash BCrypt: "
            );

            if (hash == null || hash.isBlank()) {

                System.err.println(
                        "El hash no puede estar vacío."
                );

                return;
            }

            hash = hash.trim();

            // 2. VALIDAR FORMATO DEL HASH

            if (!FORMATO_BCRYPT.matcher(hash).matches()) {

                System.err.println(
                        "El hash ingresado no tiene un formato BCrypt válido."
                );

                return;
            }

            // 3. VALIDAR FACTOR DE COSTO

            int costo = Integer.parseInt(
                    hash.substring(4, 6)
            );

            if (costo > 14) {

                System.err.println(
                        "El factor de costo supera el límite de esta herramienta."
                );

                return;
            }

            // 4. SOLICITAR CONTRASEÑA

            password = consola.readPassword(
                    "Ingresa la contraseña que deseas verificar: "
            );

            if (password == null || password.length == 0) {

                System.err.println(
                        "La contraseña no puede estar vacía."
                );

                return;
            }

            passwordBytes = new String(password)
                    .getBytes(StandardCharsets.UTF_8);

            if (passwordBytes.length > MAXIMO_BYTES_BCRYPT) {

                System.err.println(
                        "La contraseña no puede superar los 72 bytes."
                );

                return;
            }

            // 5. VERIFICAR CONTRASEÑA

            BCryptPasswordEncoder encoder =
                    new BCryptPasswordEncoder();

            boolean coincide = encoder.matches(
                    new String(password),
                    hash
            );

            // 6. MOSTRAR RESULTADO

            System.out.println();
            System.out.println("==========================================");

            if (coincide) {

                System.out.println("CONTRASEÑA CORRECTA");
                System.out.println(
                        "La contraseña coincide con el hash BCrypt."
                );

            } else {

                System.out.println("CONTRASEÑA INCORRECTA");
                System.out.println(
                        "La contraseña no coincide con el hash BCrypt."
                );
            }

            System.out.println("==========================================");

        } catch (IllegalArgumentException e) {

            System.err.println(
                    "No fue posible verificar el hash BCrypt."
            );

        } finally {

            // 7. LIMPIAR ARREGLOS DE MEMORIA

            if (password != null) {
                Arrays.fill(password, '\0');
            }

            if (passwordBytes != null) {
                Arrays.fill(passwordBytes, (byte) 0);
            }
        }
    }
}