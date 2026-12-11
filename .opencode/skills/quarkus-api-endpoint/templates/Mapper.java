package {{PACKAGE}}.mapper;

import {{PACKAGE}}.dto.Create{{RESOURCE}}Request;
import {{PACKAGE}}.dto.{{RESOURCE}}Response;
import {{PACKAGE}}.model.{{RESOURCE}};

public final class {{RESOURCE}}Mapper {

    private {{RESOURCE}}Mapper() {
    }

    public static {{RESOURCE}} toModel(Create{{RESOURCE}}Request request) {
        {{RESOURCE}} model = new {{RESOURCE}}();
        model.name = request.name();
        return model;
    }

    public static {{RESOURCE}}Response toResponse({{RESOURCE}} model) {
        return new {{RESOURCE}}Response(model.id, model.name);
    }
}
