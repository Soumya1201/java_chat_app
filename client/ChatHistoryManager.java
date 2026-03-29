package client;

import java.io.*;

public class ChatHistoryManager {

    private static final String FILE_NAME = "chat_history.txt";

    public static void save(String message) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true)) {
            fw.write(message + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}