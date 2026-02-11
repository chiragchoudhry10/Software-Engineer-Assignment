// ===================== WebSocket Client (Java) =====================
import javax.websocket.*;
import java.net.URI;
import java.util.concurrent.CountDownLatch;

@ClientEndpoint
public class WebSocketClient {

    private static CountDownLatch latch;

    @OnOpen
    public void onOpen(Session session) throws Exception {
        session.getBasicRemote().sendText("Hello Server!");
    }

    @OnMessage
    public void onMessage(String message) {
        System.out.println("Received -> " + message);
        latch.countDown();
    }

    public static void main(String[] args) throws Exception {
        latch = new CountDownLatch(1);
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        container.connectToServer(WebSocketClient.class, URI.create("ws://localhost:8080/ws/chat"));
        latch.await();
    }
}