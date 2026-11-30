package com.merida.tecnm.sistem_gym.web.controller;

import com.merida.tecnm.sistem_gym.domain.Membership;
import com.merida.tecnm.sistem_gym.domain.service.MembershipService;
import com.merida.tecnm.sistem_gym.domain.dto.MembershipRequest;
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
@RequestMapping("/memberships")
@Tag(name = "Membresías", description = "Registro maestro-detalle de acceso general")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Autenticación requerida o token inválido",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class MembershipController {
    private static final String EXAMPLE = """
            {
              "memberId": 1,
              "active": true,
              "items": [
                {
                  "planId": 1,
                  "startDate": "2026-12-01"
                }
              ]
            }
            """;

    private final MembershipService service;

    public MembershipController(MembershipService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Consultar membresías", description = "Devuelve cabeceras y detalles, incluidos registros inactivos.")
    @ApiResponse(responseCode = "200", description = "Listado de membresías; puede estar vacío")
    public ResponseEntity<List<Membership>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una membresía con su detalle")
    @ApiResponse(responseCode = "200", description = "Membresía encontrada")
    @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Membresía inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Membership> getMembership(
            @Parameter(description = "Identificador positivo de la membresía", example = "1")
            @PathVariable("id") @Positive Integer id) {
        return ResponseEntity.ok(service.getMembership(id));
    }

    @PostMapping
    @Operation(summary = "Registrar una membresía con un detalle",
            description = "USER o ADMIN. Miembro y plan deben existir y estar activos. Guarda cabecera y detalle por Cascade en una transacción. El servidor copia el precio y calcula el vencimiento exclusivo sumando meses naturales al inicio. active es un estado administrativo.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MembershipRequest.class),
                            examples = @ExampleObject(name = "Membresía maestro-detalle", value = EXAMPLE))))
    @ApiResponse(responseCode = "201", description = "Membresía y detalle creados")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o cantidad de detalles distinta de uno", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Miembro o plan inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Miembro o plan inactivo, o conflicto de integridad", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Membership> create(@Valid @RequestBody MembershipRequest request) {
        Membership created = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.getMembershipId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una membresía y su detalle",
            description = "ADMIN. Reemplaza miembro, estado y datos del único detalle. Requiere miembro y plan activos. Conserva fecha de registro y precio si no cambia el plan; conserva vencimiento si tampoco cambia el inicio. Al cambiar plan o inicio recalcula la vigencia con la duración actual del plan. Al cambiar el plan toma su precio actual.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MembershipRequest.class),
                            examples = @ExampleObject(value = EXAMPLE))))
    @ApiResponse(responseCode = "200", description = "Membresía y detalle actualizados")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Membresía, miembro o plan inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Miembro o plan inactivo, o conflicto de integridad", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Membership> update(
            @Parameter(description = "Identificador positivo de la membresía", example = "1")
            @PathVariable("id") @Positive Integer id, @Valid @RequestBody MembershipRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una membresía y su detalle", description = "ADMIN. Borrado físico de la cabecera y su detalle mediante Cascade; no es una cancelación.")
    @ApiResponse(responseCode = "204", description = "Membresía y detalle eliminados", content = @Content)
    @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Membresía inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador positivo de la membresía", example = "1")
            @PathVariable("id") @Positive Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
