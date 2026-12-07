
package server;

import bombastic.networking.Message;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Server server;

    private ObjectInputStream input;
    private ObjectOutputStream output;

    private String username;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();

            input = new ObjectInputStream(socket.getInputStream());

            Object object = input.readObject();

            if (!(object instanceof Message)) {
                return;
            }

            Message loginMessage = (Message) object;

            if (loginMessage.getType() != Message.Type.LOGIN) {
                return;
            }

            if (!server.login(this, loginMessage.getUsername())) {
                sendMessage(new Message(
                    Message.Type.LOGIN_FAILED,
                    loginMessage.getUsername(),
                    "Invalid or already used username"
                ));

                return;
            }

            while (true) {
                object = input.readObject();

                if (!(object instanceof Message)) {
                    break;
                }

                Message message = (Message) object;

                if (message.getType() == Message.Type.CHAT) {
                    if (message.getText() != null &&
                        !message.getText().isBlank()) {

                        server.broadcast(new Message(
                            Message.Type.CHAT,
                            username,
                            message.getText()
                        ));
                    }
                } else if (message.getType() == Message.Type.DISCONNECT) {
                    break;
                }
            }

        } catch (IOException | ClassNotFoundException exception) {
            System.out.println("Connection closed: " + username);

        } finally {
            server.disconnect(this);
            closeConnection();
        }
    }

    public synchronized void sendMessage(Message message) {
        try {
            output.writeObject(message);
            output.flush();

        } catch (IOException exception) {
            closeConnection();
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    private void closeConnection() {
        try {
            socket.close();

        } catch (IOException exception) {
            System.out.println("Error closing connection");
        }
    }
}
