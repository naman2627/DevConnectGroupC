package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Developer module HTTP boundary.
 *
 * Only DTOs cross this layer — no Developer entity is accepted or returned.
 * Each method binds its inputs, delegates to the service and shapes the
 * response status; missing resources (404) and duplicate conflicts (409) are
 * raised by the service and translated by
 * {@link com.devconnect.DevConnect.exception.ApiExceptionHandler}.
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    /** GET /api/v1/developers → 200 with a list of summaries (empty list if none). */
    @GetMapping
    public ResponseEntity<List<DeveloperSummaryResponse>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    /** GET /api/v1/developers/{id} → 200 with the full profile, or 404. */
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    /**
     * GET /api/v1/developers/search?skill=Java[&name=na] → 200.
     *
     * A GET takes its input from the path and query string, so there is no
     * request-body DTO here. A search that matches nothing is still a 200 with
     * an empty list — the collection resource itself exists.
     */
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperSummaryResponse>> getDevelopersBySkill(
            @RequestParam String skill,
            @RequestParam(required = false) String name) {
        return ResponseEntity.ok(developerService.getDeveloperBySkill(skill, name));
    }

    /** POST /api/v1/developers → 201 with Location, or 409 on a taken email/phone. */
    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequest createDeveloperRequest) {

        DeveloperResponse created = developerService.createDeveloper(createDeveloperRequest);

        return ResponseEntity
                .created(URI.create("/api/v1/developers/" + created.id()))
                .body(created);
    }

    /** PUT /api/v1/developers/{id} → 200 with the replaced profile, or 404 / 409. */
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequest updateDeveloperRequest) {

        return ResponseEntity.ok(developerService.replaceDeveloper(id, updateDeveloperRequest));
    }

    /** PATCH /api/v1/developers/{id} → 200 with the updated profile, or 404 / 409. */
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody PatchDeveloperRequest patchDeveloperRequest) {

        return ResponseEntity.ok(developerService.updateDeveloper(id, patchDeveloperRequest));
    }
}
