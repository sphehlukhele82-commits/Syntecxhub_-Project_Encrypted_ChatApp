package client;

import security.AESUtil;

import javax.crypto.SecretKey;
import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    private static final String SHARED_KEY = "MySecretAESKey";

    public static void main(String[] args) 
    {

        try 
        {

            Socket socket = new Socket(HOST, PORT);

            System.out.println("Connected to Server");

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()));

            PrintWriter writer =
                    new PrintWriter(
                            socket.getOutputStream(), true);

            SecretKey key =
                    AESUtil.getKeyFromPassword(SHARED_KEY);

            Scanner scanner = new Scanner(System.in);

            Thread receiveThread = new Thread(() -> 
            {

                try 
                {
                    String encryptedMessage;

                    while ((encryptedMessage = reader.readLine()) != null) 
                    {

                        String message =
                            AESUtil.decrypt(encryptedMessage, key);

                        System.out.println(message);
                    }

                } catch (Exception e) 
                {
                    System.out.println("Disconnected from server.");
                }
            });

            receiveThread.start();

            while (true) 
            {

                String message = scanner.nextLine();

                String encrypted =
                        AESUtil.encrypt(message, key);

                writer.println(encrypted);
            }

        } 
        catch (Exception e) 
        {
            e.printStackTrace();
        }
    }
}