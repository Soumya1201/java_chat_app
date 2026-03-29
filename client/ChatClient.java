package client;

import java.io.*;
import java.net.*;

public class ChatClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ChatUI ui;

    public ChatClient(ChatUI ui) {
        this.ui = ui;

        try {
            // socket = new Socket("localhost", 5000);
            private static final int PORT = 
            System.getenv("PORT") != null 
            ? Integer.parseInt(System.getenv("PORT")) 
            : 5000;

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            new Thread(this::listen).start();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String message) {
        out.println("TEXT:" + message);
    }

    public void sendImage(String base64) {
        out.println("IMG:" + base64);
    }

    public void sendFile(String fileName, String base64) {
        out.println("FILE:" + fileName + ":" + base64);
    }

    private void listen() {
        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                ui.handleIncoming(msg);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

// find . -name "*.class" -delete
// javac server/ChatServer.java client/*.java