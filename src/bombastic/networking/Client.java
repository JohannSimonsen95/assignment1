
package bombastic.networking;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import javafx.application.Platform;

public class Client {

    private final Socket socket = new Socket();

    private ObjectInputStream input;
    private ObjectOutputStream output;

    private final Consumer<Message> onMessage;
    private final Consumer<String> onError;

    private final ExecutorService sender =
        Executors.newSingleThreadExecutor();

    private volatile boolean connected;
    private volatile boolean cancelled;

    public Client(
        Consumer<Message> onMessage,
        Consumer<String> onError
    ) {
        this.onMessage = onMessage;
        this.onError = onError;
    }

    public void connect(String address, int port, String username) {
        Thread thread = new Thread(() -> {
            try {
                if (cancelled) {
                    return;
                }

                socket.connect(
                    new InetSocketAddress(address, port), 5000
                );

                socket.setSoTimeout(5000);

                output = new ObjectOutputStream(
                    socket.getOutputStream()
                );

                output.flush();

                input = new ObjectInputStream(
                    socket.getInputStream()
                );

                writeMessage(new Message(
                    Message.Type.LOGIN,
                    username,
                    ""
                ));

                Object object = input.readObject();

                if (!(object instanceof Message)) {
                    notifyError("Login failed");
                    return;
                }

                Message response = (Message) object;

                if (response.getType() != Message.Type.LOGIN_SUCCESS) {
                    notifyError("Login failed: " + response.getText());
                    return;
                }

                if (cancelled) {
                    return;
                }

                socket.setSoTimeout(0);

                connected = true;

                notifyMessage(response);

                while (connected && !cancelled) {
                    object = input.readObject();

                    if (object instanceof Message) {
                        notifyMessage((Message) object);
                    }
                }

            } catch (IOException | ClassNotFoundException exception) {
                if (!cancelled) {
                    if (connected) {
                        notifyError("Connection lost");
                    } else {
                        notifyError(
                            "Login failed: " + exception.getMessage()
                        );
                    }
                }

            } finally {
                connected = false;
                closeConnection();
                sender.shutdownNow();
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void sendMessage(String text) {
        if (!connected || cancelled ||
            text == null || text.isBlank() ||
            sender.isShutdown()) {
            return;
        }

        try {
            sender.execute(() -> {
                try {
                    if (connected && !cancelled) {
                        writeMessage(new Message(
                            Message.Type.CHAT,
                            "",
                            text
                        ));
                    }

                } catch (IOException exception) {
                    closeConnection();
                }
            });

        } catch (java.util.concurrent.RejectedExecutionException exception) {
            // Connection has closed.
        }
    }

    private synchronized void writeMessage(Message message)
        throws IOException {

        output.writeObject(message);
        output.flush();
    }

    private void notifyMessage(Message message) {
        Platform.runLater(() -> {
            if (!cancelled) {
                onMessage.accept(message);
            }
        });
    }

    private void notifyError(String error) {
        Platform.runLater(() -> {
            if (!cancelled) {
                onError.accept(error);
            }
        });
    }

    public boolean isConnected() {
        return connected && !cancelled;
    }

    public void disconnect() {
        cancelled = true;
        connected = false;

        closeConnection();
        sender.shutdownNow();
    }

    private void closeConnection() {
        try {
            socket.close();

        } catch (IOException exception) {
            System.out.println("Error closing connection");
        }
    }
}
