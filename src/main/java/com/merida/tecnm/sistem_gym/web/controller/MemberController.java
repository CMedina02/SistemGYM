package com.merida.tecnm.sistem_gym.web.controller;

import com.merida.tecnm.sistem_gym.domain.Member;
import com.merida.tecnm.sistem_gym.domain.service.MemberService;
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
@RequestMapping("/members")
@Tag(name = "Miembros", description = "Catálogo de miembros del gimnasio")
@SecurityRequirement(name = "bearerAuth")
@ApiResponse(responseCode = "401", description = "Autenticación requerida o token inválido",
        content = @Content(schema = @Schema(implementation = ApiError.class)))
public class MemberController {
    private static final String EXAMPLE = """
            {
              "firstName": "Ana",
              "lastName": "Pérez",
              "email": "ana@example.com",
              "phone": "9991234567",
              "active": true
            }
            """;

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Consultar miembros", description = "Devuelve todos los miembros, incluidos los inactivos.")
    @ApiResponse(responseCode = "200", description = "Listado de miembros; puede estar vacío")
    public ResponseEntity<List<Member>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un miembro")
    @ApiResponse(responseCode = "200", description = "Miembro encontrado")
    @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Miembro inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Member> getMember(
            @Parameter(description = "Identificador positivo del miembro", example = "1")
            @PathVariable @Positive Integer id) {
        return ResponseEntity.ok(service.getMember(id));
    }

    @PostMapping
    @Operation(summary = "Crear un miembro", description = "Operación administrativa. El identificador lo genera el servidor.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Member.class),
                            examples = @ExampleObject(value = EXAMPLE))))
    @ApiResponse(responseCode = "201", description = "Miembro creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Member> create(@Valid @RequestBody Member member) {
        Member created = service.create(member);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.getMemberId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un miembro",
            description = "Operación administrativa. Reemplaza los datos editables; nombre, apellidos y active son obligatorios. Permite desactivar sin eliminar.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Member.class),
                            examples = @ExampleObject(value = EXAMPLE))))
    @ApiResponse(responseCode = "200", description = "Miembro actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Miembro inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Member> update(
            @Parameter(description = "Identificador positivo del miembro", example = "1")
            @PathVariable @Positive Integer id, @Valid @RequestBody Member member) {
        return ResponseEntity.ok(service.update(id, member));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un miembro", description = "ADMIN. Elimina físicamente; si tiene membresías, devuelve 409. Puede desactivarse mediante PUT.")
    @ApiResponse(responseCode = "204", description = "Miembro eliminado", content = @Content)
    @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Se requiere ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Miembro inexistente", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Miembro utilizado por membresías", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Void> delete(
            @Parameter(description = "Identificador positivo del miembro", example = "1")
            @PathVariable @Positive Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
