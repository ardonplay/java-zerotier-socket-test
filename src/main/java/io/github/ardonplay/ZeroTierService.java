package io.github.ardonplay;

import com.zerotier.sockets.*;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.runtime.ShutdownEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.math.BigInteger;
import java.net.InetAddress;

@Slf4j
@Getter
@ApplicationScoped
public class ZeroTierService {

    @Inject
    ZeroTierServer server;

    private ZeroTierNode node;

    private String zeroTierIp;

    @ConfigProperty(name = "zerotier.storage-path", defaultValue = "./")
    String storagePath;

    @ConfigProperty(name = "zerotier.network-id")
    String networkIdHex;

    @ConfigProperty(name = "zerotier.server.port")
    int zeroTierPort;

    void init(@Observes StartupEvent event) {
        try {

            node = new ZeroTierNode();
            node.initFromStorage(storagePath);
            node.start();


            log.info("Waiting for node to come online...");

            while (!node.isOnline()) {
                ZeroTierNative.zts_util_delay(50);
            }

            log.info("Node ID: {}", Long.toHexString(node.getId()));

            BigInteger nwid = new BigInteger(networkIdHex, 16);
            long networkId = nwid.longValue();

            log.info("Joining network: {}", networkIdHex);

            node.join(networkId);

            while (!node.isNetworkTransportReady(networkId)) {
                ZeroTierNative.zts_util_delay(50);
            }

            log.info("Joined network");

            InetAddress addr4 = node.getIPv4Address(networkId);
            zeroTierIp = addr4.getHostAddress();

            log.info("ZeroTier IPv4 address: {}", zeroTierIp);


            server.startServer(zeroTierPort);

        } catch (Exception ex) {
            log.error("ZeroTier initialization error: {}",  ex.getMessage());
        }
    }

    void shutdown(@Observes ShutdownEvent event) {
        server.stopServer();
        if (node != null) {
            node.stop();
            log.info("ZeroTier node stopped");
        }
    }
}