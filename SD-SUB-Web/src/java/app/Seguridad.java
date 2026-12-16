package app;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Clase encargada de proteger y verificar contraseñas.
 */
public class Seguridad {

    // Número de iteraciones del algoritmo
    private static final int ITERACIONES = 600000;

    // Generar el hash de una contraseña
    public static String generarHash(String contrasena)
            throws GeneralSecurityException {

        // Generar una sal aleatoria de 16 bytes
        SecureRandom random = new SecureRandom();

        byte[] sal = new byte[16];

        random.nextBytes(sal);

        // Obtener el hash de la contraseña
        byte[] hash = calcularHash(contrasena, sal);

        // Convertir los resultados a texto para almacenarlos en MySQL
        String salTexto = Base64.getEncoder().encodeToString(sal);
        String hashTexto = Base64.getEncoder().encodeToString(hash);

        return salTexto + ":" + hashTexto;
    }

    // Calcular el hash mediante PBKDF2
    private static byte[] calcularHash(String contrasena, byte[] sal)
            throws GeneralSecurityException {

        PBEKeySpec datos = new PBEKeySpec(
                contrasena.toCharArray(), sal, ITERACIONES, 256);

        try {

            SecretKeyFactory algoritmo =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return algoritmo.generateSecret(datos).getEncoded();

        } finally {

            datos.clearPassword();
        }
    }

    // Verificar una contraseña durante el inicio de sesión
    public static boolean verificar(String contrasena, String almacenada)
            throws GeneralSecurityException {

        String[] partes = almacenada.split(":");

        if (partes.length != 2) {
            return false;
        }

        try {

            // Recuperar la sal y el hash almacenados
            byte[] sal = Base64.getDecoder().decode(partes[0]);

            byte[] hashOriginal =
                    Base64.getDecoder().decode(partes[1]);

            // Calcular el hash de la contraseña ingresada
            byte[] hashIngresado = calcularHash(contrasena, sal);

            // Comparar ambos resultados
            return MessageDigest.isEqual(hashOriginal, hashIngresado);

        } catch (IllegalArgumentException ex) {

            return false;
        }
    }
}