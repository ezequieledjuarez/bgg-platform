package {{PACKAGE}}.repository;

import {{PACKAGE}}.model.{{RESOURCE}};

import java.util.Optional;

public interface {{RESOURCE}}Repository {

    Optional<{{RESOURCE}}> findById(Long id);

    {{RESOURCE}} save({{RESOURCE}} {{RESOURCE_LOWER}});
}
