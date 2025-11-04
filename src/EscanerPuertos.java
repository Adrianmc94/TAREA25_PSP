import java.net.Socket;
import java.net.InetAddress;
import java.io.IOException;
import java.util.Scanner;
import java.util.Arrays;
import java.util.List;

public class EscanerPuertos {

    private static final List<Integer> PUERTOS_FAMOSOS = Arrays.asList(21, 22, 80, 443);
    private static final int TIMEOUT_MS = 1000;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String entradaHost;

        while (true) {
            System.out.println("--------------------------------------");
            System.out.print("'salir' para terminar: ");
            entradaHost = scanner.nextLine().trim(); // Usa .trim() para limpiar espacios

            if (entradaHost.equalsIgnoreCase("salir")) {
                System.out.println("Saliendo...");
                break;
            }

            String hostIp = obtenerDireccionIP(entradaHost);
            if (hostIp == null) continue; // Si falla la resolución, vuelve al inicio.

            System.out.print("Escanear Puertos Famosos (F) o Puerto Único (U)? [F/U]: ");
            String opcion = scanner.nextLine().trim();

            if (opcion.equalsIgnoreCase("U")) {
                escanearPuertoUnico(scanner, hostIp);
            } else if (opcion.equalsIgnoreCase("F")) {
                escanearPuertosFamosos(hostIp);
            } else {
                System.err.println("Opción no válida.");
            }
        }
        scanner.close();
    }

    /** Resuelve el nombre de host a IP usando la clase InetAddress. */
    private static String obtenerDireccionIP(String host) {
        try {
            return InetAddress.getByName(host).getHostAddress();
        } catch (IOException e) {
            System.err.println("ERROR: Host no resuelto.");
            return null;
        }
    }

    /** Intenta establecer una conexión TCP y devuelve true si tiene éxito. */
    private static boolean escanearPuerto(String hostIp, int puerto) {
        try (Socket socket = new Socket()) {
            // Se usa connect() con un tiempo límite (TIMEOUT_MS) para establecer la conexión TCP.
            // Si la conexión se establece antes del timeout, el puerto está abierto.
            socket.connect(new java.net.InetSocketAddress(hostIp, puerto), TIMEOUT_MS);
            return true;
        } catch (IOException e) {
            // Si hay excepción (ej. Connection refused o Timeout), el puerto está cerrado/inaccesible.
            return false;
        }
    }

    private static void escanearPuertosFamosos(String hostIp) {
        System.out.printf("Escaneando %s...%n", hostIp);
        for (int puerto : PUERTOS_FAMOSOS) {
            if (escanearPuerto(hostIp, puerto)) {
                System.out.printf("  [ABIERTO] Puerto %d (%s)\n", puerto, obtenerServicio(puerto));
            } else {
                System.out.printf("  [CERRADO] Puerto %d (%s)\n", puerto, obtenerServicio(puerto));
            }
        }
    }

    /** Escanea un puerto único introducido por el usuario. */
    private static void escanearPuertoUnico(Scanner scanner, String hostIp) {
        System.out.print("Puerto: ");
        try {
            int puerto = Integer.parseInt(scanner.nextLine().trim());
            if (puerto < 0 || puerto > 65535) {
                System.err.println("ERROR: Puerto no válido.");
                return;
            }

            String resultado = escanearPuerto(hostIp, puerto) ? "ABIERTO" : "CERRADO";
            System.out.printf("Resultado en %d (%s): %s\n", puerto, obtenerServicio(puerto), resultado);

        } catch (NumberFormatException e) {
            System.err.println("ERROR: Debe ser un número de puerto.");
        }
    }

    /** Devuelve el nombre del servicio asociado al puerto. */
    private static String obtenerServicio(int puerto) {
        switch (puerto) {
            case 21: return "FTP";
            case 22: return "SSH";
            case 80: return "HTTP";
            case 443: return "HTTPS";
            default: return "Desconocido";
        }
    }
}