/*
 * 2026.03.22  - Created
 */
package io.jebel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;

/**
 *
 * @author Ilamah, Osho
 */
public class WSClient {

    public static void main(String[] args) {

        final ClientListener listener = new ClientListener();
        WebSocket ws = HttpClient.newHttpClient().newWebSocketBuilder().buildAsync(URI.create("wss://echo.websocket.org"), listener).thenApply(wss -> {
            System.out.println("Client WebSocket connected to server!");
            return wss;
        }).join();

        System.out.println("Please enter mesage to send, one line at a time. type EXIT to exit");

        final String EXIT = "EXIT";

        try (BufferedReader userConsoleInputReader = new BufferedReader(new InputStreamReader(System.in))) {
            String userConsoleInputString;
            while (!listener.isClosed() && (userConsoleInputString = userConsoleInputReader.readLine()) != null) {
                if (userConsoleInputString.equalsIgnoreCase(EXIT)) {
                    // Close the connection  
                    System.out.println("Closing connection...");
                    ws.sendClose(WebSocket.NORMAL_CLOSURE, "Client shutting down").join();
                } else {
                    //System.out.println("Client:" + userConsoleInputString);
                    ws.sendText(userConsoleInputString, true);
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    private static class ClientListener implements WebSocket.Listener {

        private boolean closed;

        public boolean isClosed() {
            return closed;
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            System.out.println("Server Echoed:" + data);
            // Mark the operation as complete (required for CompletionStage)  
            webSocket.request(1);
            return null;
        }

        @Override
        public void onOpen(WebSocket webSocket) {
            //System.out.println("onOpen using subprotocol " + webSocket.getSubprotocol());
            //WebSocket.Listener.super.onOpen(webSocket);
            webSocket.request(1);
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            System.out.println("Closing connection...");
            closed = true;
            webSocket.request(1);
            return null;
        }

    }
}
