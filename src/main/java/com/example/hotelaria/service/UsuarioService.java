package com.example.hotelaria.service;

import com.example.hotelaria.dto.UsuarioDTO;
import com.example.hotelaria.model.Perfil;
import com.example.hotelaria.model.Usuario;
import com.example.hotelaria.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Camada de serviço para cadastro e gerenciamento de usuários e perfis de acesso.
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ObjectProvider<PasswordEncoder> passwordEncoderProvider;

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarPorPerfil(Perfil perfil) {
        return usuarioRepository.findByPerfil(perfil).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorId(Long id) {
        return toDTO(buscarEntidadePorId(id));
    }

    @Transactional
    public UsuarioDTO cadastrar(UsuarioDTO dto) {
        String emailLimpo = normalizarEmail(dto.getEmail());

        if (usuarioRepository.existsByEmail(emailLimpo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        if (dto.getSenha() == null || dto.getSenha().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha é obrigatória");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome().trim());
        usuario.setEmail(emailLimpo);
        usuario.setSenha(codificarSenha(dto.getSenha()));
        usuario.setPerfil(dto.getPerfil());
        usuario.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);

        return toDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioDTO dto) {
        Usuario usuario = buscarEntidadePorId(id);
        String emailLimpo = normalizarEmail(dto.getEmail());

        if (!usuario.getEmail().equalsIgnoreCase(emailLimpo) && usuarioRepository.existsByEmail(emailLimpo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        usuario.setNome(dto.getNome().trim());
        usuario.setEmail(emailLimpo);
        usuario.setPerfil(dto.getPerfil());
        if (dto.getAtivo() != null) {
            usuario.setAtivo(dto.getAtivo());
        }
        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            usuario.setSenha(codificarSenha(dto.getSenha()));
        }

        return toDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioDTO alterarPerfil(Long id, Perfil novoPerfil) {
        if (novoPerfil == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Perfil é obrigatório");
        }
        Usuario usuario = buscarEntidadePorId(id);
        usuario.setPerfil(novoPerfil);
        return toDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioDTO alterarStatus(Long id, boolean ativo) {
        Usuario usuario = buscarEntidadePorId(id);
        usuario.setAtivo(ativo);
        return toDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public void excluir(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    private Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    private String codificarSenha(String senha) {
        // Utiliza o PasswordEncoder quando configurado na camada de segurança (Pessoa 4).
        PasswordEncoder encoder = passwordEncoderProvider.getIfAvailable();
        return encoder != null ? encoder.encode(senha) : senha;
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private UsuarioDTO toDTO(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                null,
                usuario.getPerfil(),
                usuario.getAtivo()
        );
    }
}
