package br.com.comandadigital.config;

import br.com.comandadigital.model.StatusRegistro;
import br.com.comandadigital.repository.UsuarioRepository;
import br.com.comandadigital.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                String email = jwtService.validarEExtrair(header.substring(7)).getSubject();
                usuarioRepository.findByEmailIgnoreCase(email)
                        .filter(u -> u.getStatus() == StatusRegistro.ATIVO)
                        .ifPresent(usuario -> {
                            var auth = new UsernamePasswordAuthenticationToken(
                                    usuario.getEmail(), null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name())));
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        });
            } catch (Exception ex) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
