package org.smrp.controllers.setup;

import org.smrp.dtos.CommonSetupDto;
import org.smrp.dtos.KeywordDto;
import org.smrp.models.CommonSetup;
import org.smrp.services.CommonSetupService;
import org.smrp.services.UserService;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.annotation.Put;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;
import io.micronaut.security.utils.SecurityService;
import io.micronaut.validation.Validated;
import io.micronaut.validation.validator.Validator;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Post;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;


@Tag(name = "Setup/Person Category Code")
@Secured(SecurityRule.IS_AUTHENTICATED)
@SecurityRequirement(name = "BearerAuth")
@Controller("/api")
@Validated
public class PersonCategoryCodeController extends BaseSetupController {
    
    public PersonCategoryCodeController(CommonSetupService commonSetupService, UserService userService, Validator validator, SecurityService securityService) {
        super(commonSetupService, userService, validator, securityService, "person_category_code");
    }

    @Get("/lookup/person-category-codes")
    @Produces(MediaType.APPLICATION_JSON)
    public Flux<CommonSetup> lookupList() {
        return super.lookupList();
    }

    @Get("/person-category-codes")
    @Produces(MediaType.APPLICATION_JSON)
    public Mono<HttpResponse<Flux<CommonSetup>>> list(
        @QueryValue(value = "_page", defaultValue = "1") Integer page,
        @QueryValue(value = "_limit", defaultValue = "10") Integer limit,
        @Nullable @QueryValue(value = "sort", defaultValue = "") String sorts
    ) {
        return super.list(page, limit, sorts);
    }

    @Post("/person-category-codes")
    @Produces(MediaType.APPLICATION_JSON)
    public Mono<HttpResponse<Flux<CommonSetup>>> searchList(
        @Valid @Body KeywordDto data,
        @QueryValue(value = "_page", defaultValue = "1") Integer page,
        @QueryValue(value = "_limit", defaultValue = "10") Integer limit,
        @Nullable @QueryValue(value = "sort", defaultValue = "") String sorts
    ) {
        return super.searchList(data, page, limit, sorts);
    }

    @Post("/person-category-code")
    @Produces(MediaType.APPLICATION_JSON)
    public Mono<HttpResponse<?>> create(@Valid @Body CommonSetupDto data) {
        return super.create(data);
    }

    @Get("/person-category-code/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Mono<CommonSetup> edit(Long id) {
        return super.edit(id);
    }

    @Put("/person-category-code/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Mono<HttpResponse<?>> update(Long id, @Valid @Body CommonSetupDto data) {
        return super.update(id, data);
    }

    @Delete("/person-category-code/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Mono<HttpResponse<?>> delete(Long id) {
        return super.delete(id);
    }
}
