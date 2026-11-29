package com.merida.tecnm.sistem_gym.web.controller;

import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import com.merida.tecnm.sistem_gym.domain.service.MembershipPlanService;
import com.merida.tecnm.sistem_gym.web.exception.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/plans")
@Tag(name = "Planes", description = "Planes de acceso general al gimnasio")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Autenticación requerida o token inválido",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class PlanController {
    private static final String EXAMPLE = """
            {
              "name": "Mensual",
              "durationMonths": 1,
              "price": 450.00,
              "active": true
            }
            """;

    private final MembershipPlanService service;

    public PlanController(MembershipPlanService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Consultar planes", description = "Devuelve todos los planes, incluidos los inactivos.")
    @ApiResponse(responseCode = "200", description = "Listado de planes; puede estar vacío")
    public ResponseEntity<List<MembershipPlan>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un plan")
    @ApiResponse(responseCode = "200", description = "Plan encontrado")
    @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Plan inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<MembershipPlan> getPlan(
            @Parameter(description = "Identificador positivo del plan", example = "1")
            @PathVariable("id") @Positive Integer id) {
        return ResponseEntity.ok(service.getPlan(id));
    }

    @PostMapping
    @Operation(summary = "Crear un plan", description = "ADMIN. Duración en meses naturales, precio positivo con hasta dos decimales y nombre único.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MembershipPlan.class),
                            examples = @ExampleObject(value = EXAMPLE))))
    @ApiResponse(responseCode = "201", description = "Plan creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Nombre de plan duplicado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<MembershipPlan> create(@Valid @RequestBody MembershipPlan plan) {
        MembershipPlan created = service.create(plan);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.getPlanId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un plan", description = "ADMIN. Reemplaza todos los datos editables, que son obligatorios. Permite desactivar sin eliminar. No modifica precios ya aplicados a membresías.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MembershipPlan.class),
                            examples = @ExampleObject(value = EXAMPLE))))
    @ApiResponse(responseCode = "200", description = "Plan actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Plan inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Nombre de plan duplicado", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<MembershipPlan> update(
            @Parameter(description = "Identificador positivo del plan", example = "1")
            @PathVariable("id") @Positive Integer id, @Valid @RequestBody MembershipPlan plan) {
        return ResponseEntity.ok(service.update(id, plan));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un plan", description = "ADMIN. Elimina físicamente; si está utilizado por una membresía, devuelve 409. Puede desactivarse mediante PUT.")
    @ApiResponse(responseCode = "204", description = "Plan eliminado", content = @Content)
    @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Plan inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Plan utilizado por membresías", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador positivo del plan", example = "1")
            @PathVariable("id") @Positive Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
