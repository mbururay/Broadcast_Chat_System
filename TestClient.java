import java.io.*;
import java.net.*;

public class TestClient {
    static String name = "locahost";
    static int portNo = 1234;

    public static void main(String[] args) {
        try {
            Socket client = new Socket(name, portNo);
            BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            PrintWriter out = new PrintWriter(client.getOutputStream(), true);

            System.out.print("Connected to server. What is your username? : ");
            String username = stdIn.readLine();
            out.println(username);

            // Listen to server messages in background
            new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println(serverMessage);
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }
            }).start();

            // Send user messages
            System.out.println("What is your broadcast message?");
            String userInput;
            while ((userInput = stdIn.readLine()) != null) {
                out.println(userInput);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
