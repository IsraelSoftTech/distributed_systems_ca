/**
 * ClientHandler.java
 * ---------------------------------------------------------------------------
 * Handles one connected client in a separate thread.
 * Reads commands (ADD, GET, LIST, QUIT), updates/queries the shared
 * StudentStore, and sends back responses. Logs every request and response.
 * ---------------------------------------------------------------------------
 * Distributed Systems CA - Option B: Client-Server Student Information System
 */

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final StudentStore store;
    private final int clientNumber;

    public ClientHandler(Socket clientSocket, StudentStore store, int clientNumber) {
        this.clientSocket = clientSocket;
        this.store = store;
        this.clientNumber = clientNumber;
    }

    @Override
    public void run() {
        String clientAddress = clientSocket.getRemoteSocketAddress().toString();
        log("Client #" + clientNumber + " connected from " + clientAddress);

        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Log incoming request
                log("Client #" + clientNumber + " REQUEST received: " + line);

                String response = processCommand(line);
                if (response == null) {
                    // QUIT or connection close
                    break;
                }

                // Send single-line response
                out.println(response);
                log("Client #" + clientNumber + " RESPONSE sent: " + (response.length() > 60 ? response.substring(0, 60) + "..." : response));

                // If command was LIST, send multiple lines (LIST_START, RECORD..., LIST_END)
                if (response.equals(Protocol.LIST_START)) {
                    List<StudentRecord> all = store.listAll();
                    for (StudentRecord r : all) {
                        String recLine = Protocol.PREFIX_RECORD + r.toString();
                        out.println(recLine);
                    }
                    out.println(Protocol.LIST_END);
                    log("Client #" + clientNumber + " LIST sent " + all.size() + " record(s), then LIST_END");
                }
            }
        } catch (IOException e) {
            log("Client #" + clientNumber + " I/O error: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException ignored) {}
            log("Client #" + clientNumber + " disconnected.");
        }
    }

    /**
     * Parse one command line and return the response line to send.
     * For LIST, returns LIST_START (caller sends RECORD lines and LIST_END).
     * Returns null for QUIT (caller should stop the loop).
     */
    private String processCommand(String line) {
        String[] parts = line.split("\\s+", 4);  // at most 4 tokens for ADD id dept name
        if (parts.length == 0) return Protocol.RESP_INVALID;

        String cmd = parts[0].toUpperCase();

        switch (cmd) {
            case Protocol.CMD_QUIT:
                return null;

            case Protocol.CMD_ADD:
                // ADD <studentId> <department> <name>
                if (parts.length < 4) return Protocol.RESP_INVALID + " Usage: ADD <id> <department> <name>";
                String id = parts[1];
                String dept = parts[2];
                String name = parts[3];
                StudentRecord rec = new StudentRecord(id, dept, name);
                boolean added = store.add(rec);
                return added ? Protocol.RESP_OK : Protocol.RESP_ERROR + " Student id already exists: " + id;

            case Protocol.CMD_GET:
                // GET <studentId>
                if (parts.length < 2) return Protocol.RESP_INVALID + " Usage: GET <id>";
                StudentRecord found = store.get(parts[1]);
                if (found == null) return Protocol.RESP_NOT_FOUND;
                return Protocol.PREFIX_RECORD + found.toString();

            case Protocol.CMD_LIST:
                return Protocol.LIST_START;

            default:
                return Protocol.RESP_INVALID + " Unknown command. Use ADD, GET, LIST, or QUIT";
        }
    }

    private static void log(String msg) {
        String time = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_TIME);
        System.out.println("[SERVER " + time + "] " + msg);
    }
}
