/**
 * UCID: lap5
 * Date: 2025-11-23
 * Summary: Singleton Client class that manages the socket connection to the server, handles user input, and processes incoming payloads.
 */
package Client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import Common.ConnectionPayload;
import Common.Constants;
import Common.Payload;
import Common.PayloadType;
import Common.RoomAction;
import Common.TextFX;
import Common.TextFX.Color;
import Common.User;

/**
 * Demoing bi-directional communication between client and server in a
 * multi-client scenario
 */
public enum Client {
    INSTANCE;

    private Socket server = null;
    private ObjectOutputStream out = null;
    private ObjectInputStream in = null;
    private volatile boolean isRunning = true; // volatile for thread-safe visibility
    private final ConcurrentHashMap<Long, User> knownClients = new ConcurrentHashMap<Long, User>();
    private User myUser = new User();
    private ClientGUI gui;

    private void error(String message) {
        System.out.println(TextFX.colorize(String.format("%s", message), Color.RED));
    }

    // needs to be private now that the enum logic is handling this
    private Client() {
        System.out.println("Client Created");
    }

    public boolean isConnected() {
        if (server == null) {
            return false;
        }
        // https://stackoverflow.com/a/10241044
        // Note: these check the client's end of the socket connect; therefore they
        // don't really help determine if the server had a problem
        // and is just for lesson's sake
        return server.isConnected() && !server.isClosed() && !server.isInputShutdown() && !server.isOutputShutdown();
    }

