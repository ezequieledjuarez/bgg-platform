package {{PACKAGE}}.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException exception) {
        ProblemDetail problem = new ProblemDetail(
                "about:blank",
                "Not Found",
                Response.Status.NOT_FOUND.getStatusCode(),
                exception.getMessage(),
                null);
        return Response.status(Response.Status.NOT_FOUND)
                .type("application/problem+json")
                .entity(problem)
                .build();
    }
}
