package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

public class ChatUI {

    private JFrame frame;
    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private ChatClient client;
    private String username;

    private final Color DARK_BG = new Color(24, 24, 24);
    private final Color CHAT_BG = new Color(35, 35, 35);
    private final Color MY_MSG = new Color(0, 132, 255);
    private final Color OTHER_MSG = new Color(60, 60, 60);

    public ChatUI() {
        username = JOptionPane.showInputDialog("Enter your name:");

        frame = new JFrame("💬 Chat - " + username);
        frame.setSize(450, 650);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(DARK_BG);

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(CHAT_BG);

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(DARK_BG);

        inputField = new JTextField();
        inputField.setBackground(new Color(50, 50, 50));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton sendBtn = new JButton("➤");
        JButton imgBtn = new JButton("📷");
        JButton fileBtn = new JButton("📎");

        styleButton(sendBtn);
        styleButton(imgBtn);
        styleButton(fileBtn);

        JPanel left = new JPanel();
        left.setBackground(DARK_BG);
        left.add(imgBtn);

        JPanel right = new JPanel();
        right.setBackground(DARK_BG);
        right.add(fileBtn);
        right.add(sendBtn);

        bottom.add(left, BorderLayout.WEST);
        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(right, BorderLayout.EAST);

        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);

        sendBtn.addActionListener(e -> sendText());
        inputField.addActionListener(e -> sendText());
        imgBtn.addActionListener(e -> sendImage());
        fileBtn.addActionListener(e -> sendFile());

        frame.setVisible(true);

        client = new ChatClient(this);
    }

    private void styleButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 70, 70));
        btn.setForeground(Color.WHITE);
    }

    // ================= TEXT =================
    private void sendText() {
        String msg = inputField.getText().trim();
        if (!msg.isEmpty()) {
            String full = username + ": " + msg;
            client.sendMessage(full);
            addTextBubble(full, true);
            ChatHistoryManager.save("TEXT:" + full);
            inputField.setText("");
        }
    }

    // ================= IMAGE =================
    private void sendImage() {
        try {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter(
                    "Images", "png", "jpg", "jpeg", "webp", "avif"
            ));

            if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();

                byte[] bytes = Files.readAllBytes(file.toPath());
                String base64 = Base64.getEncoder().encodeToString(bytes);

                client.sendImage(base64);
                addImageBubble(base64, true);

                ChatHistoryManager.save("IMG:" + base64);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= FILE =================
    private void sendFile() {
        try {
            JFileChooser fc = new JFileChooser();

            if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();

                byte[] bytes = Files.readAllBytes(file.toPath());
                String base64 = Base64.getEncoder().encodeToString(bytes);

                client.sendFile(file.getName(), base64);
                addFileBubble(file.getName(), true);

                ChatHistoryManager.save("FILE:" + file.getName() + ":" + base64);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= RECEIVE =================
    public void handleIncoming(String msg) {
        if (msg.startsWith("TEXT:")) {
            addTextBubble(msg.substring(5), false);
        } else if (msg.startsWith("IMG:")) {
            addImageBubble(msg.substring(4), false);
        } else if (msg.startsWith("FILE:")) {
            String[] parts = msg.split(":", 3);
            addFileBubble(parts[1], false);
        }
        ChatHistoryManager.save(msg);
    }

    // ================= UI =================

    private void addTextBubble(String msg, boolean own) {
        JPanel wrapper = new JPanel(new FlowLayout(own ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setOpaque(false);

        JPanel bubble = createBubble(own);

        JLabel text = new JLabel("<html>" + msg + "</html>");
        text.setForeground(Color.WHITE);

        bubble.add(text);
        bubble.add(createTime());

        wrapper.add(bubble);
        chatPanel.add(wrapper);

        smoothScroll();
    }

    private void addImageBubble(String base64, boolean own) {
        try {
            byte[] img = Base64.getDecoder().decode(base64);
            ImageIcon icon = new ImageIcon(img);

            Image scaled = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
            icon = new ImageIcon(scaled);

            JLabel imgLabel = new JLabel(icon);

            JPanel wrapper = new JPanel(new FlowLayout(own ? FlowLayout.RIGHT : FlowLayout.LEFT));
            wrapper.setOpaque(false);

            JPanel bubble = createBubble(own);
            bubble.add(imgLabel);
            bubble.add(createTime());

            wrapper.add(bubble);
            chatPanel.add(wrapper);

            smoothScroll();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addFileBubble(String name, boolean own) {
        JPanel wrapper = new JPanel(new FlowLayout(own ? FlowLayout.RIGHT : FlowLayout.LEFT));
        wrapper.setOpaque(false);

        JPanel bubble = createBubble(own);

        JLabel fileLabel = new JLabel("📄 " + name);
        fileLabel.setForeground(Color.WHITE);

        bubble.add(fileLabel);
        bubble.add(createTime());

        wrapper.add(bubble);
        chatPanel.add(wrapper);

        smoothScroll();
    }

    private JPanel createBubble(boolean own) {
        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBackground(own ? MY_MSG : OTHER_MSG);
        bubble.setBorder(new EmptyBorder(8, 12, 8, 12));
        return bubble;
    }

    private JLabel createTime() {
        JLabel time = new JLabel(getTime());
        time.setFont(new Font("Arial", Font.PLAIN, 10));
        time.setForeground(Color.LIGHT_GRAY);
        return time;
    }

    private void smoothScroll() {
        chatPanel.revalidate();

        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();

            Timer timer = new Timer(5, null);
            timer.addActionListener(e -> {
                int current = vertical.getValue();
                int max = vertical.getMaximum();

                if (current < max) {
                    vertical.setValue(current + 20);
                } else {
                    timer.stop();
                }
            });
            timer.start();
        });
    }

    private String getTime() {
        return new SimpleDateFormat("HH:mm").format(new Date());
    }

    public static void main(String[] args) {
        new ChatUI();
    }
}