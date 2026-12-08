package br.com.comandadigital.service;

import br.com.comandadigital.exception.NegocioException;
import br.com.comandadigital.model.Usuario;
import br.com.comandadigital.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioLogadoService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioLogadoService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario atual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new NegocioException(HttpStatus.UNAUTHORIZED, "Não autenticado");
        }
        return usuarioRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "Não autenticado"));
    }
}
