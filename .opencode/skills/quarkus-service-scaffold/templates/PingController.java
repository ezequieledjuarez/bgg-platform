package {{PACKAGE}}.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/ping")
public class PingController {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String ping() {
        return "{{SERVICE}}";
    }
}
