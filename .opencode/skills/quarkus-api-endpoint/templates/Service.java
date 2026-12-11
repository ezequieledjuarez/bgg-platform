package {{PACKAGE}}.service;

import {{PACKAGE}}.dto.Create{{RESOURCE}}Request;
import {{PACKAGE}}.dto.{{RESOURCE}}Response;

public interface {{RESOURCE}}Service {

    {{RESOURCE}}Response get(Long id);

    {{RESOURCE}}Response create(Create{{RESOURCE}}Request request);
}
