package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.SecureRandom;

public class ServidorClavesTCP {

    private static final int PUERTO = 5100;
    private static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    public static void main(String[] args) {
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("ServidorClavesTCP escuchando en el puerto " + PUERTO + "...");
            while (true) {
                try (Socket cliente = servidor.accept()) {
                    System.out.println("Cliente conectado desde " + cliente.getInetAddress().getHostAddress());
                    atender(cliente);
                    System.out.println("Cliente desconectado");
                } catch (IOException e) {
                    System.out.println("Error con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("No se pudo iniciar el servidor: " + e.getMessage());
        }
    }

    private static void atender(Socket cliente) throws IOException {
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
             PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {
            String linea;
            while ((linea = entrada.readLine()) != null) {
                if (linea.trim().equalsIgnoreCase("FIN")) {
                    salida.println("ADIOS");
                    return;
                }
                salida.println(procesar(linea));
            }
        }
    }

    private static String procesar(String linea) {
        String texto = linea.stripLeading();
        int espacio = texto.indexOf(' ');
        String comando = (espacio == -1 ? texto : texto.substring(0, espacio)).toUpperCase();
        String parametro = espacio == -1 ? "" : texto.substring(espacio + 1);
        switch (comando) {
            case "EVALUAR":
                return evaluar(parametro);
            case "GENERAR":
                return generar(parametro.trim());
            default:
                return "ERROR_COMANDO";
        }
    }

    private static String evaluar(String clave) {
        boolean mayuscula = false;
        boolean minuscula = false;
        boolean digito = false;
        for (char c : clave.toCharArray()) {
            if (Character.isUpperCase(c)) {
                mayuscula = true;
            } else if (Character.isLowerCase(c)) {
                minuscula = true;
            } else if (Character.isDigit(c)) {
                digito = true;
            }
        }
        if (clave.length() >= 8 && mayuscula && minuscula && digito) {
            return "FUERTE";
        }
        if (clave.length() >= 6) {
            return "MEDIA";
        }
        return "DEBIL";
    }

    private static String generar(String parametro) {
        int longitud;
        try {
            longitud = Integer.parseInt(parametro);
        } catch (NumberFormatException e) {
            return "ERROR_PARAMETRO";
        }
        if (longitud < 8 || longitud > 32) {
            return "ERROR_PARAMETRO";
        }
        StringBuilder clave = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            clave.append(CARACTERES.charAt(ALEATORIO.nextInt(CARACTERES.length())));
        }
        return clave.toString();
    }
}
