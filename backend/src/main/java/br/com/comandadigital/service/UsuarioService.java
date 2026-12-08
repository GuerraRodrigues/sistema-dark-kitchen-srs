package br.com.comandadigital.service;

import br.com.comandadigital.dto.AuthDTOs.UsuarioResponse;
import br.com.comandadigital.dto.UsuarioDTOs.UsuarioRequest;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.model.Usuario;
import br.com.comandadigital.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD de usuários (somente ADMIN no controller). DELETE é soft delete (RN06). */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioLogadoService usuarioLogado;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                          UsuarioLogadoService usuarioLogado) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioLogado = usuarioLogado;
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(AuthService::paraResponse);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return AuthService.paraResponse(obter(id));
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        if (request.senha() == null || request.senha().isBlank()) {
            throw NegocioException.regra("senha é obrigatória na criação do usuário");
        }
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            throw NegocioException.conflito("Já existe usuário com este email");
        }
        Usuario u = new Usuario();
        aplicar(u, request, email);
        u.setSenhaHash(passwordEncoder.encode(request.senha()));
        return AuthService.paraResponse(repository.save(u));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest request) {
        Usuario u = obter(id);
        String email = request.email().trim().toLowerCase();
        if (!u.getEmail().equalsIgnoreCase(email) && repository.existsByEmailIgnoreCase(email)) {
            throw NegocioException.conflito("Já existe usuário com este email");
        }
        aplicar(u, request, email);
        if (request.senha() != null && !request.senha().isBlank()) {
            u.setSenhaHash(passwordEncoder.encode(request.senha()));
        }
        return AuthService.paraResponse(repository.save(u));
    }

    @Transactional
    public void desativar(Long id) {
        Usuario u = obter(id);
        if (u.getId().equals(usuarioLogado.atual().getId())) {
            throw NegocioException.regra("Você não pode desativar o próprio usuário");
        }
        u.setStatus(StatusRegistro.INATIVO);
        repository.save(u);
    }

    private void aplicar(Usuario u, UsuarioRequest r, String email) {
        u.setNome(r.nome().trim());
        u.setEmail(email);
        u.setPerfil(r.perfil());
        u.setTelefone(r.telefone());
        u.setEndereco(r.endereco());
        if (r.status() != null) u.setStatus(r.status());
    }

    private Usuario obter(Long id) {
        return repository.findById(id).orElseThrow(() -> NegocioException.naoEncontrado("Usuário", id));
    }
}
