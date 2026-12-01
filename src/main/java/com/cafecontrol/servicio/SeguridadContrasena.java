
package com.cafecontrol.servicio;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SeguridadContrasena {

    private static final int ITERACIONES = 210000;
    private static final int LONGITUD_HASH = 256;

    public static String generarSalt() {

        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        try {
            return convertirAHexadecimal(salt);
        } finally {
            Arrays.fill(salt, (byte) 0);
        }
    }

    public static String generarHash(String contrasena, String salt) {

        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException(
                    "La contraseña no puede estar vacía."
            );
        }

        if (salt == null || salt.isBlank()) {
            throw new IllegalArgumentException(
                    "La sal de seguridad no es válida."
            );
        }

        byte[] saltBytes = convertirDesdeHexadecimal(salt);

        PBEKeySpec especificacion = new PBEKeySpec(
                contrasena.toCharArray(),
                saltBytes,
                ITERACIONES,
                LONGITUD_HASH
        );

        try {
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256"
            );

            byte[] hash = fabrica.generateSecret(especificacion).getEncoded();

            return convertirAHexadecimal(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "No se pudo proteger la contraseña.", e
            );

        } finally {
            especificacion.clearPassword();
            Arrays.fill(saltBytes, (byte) 0);
        }
    }

    public static boolean verificarContrasena(
            String contrasena,
            String salt,
            String hashGuardado) {

        if (contrasena == null || contrasena.isEmpty()
                || salt == null || salt.isBlank()
                || hashGuardado == null || hashGuardado.isBlank()) {
            return false;
        }

        try {
            String hashCalculado = generarHash(contrasena, salt);

            return MessageDigest.isEqual(
                    convertirDesdeHexadecimal(hashCalculado),
                    convertirDesdeHexadecimal(hashGuardado)
            );

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String convertirAHexadecimal(byte[] datos) {

        StringBuilder resultado = new StringBuilder();

        for (byte dato : datos) {
            resultado.append(String.format("%02x", dato & 0xff));
        }

        return resultado.toString();
    }

    private static byte[] convertirDesdeHexadecimal(String hexadecimal) {

        if (hexadecimal == null || hexadecimal.isEmpty()
                || hexadecimal.length() % 2 != 0) {
            throw new IllegalArgumentException(
                    "El formato hexadecimal no es válido."
            );
        }

        byte[] resultado = new byte[hexadecimal.length() / 2];

        for (int i = 0; i < resultado.length; i++) {

            int posicion = i * 2;

            resultado[i] = (byte) Integer.parseInt(
                    hexadecimal.substring(posicion, posicion + 2), 16
            );
        }

        return resultado;
    }
}
