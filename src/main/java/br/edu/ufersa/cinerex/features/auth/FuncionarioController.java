package br.edu.ufersa.cinerex.features.auth;

import br.edu.ufersa.cinerex.features.auth.dto.FuncionarioRequest;
import br.edu.ufersa.cinerex.features.auth.dto.FuncionarioResponse;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoJaExiste;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Somente ADMINISTRADOR (requer @EnableMethodSecurity na SecurityConfig)
@Validated
@RestController
@RequestMapping("/api/v1/funcionarios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
class FuncionarioController {
    private final FuncionarioService service;

    FuncionarioController(FuncionarioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<FuncionarioResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    public ResponseEntity<FuncionarioResponse> criar(@RequestBody @Valid FuncionarioRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
        } catch (RecursoJaExiste ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<FuncionarioResponse> atualizar(@PathVariable Long id, @RequestBody @Valid FuncionarioRequest request) {
        try {
            return ResponseEntity.ok(service.atualizar(id, request));
        } catch (RecursoJaExiste ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}