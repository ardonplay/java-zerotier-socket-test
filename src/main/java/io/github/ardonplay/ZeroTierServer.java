package io.github.ardonplay;

import com.zerotier.sockets.ZeroTierServerSocket;
import com.zerotier.sockets.ZeroTierSocket;
import com.zerotier.sockets.ZeroTierInputStream;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

import java.io.DataInputStream;

@Slf4j
@ApplicationScoped
public class ZeroTierServer {

    private Thread serverThread;

    public void startServer(int port) {
        serverThread = new Thread(() -> {
            try {
                log.info("Starting ZeroTier server on port {}", port);

                ZeroTierServerSocket listener = new ZeroTierServerSocket(port);

                while (!Thread.currentThread().isInterrupted()) {
                    ZeroTierSocket conn = listener.accept();
                    try (DataInputStream in = new DataInputStream(conn.getInputStream())) {
                        String msg = in.readUTF();
                        log.info("Received: {}", msg);
                    } finally {
                        conn.close();
                    }
                }

                listener.close();
            } catch (Exception e) {
                log.error("Server error", e);
            }
        });

        serverThread.setDaemon(true);
        serverThread.start();
    }

    public void stopServer() {
        if (serverThread != null) {
            serverThread.interrupt();
            log.info("ZeroTier server stopped");
        }
    }
}
