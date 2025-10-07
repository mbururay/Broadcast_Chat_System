import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


public class ClientClass extends JFrame {
    JFrame mainFrame;
    JPanel mainPanel;
    JScrollPane chatScrollPane;
    JTextArea chatArea = new JTextArea();
    JTextField inputField;
    JPanel sendPanel,connectPanel;
    JTextField serverText,portText;
    JLabel serverLabel,portLabel;
    JButton connectButton,sendButton;
    static int portNo;
    static String serverName;
    Socket client;
    PrintWriter out;
    BufferedReader in;




    public ClientClass(){

        //Server section setting
        serverLabel = new JLabel("Server");
        serverText = new JTextField(15);
        serverText.setText("localhost");

        //Port section settings
        portLabel = new JLabel("Port");
        portText = new JTextField(15);
        portText.setText("1234");

        //Connect button settings
        connectButton = new JButton("Connect");
        connectButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    connectMethod();
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });

        //Connect panel settings
        connectPanel = new JPanel(new FlowLayout());
        connectPanel.add(serverLabel);
        connectPanel.add(serverText);
        connectPanel.add(portLabel);
        connectPanel.add(portText);
        connectPanel.add(connectButton);


        //Test section settings
        inputField = new JTextField(50);

        sendButton = new JButton("Send");
        sendButton.addActionListener(e -> {
            String message = inputField.getText();
            if (!message.isEmpty()) {
                out.println(message);
                inputField.setText("");
            }
        });

        sendPanel = new JPanel();
        inputField.setSize(550,50);
        sendPanel.add(inputField,BorderLayout.WEST);
        sendPanel.add(sendButton);




        //Chat area settings
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatScrollPane = new JScrollPane(chatArea);



        //Main Panel settings
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.add(chatArea);
        mainPanel.add(sendPanel);
        mainPanel.add(connectPanel);


        //Frame settings
        mainFrame = new JFrame("Chat bot");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(700, 600);
        mainFrame.add(mainPanel);
        mainFrame.setVisible(true);
    }

    void connectMethod() throws IOException {
        serverName = serverText.getText();
        portNo = Integer.parseInt(portText.getText());

        //Connection to servers together with intitalisation of input and output streams
        try {
            client = new Socket(serverName, portNo);
            in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            out = new PrintWriter(client.getOutputStream(), true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Could not connect to server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }


        //Option pane used to provide a username for clients
        boolean userNameGood = false;
        String username = "";
        while(!userNameGood){
            // Get username from inputField
            username = JOptionPane.showInputDialog(
                    null,
                    "Enter your username:",
                    "Username Required",
                    JOptionPane.PLAIN_MESSAGE
            );
            if (username == null || username.trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "Username cannot be empty. Exiting...",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE
                );

            }else{
                userNameGood = true;
            }

        }

        out.println(username);
        chatArea.append("Connected to server as: " + username + "\n");
        inputField.setText("");

        // Start receiving messages using threads to allow concurrent listening
        new Thread(() -> {
            try {
                String serverMessage;
                while ((serverMessage = in.readLine()) != null) {
                    chatArea.append(serverMessage + "\n");
                }
            } catch (IOException e) {
                chatArea.append("Connection lost.\n");
            }
        }).start();
    }
        public static void main(String[] args){
            ClientClass client = new ClientClass();

        }

    }


