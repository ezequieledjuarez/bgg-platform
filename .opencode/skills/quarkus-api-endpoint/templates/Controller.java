package {{PACKAGE}}.controller;

import {{PACKAGE}}.dto.Create{{RESOURCE}}Request;
import {{PACKAGE}}.dto.{{RESOURCE}}Response;
import {{PACKAGE}}.service.{{RESOURCE}}Service;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;

@Path("/api/{{PATH}}")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class {{RESOURCE}}Controller {

    private final {{RESOURCE}}Service {{RESOURCE_LOWER}}Service;

    public {{RESOURCE}}Controller({{RESOURCE}}Service {{RESOURCE_LOWER}}Service) {
        this.{{RESOURCE_LOWER}}Service = {{RESOURCE_LOWER}}Service;
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get one {{RESOURCE_LOWER}}")
    public {{RESOURCE}}Response get(@PathParam("id") Long id) {
        return {{RESOURCE_LOWER}}Service.get(id);
    }

    @POST
    @Operation(summary = "Create a {{RESOURCE_LOWER}}")
    public {{RESOURCE}}Response create(@Valid Create{{RESOURCE}}Request request) {
        return {{RESOURCE_LOWER}}Service.create(request);
    }
}
