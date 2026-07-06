package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.modelo.Usuario;
import com.example.BIK_PAPAS20.repository.UsuarioRepository;
import com.example.BIK_PAPAS20.service.UsuarioService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioServiceImpl implements UsuarioService, UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Usuario guardarUsuario(Usuario usuario) {
        String pwd = usuario.getPassword();
        if (pwd != null && !pwd.matches("^\\$2[aby]\\$.{56}$")) {
            usuario.setPassword(passwordEncoder.encode(pwd));
        }
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional
    public void eliminar(Long idUsuario) {
        usuarioRepository.deleteById(idUsuario);
    }

    @Override
    @Transactional(readOnly = true)  // <-- transacción activa para que el JOIN FETCH funcione
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        String nombreRol = usuario.getRol().getNombre()
                .toUpperCase(Locale.ROOT)
                .replace(" ", "_");

        return User.withUsername(usuario.getUsername())
                .password(usuario.getPassword())
                .roles(nombreRol)
                .build();
    }
}