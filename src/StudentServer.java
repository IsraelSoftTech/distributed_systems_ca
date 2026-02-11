/**
 * StudentServer.java
 * ---------------------------------------------------------------------------
 * Main server process. Listens on a TCP port and accepts multiple clients.
 * Each client is handled in a separate thread (ClientHandler) so that
 * many clients can be served at the same time.
 * ---------------------------------------------------------------------------
 * Run: java StudentServer [port]
 * Default port: 4444
 * ---------------------------------------------------------------------------
 * Distributed Systems CA - Option B: Client-Server Student Information System
 */

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudentServer {

    private static final int DEFAULT_PORT = 4444;
    private final int port;
    private final StudentStore store = new StudentStore();
    private final ExecutorService threadPool = Executors.newCachedThreadPool();
    private volatile boolean running = true;
    private int clientCount = 0;

    public StudentServer(int port) {
        this.port = port;
    }

    public void start() {
        log("Student Information Server starting on port " + port + " ...");
        log("Waiting for clients. Use ADD, GET, LIST, QUIT from client.");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (running) {
                Socket clientSocket = serverSocket.accept();
                clientCount++;
                int currentClient = clientCount;
                log("New connection accepted. Assigning Client #" + currentClient);

                // Handle this client in a new thread (multithreading - bonus)
                ClientHandler handler = new ClientHandler(clientSocket, store, currentClient);
                threadPool.execute(handler);
            }
        } catch (IOException e) {
            if (running) {
                log("Server error: " + e.getMessage());
            }
        } finally {
            threadPool.shutdown();
            log("Server stopped.");
        }
    }

    public void stop() {
        running = false;
    }

    private static void log(String msg) {
        String time = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        System.out.println("[SERVER " + time + "] " + msg);
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port. Using default: " + DEFAULT_PORT);
            }
        }
        StudentServer server = new StudentServer(port);
        server.start();
    }
}
