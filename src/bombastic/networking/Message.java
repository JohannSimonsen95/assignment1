
package bombastic.networking;

import java.io.Serializable;
import java.util.ArrayList;

public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Type {
        LOGIN,
        LOGIN_SUCCESS,
        LOGIN_FAILED,
        CHAT,
        USER_LIST,
        DISCONNECT
    }

    private final Type type;
    private final String username;
    private final String text;
    private final ArrayList<String> users;

    public Message(Type type, String username, String text) {
        this.type = type;
        this.username = username;
        this.text = text;
        this.users = new ArrayList<>();
    }

    public Message(ArrayList<String> users) {
        this.type = Type.USER_LIST;
        this.username = "";
        this.text = "";
        this.users = new ArrayList<>(users);
    }

    public Type getType() {
        return type;
    }

    public String getUsername() {
        return username;
    }

    public String getText() {
        return text;
    }

    public ArrayList<String> getUsers() {
        return new ArrayList<>(users);
    }
}
