package br.edu.ufersa.cinerex.features.auth;

import br.edu.ufersa.cinerex.features.auth.dto.LoginRequest;
import br.edu.ufersa.cinerex.features.auth.dto.MeResponse;
import br.edu.ufersa.cinerex.features.auth.dto.RequestRegister;
import br.edu.ufersa.cinerex.features.auth.dto.TokenResponse;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoJaExiste;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Validated
class AuthController {
    private final AuthenticationManager authenticationManager;
    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, AuthService authService, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.senha());
        Authentication authentication = authenticationManager.authenticate(authToken);
        String token = tokenService.generateToken((Usuario)authentication.getPrincipal());
        return ResponseEntity.ok(new TokenResponse(token));
    }

    // Somente ADMINISTRADOR cadastra novos acessos
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping("/register")
    public ResponseEntity<Void> registrar(@RequestBody @Valid RequestRegister requestRegister) {
        try {
            authService.registrar(requestRegister.email(), requestRegister.senha(), requestRegister.nome());
            return ResponseEntity.ok().build();
        } catch (RecursoJaExiste ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(Authentication authentication) {
        Usuario usuario = (Usuario) authentication.getPrincipal();
        return ResponseEntity.ok(new MeResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getUserRole().name()));
    }
}