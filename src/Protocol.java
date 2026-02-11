/**
 * Protocol.java
 * ---------------------------------------------------------------------------
 * Defines the text-based message format between Client and Server.
 * All messages are single lines (no newlines in the middle of a message).
 * ---------------------------------------------------------------------------
 * Distributed Systems CA - Option B: Client-Server Student Information System
 */

public final class Protocol {

    private Protocol() {}

    // ----- Commands (Client -> Server) -----
    /** ADD <studentId> <department> <name>   e.g. ADD 2023 CS Lionel */
    public static final String CMD_ADD = "ADD";
    /** GET <studentId>                        e.g. GET 2023 */
    public static final String CMD_GET = "GET";
    /** LIST                                   no arguments */
    public static final String CMD_LIST = "LIST";
    /** QUIT                                   client wants to disconnect */
    public static final String CMD_QUIT = "QUIT";

    // ----- Responses (Server -> Client) -----
    /** ADD success */
    public static final String RESP_OK = "OK";
    /** ADD failed (e.g. duplicate id) */
    public static final String RESP_ERROR = "ERROR";
    /** GET found: RECORD <id>|<dept>|<name> */
    public static final String PREFIX_RECORD = "RECORD ";
    /** GET not found */
    public static final String RESP_NOT_FOUND = "NOT_FOUND";
    /** LIST result: one line "LIST_START", then lines "RECORD ...", then "LIST_END" */
    public static final String LIST_START = "LIST_START";
    public static final String LIST_END = "LIST_END";
    /** Invalid command or format */
    public static final String RESP_INVALID = "INVALID";
}
