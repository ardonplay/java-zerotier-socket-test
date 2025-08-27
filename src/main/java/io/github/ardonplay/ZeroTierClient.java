package io.github.ardonplay;

import com.zerotier.sockets.ZeroTierSocket;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

import java.io.DataOutputStream;


@Slf4j
@ApplicationScoped
public class ZeroTierClient {

    public void sendMessage(String host, int port, String message) {
        ZeroTierSocket socket = null;
        try {
            socket = new ZeroTierSocket(host, port);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            out.writeUTF(message);
            out.flush();

            log.info("Sent message '{}' to {}:{}", message, host, port);
        } catch (Exception e) {
            log.error("Client error", e);
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (Exception closeEx) {
                    log.warn("Failed to close ZeroTierSocket", closeEx);
                }
            }
        }
    }

}
