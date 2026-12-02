package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClienteClavesTCP {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 5100;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             Scanner teclado = new Scanner(System.in)) {
            System.out.println("Conectado al servicio de contraseñas.");
            boolean continuar = true;
            while (continuar) {
                System.out.println();
                System.out.println("1. Evaluar contraseña");
                System.out.println("2. Generar contraseña");
                System.out.println("3. Salir");
                System.out.print("Elige una opción: ");
                String opcion = teclado.nextLine().trim();
                switch (opcion) {
                    case "1":
                        System.out.print("Introduce la contraseña a evaluar: ");
                        String clave = teclado.nextLine();
                        salida.println("EVALUAR " + clave);
                        System.out.println("Fortaleza: " + entrada.readLine());
                        break;
                    case "2":
                        System.out.print("Introduce la longitud (8-32): ");
                        String longitud = teclado.nextLine().trim();
                        salida.println("GENERAR " + longitud);
                        String respuesta = entrada.readLine();
                        if ("ERROR_PARAMETRO".equals(respuesta)) {
                            System.out.println("Error: la longitud debe ser un número entre 8 y 32.");
                        } else {
                            System.out.println("Respuesta: " + respuesta);
                        }
                        break;
                    case "3":
                        salida.println("FIN");
                        System.out.println("Servidor: " + entrada.readLine());
                        continuar = false;
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            }
        } catch (IOException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
