package {{PACKAGE}}.repository;

import {{PACKAGE}}.model.{{RESOURCE}};

import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class {{RESOURCE}}RepositoryImpl implements {{RESOURCE}}Repository {

    @Override
    public Optional<{{RESOURCE}}> findById(Long id) {
        {{RESOURCE}} {{RESOURCE_LOWER}} = {{RESOURCE}}.findById(id);
        return Optional.ofNullable({{RESOURCE_LOWER}});
    }

    @Override
    public {{RESOURCE}} save({{RESOURCE}} {{RESOURCE_LOWER}}) {
        {{RESOURCE_LOWER}}.persist();
        return {{RESOURCE_LOWER}};
    }
}
