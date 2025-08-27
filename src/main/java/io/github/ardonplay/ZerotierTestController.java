package io.github.ardonplay;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/zerotiet")
public class ZerotierTestController {

    @Inject
    ZeroTierClient zeroTierClient;

    public static class MessageRequest {
        public String message;
        public String zerotierIp;
        public int zerotierPort;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    public String sendMessageToZerotierClient(MessageRequest request) {
        zeroTierClient.sendMessage(request.zerotierIp, request.zerotierPort, request.message);
        return "Sent!";
    }
}