    /**
     * Takes an IP address and a port to attempt a socket connection to a server.
     * 
     * @param address
     * @param port
     * @param username
     * @param gui
     * @return true if connection was successful
     */
    public boolean connect(String address, int port, String username, ClientGUI gui) throws IOException {
        this.gui = gui;
        try {
            server = new Socket(address, port);
            // channel to send to server
            out = new ObjectOutputStream(server.getOutputStream());
            // channel to listen to server
            in = new ObjectInputStream(server.getInputStream());
            System.out.println("Client connected");

            myUser.setClientName(username);
            sendClientName(username);

            // Use CompletableFuture to run listenToServer() in a separate thread
            CompletableFuture.runAsync(this::listenToServer);
        } catch (UnknownHostException e) {
            e.printStackTrace();
            throw e;
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
        return isConnected();
    }

    /**
     * <p>
     * Check if the string contains the <i>connect</i> command
     * followed by an IP address and port or localhost and port.
     * </p>
     * <p>
     * Example format: 123.123.123.123:3000
     * </p>
     * <p>
     * Example format: localhost:3000
     * </p>
     * https://www.w3schools.com/java/java_regex.asp
     * 
     * @param text
     * @return true if the text is a valid connection command
     */
    // processClientCommand removed

    // Start Send*() methods

    public void sendReady() throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.READY);
        sendToServer(payload);
    }

    public void sendPick(String choice) throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.PICK);
        payload.setMessage(choice);
        sendToServer(payload);
    }

    public void sendStatus(boolean isAway, boolean isSpectator) throws IOException {
        Common.StatusPayload payload = new Common.StatusPayload();
        payload.setAway(isAway);
        payload.setSpectator(isSpectator);
        sendToServer(payload);
    }

    public void sendCreateRoom(String roomName) throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.ROOM_CREATE);
        payload.setMessage(roomName);
        sendToServer(payload);
    }

    public void sendJoinRoom(String roomName) throws IOException {
        Payload payload = new Payload();
        payload.setPayloadType(PayloadType.ROOM_JOIN);
        payload.setMessage(roomName);
        sendToServer(payload);
    }

    /**
     * Sends a room action to the server
     * 
     * @param roomName
     * @param roomAction (join, leave, create)
     * @throws IOException
     */
    // processClientCommand removed

    public User getMyUser() {
        return myUser;
    }

    /**
     * Sends a message to the server
     * 
     * @param message
     * @throws IOException
     */
    public void sendMessage(String message) throws IOException {
        Payload payload = new Payload();
        payload.setMessage(message);
        payload.setPayloadType(PayloadType.MESSAGE);
        sendToServer(payload);
    }

    /**
     * Sends the client's name to the server (what the user desires to be called)
     * 
     * @param name
     * @throws IOException
     */
    private void sendClientName(String name) throws IOException {
        ConnectionPayload payload = new ConnectionPayload();
        payload.setClientName(name);
        payload.setPayloadType(PayloadType.CLIENT_CONNECT);
        sendToServer(payload);
    }

    private void sendToServer(Payload payload) throws IOException {
        if (isConnected()) {
            out.writeObject(payload);
            out.flush(); // good practice to ensure data is written out immediately
        } else {
            System.out.println(
                    "Not connected to server (hint: type `/connect host:port` without the quotes and replace host/port with the necessary info)");
        }
    }
    // End Send*() methods

    public void start() throws IOException {
        System.out.println("Client starting");
        // GUI handles the input now
    }

    /**
     * Listens for messages from the server
     */
    private void listenToServer() {
        try {
            while (isRunning && isConnected()) {
                Payload fromServer = (Payload) in.readObject(); // blocking read
                if (fromServer != null) {
                    processPayload(fromServer);

                } else {
                    System.out.println("Server disconnected");
                    break;
                }
            }
        } catch (ClassCastException | ClassNotFoundException cce) {
            System.err.println("Error reading object as specified type: " + cce.getMessage());
            cce.printStackTrace();
        } catch (IOException e) {
            if (isRunning) {
                System.out.println("Connection dropped");
                e.printStackTrace();
            }
        } finally {
            closeServerConnection();
        }
        System.out.println("listenToServer thread stopped");
    }

    private void processPayload(Payload payload) {
        switch (payload.getPayloadType()) {
            case CLIENT_CONNECT:// unused
                break;
            case CLIENT_ID:
                processClientData(payload);
                break;
            case DISCONNECT:
                processDisconnect(payload);
                break;
            case MESSAGE:
                processMessage(payload);
                break;
            case REVERSE:
                processReverse(payload);
                break;
            case ROOM_CREATE: // unused
                break;
            case ROOM_JOIN:
                processRoomAction(payload);
                break;
            case ROOM_LEAVE:
                processRoomAction(payload);
                break;
            case SYNC_CLIENT:
                processRoomAction(payload);
                break;
            case SYNC_PAYLOAD:
                if (payload instanceof Common.PointsPayload) {
                    processPointsPayload(payload);
                } else if (payload instanceof Common.StatusPayload) {
                    processStatusPayload(payload);
                }
                break;
            default:
                System.out.println(TextFX.colorize("Unhandled payload type", Color.YELLOW));
                break;

        }
    }

    // Start process*() methods
    private void processPointsPayload(Payload payload) {
        if (payload instanceof Common.PointsPayload) {
            Common.PointsPayload pointsPayload = (Common.PointsPayload) payload;

            // Update myUser if it's me
            if (pointsPayload.getClientId() == myUser.getClientId()) {
                myUser.setPoints(pointsPayload.getPoints());
            }

            if (knownClients.containsKey(pointsPayload.getClientId())) {
                knownClients.get(pointsPayload.getClientId()).setPoints(pointsPayload.getPoints());

                if (gui != null) {
                    gui.getGamePanel().getUserListPanel()
                            .updateUserList(new java.util.ArrayList<>(knownClients.values()));
                }
            }
        }
    }

    private void processStatusPayload(Payload payload) {
        if (payload instanceof Common.StatusPayload) {
            Common.StatusPayload statusPayload = (Common.StatusPayload) payload;

            // Validate first then update myUser if applicable
            if (statusPayload.getClientId() == myUser.getClientId()) {
                if (gui != null)
                    gui.getGamePanel().log("Debug: Updating myUser state. Away: " + statusPayload.isAway());
                myUser.setAway(statusPayload.isAway());
                myUser.setSpectator(statusPayload.isSpectator());
            } else {
                if (gui != null)
                    gui.getGamePanel().log("Debug: Status ID (" + statusPayload.getClientId() + ") != My ID ("
                            + myUser.getClientId() + ")");
            }

            if (knownClients.containsKey(statusPayload.getClientId())) {
                User user = knownClients.get(statusPayload.getClientId());
                user.setAway(statusPayload.isAway());
                user.setSpectator(statusPayload.isSpectator());

                if (gui != null) {
                    gui.getGamePanel().getUserListPanel()
                            .updateUserList(new java.util.ArrayList<>(knownClients.values()));
                    String statusMsg = String.format("%s is %s%s",
                            user.getClientName(),
                            user.isAway() ? "Away " : "",
                            user.isSpectator() ? "Spectating" : "");
                    if (!user.isAway() && !user.isSpectator())
                        statusMsg = user.getClientName() + " is back";
                    gui.getGamePanel().log(statusMsg);
                }
            }
        }
    }

    private void processClientData(Payload payload) {
        if (myUser.getClientId() != Constants.DEFAULT_CLIENT_ID) {
            System.out.println(TextFX.colorize("Client ID already set, this shouldn't happen", Color.YELLOW));

        }
        myUser.setClientId(payload.getClientId());
        myUser.setClientName(((ConnectionPayload) payload).getClientName());// confirmation from Server
        knownClients.put(myUser.getClientId(), myUser);
        if (gui != null) {
            gui.showGamePanel();
            gui.getGamePanel().setLobbyMode(true);
        }
        System.out.println(TextFX.colorize("Connected", Color.GREEN));
    }

    private void processDisconnect(Payload payload) {
        if (payload.getClientId() == myUser.getClientId()) {
            knownClients.clear();
            myUser.reset();
            System.out.println(TextFX.colorize("You disconnected", Color.RED));
        } else if (knownClients.containsKey(payload.getClientId())) {
            User disconnectedUser = knownClients.remove(payload.getClientId());
            if (disconnectedUser != null) {
                if (gui != null) {
                    gui.getGamePanel().getUserListPanel()
                            .updateUserList(new java.util.ArrayList<>(knownClients.values()));
                    gui.getGamePanel().log(String.format("%s disconnected", disconnectedUser.getDisplayName()));
                }
            }
        }

    }

    private void processRoomAction(Payload payload) {
        if (!(payload instanceof ConnectionPayload)) {
            error("Invalid payload subclass for processRoomAction");
            return;
        }
        ConnectionPayload connectionPayload = (ConnectionPayload) payload;
        // use DEFAULT_CLIENT_ID to clear knownClients (mostly for disconnect and room
        // transitions)
        if (connectionPayload.getClientId() == Constants.DEFAULT_CLIENT_ID) {
            knownClients.clear();
            if (gui != null) {
                gui.getGamePanel().getUserListPanel().updateUserList(new java.util.ArrayList<>());
                if (connectionPayload.getMessage() != null) {
                    String roomName = connectionPayload.getMessage();
                    boolean isLobby = roomName.equalsIgnoreCase("lobby");
                    gui.getGamePanel().setLobbyMode(isLobby);
                    gui.getGamePanel().setRoomName(roomName);
                    gui.getGamePanel().clearChat();
                    gui.getGamePanel().log("Joined room: " + roomName);
                }
            }
            return;
        }
        switch (connectionPayload.getPayloadType()) {

            case ROOM_LEAVE:
                // remove from map
                if (knownClients.containsKey(connectionPayload.getClientId())) {
                    knownClients.remove(connectionPayload.getClientId());
                }
                if (connectionPayload.getMessage() != null) {
                    System.out.println(TextFX.colorize(connectionPayload.getMessage(), Color.YELLOW));
                }

                break;
            case ROOM_JOIN:
                if (connectionPayload.getMessage() != null) {
                    System.out.println(TextFX.colorize(connectionPayload.getMessage(), Color.GREEN));
                }
                // cascade to manage knownClients
            case SYNC_CLIENT:
                // add to map
                if (!knownClients.containsKey(connectionPayload.getClientId())) {
                    User user = new User();
                    user.setClientId(connectionPayload.getClientId());
                    user.setClientName(connectionPayload.getClientName());
                    knownClients.put(connectionPayload.getClientId(), user);
                }
                if (gui != null) {
                    gui.getGamePanel().getUserListPanel()
                            .updateUserList(new java.util.ArrayList<>(knownClients.values()));
                    if (connectionPayload.getClientId() == myUser.getClientId()) {
                        // Only switch to GamePanel if we are NOT in the lobby
                        if (connectionPayload.getMessage() != null
                                && !connectionPayload.getMessage().equalsIgnoreCase("lobby")) {
                            gui.showGamePanel();
                        }
                    }
                }
                break;
            default:
                error("Invalid payload type for processRoomAction");
                break;
        }
    }

    private void processMessage(Payload payload) {
        if (gui != null) {
            gui.getGamePanel().log(payload.getMessage());
        } else {
            System.out.println(TextFX.colorize(payload.getMessage(), Color.BLUE));
        }
    }

    private void processReverse(Payload payload) {
        System.out.println(TextFX.colorize(payload.getMessage(), Color.PURPLE));
    }
    // End process*() methods

    // listenToInput removed for GUI

    /**
     * Closes the client connection and associated resources
     */
    public void close() {
        isRunning = false;
        closeServerConnection();
        System.out.println("Client terminated");
        // System.exit(0); // Terminate the application
    }

    /**
     * Closes the server connection and associated resources
     */
    private void closeServerConnection() {
        try {
            if (out != null) {
                System.out.println("Closing output stream");
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (in != null) {
                System.out.println("Closing input stream");
                in.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (server != null) {
                System.out.println("Closing connection");
                server.close();
                System.out.println("Closed socket");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Main entry point is now ClientGUI
    }
}