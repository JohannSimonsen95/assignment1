
package server;

import bombastic.networking.Message;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {

    private final ArrayList<ClientHandler> clients = new ArrayList<>();

    public void start(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Server started on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();

                ClientHandler client = new ClientHandler(socket, this);

                Thread thread = new Thread(client);
                thread.start();
            }

        } catch (IOException exception) {
            System.out.println("Server error: " + exception.getMessage());
        }
    }

    public synchronized boolean login(ClientHandler client, String username) {

        if (username == null || username.isBlank()) {
            return false;
        }

        for (ClientHandler connectedClient : clients) {
            if (connectedClient.getUsername().equals(username)) {
                return false;
            }
        }

        client.setUsername(username);

        client.sendMessage(new Message(
            Message.Type.LOGIN_SUCCESS,
            username,
            "Login successful"
        ));

        clients.add(client);

        broadcastUsers();

        broadcast(new Message(
            Message.Type.CHAT,
            "Server",
            username + " has joined the chat."
        ));

        System.out.println(username + " connected");

        return true;
    }

    public synchronized void disconnect(ClientHandler client) {
        if (clients.remove(client)) {
            System.out.println(client.getUsername() + " disconnected");

            broadcastUsers();
            broadcast(new Message(
                Message.Type.CHAT,
                "Server",
                client.getUsername() + " has left the chat."
            ));

        }
    }

    public synchronized void broadcast(Message message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    private synchronized void broadcastUsers() {
        ArrayList<String> users = new ArrayList<>();

        for (ClientHandler client : clients) {
            users.add(client.getUsername());
        }

        broadcast(new Message(users));
    }
}
