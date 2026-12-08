package br.com.comandadigital.service;

import br.com.comandadigital.dto.AuthDTOs.*;
import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.Perfil;
import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.model.Usuario;
import br.com.comandadigital.repository.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(u -> u.getStatus() == StatusRegistro.ATIVO)
                .filter(u -> passwordEncoder.matches(request.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new BadCredentialsException("Email ou senha inválidos"));
        return new LoginResponse(jwtService.gerarToken(usuario), "Bearer",
                jwtService.getExpiracaoSegundos(), paraResponse(usuario));
    }

    /** Cadastro público: sempre perfil CLIENTE (RF-039). Email único -> 409 (RN10). */
    @Transactional
    public LoginResponse registrarCliente(RegistroClienteRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw NegocioException.conflito("Já existe usuário com este email");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        usuario.setPerfil(Perfil.CLIENTE);
        usuario.setTelefone(request.telefone());
        usuario.setEndereco(request.endereco());
        usuarioRepository.save(usuario);
        return new LoginResponse(jwtService.gerarToken(usuario), "Bearer",
                jwtService.getExpiracaoSegundos(), paraResponse(usuario));
    }

    public static UsuarioResponse paraResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(),
                u.getTelefone(), u.getEndereco(), u.getStatus(), u.getCreatedAt());
    }
}
