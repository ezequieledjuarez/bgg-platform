package {{PACKAGE}}.service;

import {{PACKAGE}}.dto.Create{{RESOURCE}}Request;
import {{PACKAGE}}.dto.{{RESOURCE}}Response;
import {{PACKAGE}}.exception.NotFoundException;
import {{PACKAGE}}.mapper.{{RESOURCE}}Mapper;
import {{PACKAGE}}.model.{{RESOURCE}};
import {{PACKAGE}}.repository.{{RESOURCE}}Repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class {{RESOURCE}}ServiceImpl implements {{RESOURCE}}Service {

    private final {{RESOURCE}}Repository {{RESOURCE_LOWER}}Repository;

    public {{RESOURCE}}ServiceImpl({{RESOURCE}}Repository {{RESOURCE_LOWER}}Repository) {
        this.{{RESOURCE_LOWER}}Repository = {{RESOURCE_LOWER}}Repository;
    }

    @Override
    public {{RESOURCE}}Response get(Long id) {
        return {{RESOURCE}}Mapper.toResponse(find(id));
    }

    @Override
    @Transactional
    public {{RESOURCE}}Response create(Create{{RESOURCE}}Request request) {
        {{RESOURCE}} model = {{RESOURCE}}Mapper.toModel(request);
        return {{RESOURCE}}Mapper.toResponse({{RESOURCE_LOWER}}Repository.save(model));
    }

    private {{RESOURCE}} find(Long id) {
        return {{RESOURCE_LOWER}}Repository.findById(id)
                .orElseThrow(() -> new NotFoundException("{{RESOURCE}} " + id + " not found"));
    }
}
