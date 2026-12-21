package org.smrp.controllers.setup;

import java.util.Map;
import java.util.Set;

import org.smrp.Constants;
import org.smrp.dtos.CommonSetupDto;
import org.smrp.dtos.KeywordDto;
import org.smrp.models.CommonSetup;
import org.smrp.models.Pager;
import org.smrp.services.CommonSetupService;
import org.smrp.services.UserService;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.security.utils.SecurityService;
import io.micronaut.validation.validator.Validator;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public abstract class BaseSetupController {
    
    private final CommonSetupService commonSetupService;
    private final UserService userService;
    private final String table;
    private final Validator validator;
    private final SecurityService securityService;

    public BaseSetupController(CommonSetupService commonSetupService, UserService userService, Validator validator, SecurityService securityService, String table) {
        this.commonSetupService = commonSetupService;
        this.userService = userService;
        this.validator = validator;
        this.securityService = securityService;
        this.table = table;
    }

    public Flux<CommonSetup> lookupList() {
        return commonSetupService.findAll(table, 0, 0, "", "");
    }

    public Mono<HttpResponse<Flux<CommonSetup>>> list(
        Integer page,
        Integer limit,
        String sorts
    ) {
        String sortBy = "code";
        String sortDir = "asc";

        if (sorts != null && !sorts.isEmpty()) {
            String[] lis = sorts.split("\\$");
            String s = lis[0];
            String[] arr = s.split(":");
            sortBy = arr[0];
            sortDir = arr[1];
        }

        final String fsortBy = sortBy;
        final String fsortDir = sortDir;

        return commonSetupService.count(table).map(total -> {
            Pager pg = Pager.from(total, page, limit);
            Flux<CommonSetup> items = commonSetupService.findAll(table, pg.getLowerBound(), pg.getPageSize(), fsortBy, fsortDir);
            return HttpResponse.ok(items)
                .header(Constants.X_TOTAL_COUNT, String.valueOf(total))
                .header(Constants.X_TOTAL_PAGE, String.valueOf(pg.getTotalPages()));
        });
    }

    public Mono<HttpResponse<Flux<CommonSetup>>> searchList(
        @Valid KeywordDto data,
        Integer page,
        Integer limit,
        String sorts
    ) {
        String sortBy = "code";
        String sortDir = "asc";

        if (sorts != null && !sorts.isEmpty()) {
            String[] lis = sorts.split("\\$");
            String s = lis[0];
            String[] arr = s.split(":");
            sortBy = arr[0];
            sortDir = arr[1];
        }

        final String key = String.format("%%%s%%", data.getKeyword());
        final String fsortBy = sortBy;
        final String fsortDir = sortDir;

        return commonSetupService.countByKeyword(key, table).map(total -> {
            Pager pg = Pager.from(total, page, limit);
            Flux<CommonSetup> items = commonSetupService.findByKeyword(key, pg.getLowerBound(), pg.getPageSize(), fsortBy, fsortDir, table);
            return HttpResponse.ok(items)
                .header(Constants.X_TOTAL_COUNT, String.valueOf(total))
                .header(Constants.X_TOTAL_PAGE, String.valueOf(pg.getTotalPages()));
        });
    }

    public Mono<HttpResponse<?>> create(@Valid CommonSetupDto data) {
        Set<ConstraintViolation<CommonSetupDto>> violations = validator.validate(data);
        if (!violations.isEmpty()) {
            return Mono.error(new ConstraintViolationException(violations));
        }

        Map<String, Object> attributes = securityService.getAuthentication().map(auth -> auth.getAttributes()).orElse(Map.of());
        String username = (String) attributes.get("preferred_username");
        return userService.findByUsername(username)
            .flatMap(user -> {
                Long userId = user.getId();
                CommonSetup o = new CommonSetup();
                o.setCode(data.code());
                o.setDesc(data.desc());
                o.setRef(data.ref());
                o.setCreatedBy(userId);
                HttpResponse<?> response = HttpResponse.ok(Map.of("success", 1));
                return commonSetupService.save(o, table)
                    .thenReturn(response);
            });
    }

    public Mono<CommonSetup> edit(Long id) {
        return commonSetupService.findById(table, id)
            .switchIfEmpty(Mono.error(new HttpStatusException(HttpStatus.NOT_FOUND, "Record not found")));
    }

    public Mono<HttpResponse<?>> update(Long id, @Valid CommonSetupDto data) {
        Set<ConstraintViolation<CommonSetupDto>> violations = validator.validate(data);
        if (!violations.isEmpty()) {
            return Mono.error(new ConstraintViolationException(violations));
        }

        Map<String, Object> attributes = securityService.getAuthentication().map(auth -> auth.getAttributes()).orElse(Map.of());
        String username = (String) attributes.get("preferred_username");
        return userService.findByUsername(username)
            .flatMap(user -> {
                Long userId = user.getId();
                return commonSetupService.findById(table, id)
                    .switchIfEmpty(Mono.error(new HttpStatusException(HttpStatus.NOT_FOUND, "Record not found")))
                    .flatMap(item -> {
                        item.setCode(data.code());
                        item.setDesc(data.desc());
                        item.setRef(data.ref());
                        item.setModifiedBy(userId);
                        HttpResponse<?> response = HttpResponse.ok(Map.of("success", 1));
                        return commonSetupService.update(item, table)
                            .thenReturn(response);
                    });
            });
    }

    public Mono<HttpResponse<?>> delete(Long id) {
        Map<String, Object> attributes = securityService.getAuthentication().map(auth -> auth.getAttributes()).orElse(Map.of());
        String username = (String) attributes.get("preferred_username");
        return userService.findByUsername(username)
            .flatMap(user -> {
                Long userId = user.getId();
                HttpResponse<?> response = HttpResponse.ok(Map.of("success", 1));
                return commonSetupService.deleteById(id, userId, table)
                    .thenReturn(response);
            });
    }
}
