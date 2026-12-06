package br.com.girocerto.service;

import br.com.girocerto.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var usuario = usuarios.porNomeUsuario(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return User.withUsername(usuario.nomeUsuario())
                .password(usuario.senhaHash())
                .disabled(!usuario.ativo())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + usuario.perfil())))
                .build();
    }

    public void trocarSenha(String nomeUsuario, String senhaAtual, String novaSenha) {
        var usuario = usuarios.porNomeUsuario(nomeUsuario)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
        if (!encoder.matches(senhaAtual, usuario.senhaHash())) {
            throw new RegraNegocioException("A senha atual não confere.");
        }
        if (novaSenha == null || novaSenha.length() < 8) {
            throw new RegraNegocioException("A nova senha precisa ter no mínimo 8 caracteres.");
        }
        if (novaSenha.equals(senhaAtual)) {
            throw new RegraNegocioException("A nova senha deve ser diferente da atual.");
        }
        usuarios.atualizarSenha(usuario.id(), encoder.encode(novaSenha));
    }

    public long idDoUsuario(String nomeUsuario) {
        return usuarios.porNomeUsuario(nomeUsuario)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado.")).id();
    }
}
