package server;

import security.AESUtil;

import javax.crypto.SecretKey;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChatServer 
{
    private static final int PORT = 5000;
    private static final String SHARED_KEY = "MySecretAESKey";
    private static final List<ClientHandler> clients = new ArrayList<>();
    
    public static void main(String[] args) 
    {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) 
        {
            System.out.println("Encrypted Chat Server Started...");

            while (true) 
            {
                Socket socket = serverSocket.accept();
                System.out.println("Client connected: " + socket);
                ClientHandler clientThread = new ClientHandler(socket);
                clients.add(clientThread);
                new Thread(clientThread).start();
            }
        } 
        catch (Exception e) 
        {
            e.printStackTrace();
        }
    }

    static class ClientHandler implements Runnable 
    {
        private Socket socket;
        private BufferedReader reader;
        private PrintWriter writer;
        private SecretKey key;

        public ClientHandler(Socket socket) throws Exception 
        {
            this.socket = socket;

            reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            writer = new PrintWriter(socket.getOutputStream(), true);

            key = AESUtil.getKeyFromPassword(SHARED_KEY);
        }

        @Override
        public void run() 
        {
            try 
            {
                String encryptedMessage;

                while ((encryptedMessage = reader.readLine()) != null) 
                {
                    String message = AESUtil.decrypt(encryptedMessage, key);
                    System.out.println("Received: " + message);
                    logMessage(message);
                    broadcast(message);
                }
            } 
            catch (Exception e) 
            {
                System.out.println("Client disconnected.");
            }
        }

        private void broadcast(String message) 
        {
            for (ClientHandler client : clients) 
            {
                try 
                {
                    String encrypted =
                            AESUtil.encrypt(message, key);

                    client.writer.println(encrypted);

                } 
                catch (Exception e) 
                {
                    e.printStackTrace();
                }
            }
        }

        private void logMessage(String message) 
        {
            try (FileWriter fw =
                         new FileWriter("logs/chat.log", true)) 
            {

                fw.write(LocalDateTime.now()
                        + " : " + message + "\n");

            } 
            catch (IOException e) 
            {
                e.printStackTrace();
            }
        }
    }
}