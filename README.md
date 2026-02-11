# Distributed Systems CA – Option B: Client–Server Student Information System

This project implements a **Client–Server Student Information System** in Java using **TCP sockets** and **multithreading**. It satisfies the assignment requirements for Option B and is written so that a beginner can follow and run it on their local computer.

---

## 1. What This System Does

- **Server**: Runs on your machine and stores student records in memory. It waits for clients to connect and handles their requests.
- **Client**: You run the client in a separate terminal (or on another machine). It connects to the server and lets you:
  - **ADD** a student (e.g. `ADD 2023 CS Israel`)
  - **GET** a student by ID (e.g. `GET 2023`)
  - **LIST** all students
  - **QUIT** to disconnect

All requests and responses are **logged** in both server and client terminals so you can see the communication clearly.

---

## 2. Prerequisites

- **Java Development Kit (JDK) 8 or later**  
  - Check: open a terminal and run `java -version` and `javac -version`.  
  - If not installed: download from [Adoptium](https://adoptium.net/) or Oracle.

- **Two terminals** (or two command prompts): one for the server, one for the client.

---

## 3. Project Structure

```
java_ca/
├── README.md                 (this file – setup and run instructions)
├── REPORT.md                 (short report template for your submission)
└── src/
    ├── StudentRecord.java    (data class: student id, department, name)
    ├── Protocol.java         (message format: ADD, GET, LIST, QUIT, responses)
    ├── StudentStore.java     (thread-safe in-memory storage)
    ├── StudentServer.java    (main server – run this first)
    ├── ClientHandler.java    (handles one client in a thread)
    └── StudentClient.java    (client – run this in another terminal)
```

---

## 4. How to Set Up and Run on Your Computer

### Step 1: Open a terminal in the project folder

- Go to the folder that contains `java_ca` (e.g. `Desktop\java_ca`).
- Open a terminal/command prompt in that folder (e.g. right‑click → “Open in Terminal”, or `cd` to that path).

### Step 2: Compile all Java files

From the **project root** (the `java_ca` folder), run:

**Windows (Command Prompt or PowerShell):**
```bash
javac -d out src\*.java
```

**Windows (PowerShell) or Linux/Mac:**
```bash
javac -d out src/*.java
```

- This compiles every `.java` file in `src/` and puts the `.class` files in an `out` folder.  
- If you see no output, compilation succeeded.  
- If `javac` is not recognized, install the JDK and add its `bin` folder to your PATH (see Troubleshooting below).

**Alternative (compile inside `src`):**
```bash
cd src
javac *.java
cd ..
```
Then run the server and client from inside `src` (e.g. `java StudentServer`, `java StudentClient`).

### Step 3: Start the server

In the **first** terminal, run:

```bash
java -cp out StudentServer
```

Or, if you compiled inside `src`:

```bash
cd src
java StudentServer
```

- Default port is **4444**.  
- You should see something like:  
  `Student Information Server starting on port 4444 ...`  
  `Waiting for clients. Use ADD, GET, LIST, QUIT from client.`  
- Leave this terminal open; the server must keep running.

**Optional – use a different port:**

```bash
java -cp out StudentServer 5555
```

### Step 4: Start the client

Open a **second** terminal, go to the same project folder, and run:

```bash
java -cp out StudentClient
```

Or from `src`:

```bash
cd src
java StudentClient
```

- Default: connects to **localhost** on port **4444**.  
- You should see: `Connecting to server at localhost:4444 ...` and then `Connected. Commands: ...` and a prompt `Enter command>`.

### Step 5: Try the commands

Type one of these and press Enter:

| Command | Example | Meaning |
|--------|---------|--------|
| ADD    | `ADD 2023 CS Lionel` | Add student with id 2023, department CS, name Lionel |
| GET    | `GET 2023`           | Get details of student with id 2023 |
| LIST   | `LIST`               | List all students |
| QUIT   | `QUIT`               | Disconnect and exit client |

**Example session:**

```
Enter command> ADD 2023 CS Lionel
Success: student added.

Enter command> ADD 2024 EE Mary
Success: student added.

Enter command> GET 2023
Student: 2023 | CS | Lionel

Enter command> LIST
--- Students ---
  2023 | CS | Lionel
  2024 | EE | Mary
--- End list ---

Enter command> QUIT
```

- In the **server** terminal you will see logs for each request and response.  
- In the **client** terminal you will see logs for each request sent and response received.

---

## 5. Ports Used

- **Default port: 4444** (TCP).  
- You can change it by running:  
  `java -cp out StudentServer <port>`  
  and then:  
  `java -cp out StudentClient localhost <port>`

---

## 6. Running Server and Client on Different Machines

- On the **server machine**: run `StudentServer` as above. Find this machine’s IP (e.g. `ipconfig` on Windows, `ifconfig` on Linux/Mac).  
- On the **client machine**: run  
  `java -cp out StudentClient <server_ip> 4444`  
  (replace `<server_ip>` with the server’s IP).  
- Ensure any firewall allows TCP traffic on port 4444.

---

## 7. Technologies Used

- **Java** (no external libraries; only standard JDK).
- **TCP sockets**: `ServerSocket` and `Socket` for communication.
- **Multithreading**: `ExecutorService` and a thread pool so the server can handle many clients at once; each client is served by a `ClientHandler` in a separate thread.
- **Thread-safe storage**: `ConcurrentHashMap` in `StudentStore` so multiple client threads can add/get/list safely.

---

## 8. Troubleshooting

| Problem | What to do |
|--------|------------|
| `javac` or `java` not found | Install JDK and add it to your PATH. |
| “Address already in use” | Another process is using the port. Stop it or use a different port, e.g. `java -cp out StudentServer 5555`. |
| Client “Could not connect” | Start the server first and leave it running; check host/port and firewall. |
| Compilation errors | Run `javac -d out src/*.java` from the `java_ca` folder and fix any reported file/line. |

---

## 9. Deliverables Checklist

- **Source code**: All `.java` files in `src/`, with comments.  
- **Report**: Use `REPORT.md` (or export to PDF) and include paradigm, architecture, communication flow, and challenges.  
- **Execution instructions**: This README explains how to set up and run the system locally.  
- **Screenshots**: Add terminal screenshots of server and client interaction to your report.

---

## 10. Quick Reference – Commands

**Compile (from project root):**

```bash
javac -d out src/*.java
```

**Run server (default port 4444):**

```bash
java -cp out StudentServer
```

**Run client (default localhost:4444):**

```bash
java -cp out StudentClient
```

**Client commands:** `ADD <id> <department> <name>` | `GET <id>` | `LIST` | `QUIT`
