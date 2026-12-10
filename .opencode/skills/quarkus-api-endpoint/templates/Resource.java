package {{PACKAGE}}.resource;

import {{PACKAGE}}.dto.Create{{RESOURCE}}Request;
import {{PACKAGE}}.dto.{{RESOURCE}}Response;
import {{PACKAGE}}.entity.{{RESOURCE}};
import {{PACKAGE}}.exception.NotFoundException;

import jakarta.transaction.Transactional;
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
public class {{RESOURCE}}Resource {

    @GET
    @Path("/{id}")
    @Operation(summary = "Get one {{RESOURCE_LOWER}}")
    public {{RESOURCE}}Response get(@PathParam("id") Long id) {
        return toResponse(find(id));
    }

    @POST
    @Transactional
    @Operation(summary = "Create a {{RESOURCE_LOWER}}")
    public {{RESOURCE}}Response create(@Valid Create{{RESOURCE}}Request request) {
        {{RESOURCE}} entity = new {{RESOURCE}}();
        entity.name = request.name();
        entity.persist();
        return toResponse(entity);
    }

    private static {{RESOURCE}} find(Long id) {
        {{RESOURCE}} entity = {{RESOURCE}}.findById(id);
        if (entity == null) {
            throw new NotFoundException("{{RESOURCE}} " + id + " not found");
        }
        return entity;
    }

    private static {{RESOURCE}}Response toResponse({{RESOURCE}} entity) {
        return new {{RESOURCE}}Response(entity.id, entity.name);
    }
}
