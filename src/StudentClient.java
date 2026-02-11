/**
 * StudentClient.java
 * ---------------------------------------------------------------------------
 * Client process. Connects to the Student Information Server and sends
 * commands: ADD, GET, LIST, QUIT. Logs every request sent and response
 * received, and prints results to the user.
 * ---------------------------------------------------------------------------
 * Run: java StudentClient [host [port]]
 * Default: localhost 4444
 * ---------------------------------------------------------------------------
 * Distributed Systems CA - Option B: Client-Server Student Information System
 */

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class StudentClient {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 4444;

    private final String host;
    private final int port;

    public StudentClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Run interactive loop: read command from user, send to server, print response.
     */
    public void runInteractive() {
        log("Connecting to server at " + host + ":" + port + " ...");

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            log("Connected. Commands: ADD <id> <department> <name> | GET <id> | LIST | QUIT");
            System.out.println();

            while (true) {
                System.out.print("Enter command> ");
                if (!scanner.hasNextLine()) break;
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                // Log request we are about to send
                log("REQUEST sent: " + line);
                out.println(line);

                // QUIT: exit after sending
                if (line.toUpperCase().startsWith(Protocol.CMD_QUIT)) {
                    log("Quit requested. Closing connection.");
                    break;
                }

                // Read first response line
                String response = in.readLine();
                if (response == null) {
                    log("Server closed connection.");
                    break;
                }
                log("RESPONSE received: " + response);

                // Handle LIST: read RECORD lines until LIST_END
                if (response.equals(Protocol.LIST_START)) {
                    System.out.println("--- Students ---");
                    while (true) {
                        String rec = in.readLine();
                        if (rec == null || rec.equals(Protocol.LIST_END)) break;
                        if (rec.startsWith(Protocol.PREFIX_RECORD)) {
                            String data = rec.substring(Protocol.PREFIX_RECORD.length());
                            System.out.println("  " + data);
                        }
                    }
                    System.out.println("--- End list ---");
                } else {
                    // Single-line response: show to user
                    printResponse(response);
                }
                System.out.println();
            }

        } catch (IOException e) {
            log("Error: " + e.getMessage());
            System.err.println("Could not connect to server. Is it running on " + host + ":" + port + "?");
        }
    }

    /** Print user-friendly message for ADD/GET/INVALID etc. */
    private void printResponse(String response) {
        if (response.equals(Protocol.RESP_OK)) {
            System.out.println("Success: student added.");
        } else if (response.startsWith(Protocol.RESP_ERROR)) {
            System.out.println("Error: " + response.substring(Protocol.RESP_ERROR.length()).trim());
        } else if (response.equals(Protocol.RESP_NOT_FOUND)) {
            System.out.println("Student not found.");
        } else if (response.startsWith(Protocol.PREFIX_RECORD)) {
            String data = response.substring(Protocol.PREFIX_RECORD.length());
            System.out.println("Student: " + data);
        } else if (response.startsWith(Protocol.RESP_INVALID)) {
            System.out.println("Invalid: " + response.substring(Protocol.RESP_INVALID.length()).trim());
        } else {
            System.out.println(response);
        }
    }

    private static void log(String msg) {
        String time = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_TIME);
        System.out.println("[CLIENT " + time + "] " + msg);
    }

    public static void main(String[] args) {
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;
        if (args.length >= 1) host = args[0];
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port. Using " + DEFAULT_PORT);
            }
        }

        StudentClient client = new StudentClient(host, port);
        client.runInteractive();
    }
}
