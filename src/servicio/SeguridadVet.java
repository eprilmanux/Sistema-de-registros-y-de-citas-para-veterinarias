/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import modelo.ExcepcionPrivacidadVet;

/**
 *
 * @author ADMIN
 */
public class SeguridadVet {
    private static final String SAL = "VET_UNIDAS_LEY29733_2026";
    
    public void validarCorreo(String correo) throws ExcepcionPrivacidadVet {
        if (correo == null || !correo.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ExcepcionPrivacidadVet("Ingrese un correo electrónico válido.");
        }
    }
    public String enmascararDni(String dniPlano) throws ExcepcionPrivacidadVet {
        if (dniPlano == null || !dniPlano.matches("\\d{8}")) {
            throw new ExcepcionPrivacidadVet("El DNI debe tener exactamente 8 dígitos.");
        }
        return "****" + dniPlano.substring(4);
    }
    public String enmascararTelefono(String telPlano) throws ExcepcionPrivacidadVet {
        if (telPlano == null || !telPlano.matches("\\d{7,12}")) {
            throw new ExcepcionPrivacidadVet("El teléfono debe tener entre 7 y 12 dígitos.");
        }
        int n = telPlano.length();
        return "*".repeat(n - 3) + telPlano.substring(n - 3);
    }

    public String generarHash(String textoPlano) throws ExcepcionPrivacidadVet {
        if (textoPlano == null || textoPlano.isBlank()) {
            throw new ExcepcionPrivacidadVet("El campo protegido no puede estar vacío.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digerido = md.digest((SAL + textoPlano).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digerido) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new ExcepcionPrivacidadVet("Error SHA-256: " + ex.getMessage());
        }
    }
}
