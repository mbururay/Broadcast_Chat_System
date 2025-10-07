import java.io.*;
import java.net.*;
import java.util.*;

public class ServerClass {
    static int port = 1234;
    static Map<String,Socket> clientMap = new HashMap<>();


    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started. Waiting for a client...");

            //Runs the server indefinetly in order to consistently accept clientss
            while(true){
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected.");
                new Thread(new ThreadRunner(clientSocket)).start();
            }



        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Thread class used to connect clients concurrently
    static class ThreadRunner implements Runnable{
        Socket clientSocket;
        public ThreadRunner(Socket clientSocket){
            this.clientSocket = clientSocket;
        }


        void printer(){
            try{
                BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter output = new PrintWriter(clientSocket.getOutputStream(), true);
                String clientName = input.readLine(); // Read client's name as first line
                System.out.println("Client connected: " + clientName);

                //Adds new users to the given hashmap
                synchronized (clientMap) {
                    if (clientMap.containsKey(clientName)) {
                        //Checks for existing usernames and rejects if there is an already matching username in the map
                        output.println("Username already taken. Connection closing.");
                        clientSocket.close();
                        return;
                    } else {
                        clientMap.put(clientName, clientSocket);
                    }
                }

                System.out.println("Client connected: " + clientName);


                //Broadcast of the messages using IO streams
                String line;
                while ((line = input.readLine()) != null) {
                    System.out.println("Received from client: " + line);

                    System.out.println("The for loop is running");
                    for(String key : clientMap.keySet()){
                        System.out.println("The for loop is running and sending it to " + key);
                        PrintWriter broadcast = new PrintWriter(clientMap.get(key).getOutputStream(),true);
                        broadcast.println(clientName + " has broadcast the message : " + line);

                    }
                }




            }catch(Exception e){
                e.printStackTrace();
            }

        }

        public void run() {
            printer();
        }
    }
}
