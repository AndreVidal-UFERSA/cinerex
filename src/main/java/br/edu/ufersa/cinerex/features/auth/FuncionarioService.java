package br.edu.ufersa.cinerex.features.auth;

import br.edu.ufersa.cinerex.features.auth.dto.FuncionarioRequest;
import br.edu.ufersa.cinerex.features.auth.dto.FuncionarioResponse;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoJaExiste;
import br.edu.ufersa.cinerex.shared.exceptions.RecursoNaoEncontrado;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class FuncionarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    FuncionarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<FuncionarioResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public FuncionarioResponse criar(FuncionarioRequest r) {
        if (repository.existsByEmail(r.email()))
            throw new RecursoJaExiste("Já existe um funcionário com este email");
        validarSenhaPura(r.senha());
        Usuario u = new Usuario(r.email(), passwordEncoder.encode(r.senha()), nomeOuPadrao(r), r.cargo());
        return toResponse(repository.save(u));
    }

    @Transactional
    public FuncionarioResponse atualizar(Long id, FuncionarioRequest r) {
        Usuario u = buscar(id);
        if (repository.existsByEmailAndIdNot(r.email(), id))
            throw new RecursoJaExiste("Já existe um funcionário com este email");
        String nome = (r.nome() == null || r.nome().isBlank()) ? u.getNome() : r.nome();
        u.atualizar(r.email(), nome, r.cargo());
        if (r.senha() != null && !r.senha().isBlank()) {
            validarSenhaPura(r.senha());
            u.alterarSenhaCriptografada(passwordEncoder.encode(r.senha()));
        }
        return toResponse(u);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Funcionário não encontrado"));
    }

    // A validação do construtor de Usuario roda sobre o HASH; a senha pura precisa ser validada aqui
    private void validarSenhaPura(String senha) {
        if (senha == null || senha.isBlank() || senha.length() < 8)
            throw new IllegalArgumentException("Senha deve ter pelo menos 8 caracteres");
    }

    private String nomeOuPadrao(FuncionarioRequest r) {
        return (r.nome() == null || r.nome().isBlank()) ? r.email().split("@")[0] : r.nome();
    }

    private FuncionarioResponse toResponse(Usuario u) {
        return new FuncionarioResponse(u.getId(), u.getEmail(), u.getUserRole().name());
    }
}
