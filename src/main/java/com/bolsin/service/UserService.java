package com.bolsin.service;

import com.bolsin.Dto.LoginRequestDTO;
import com.bolsin.Dto.RegisterRequestDTO;
import com.bolsin.Dto.TokenResponseDTO;
import com.bolsin.Dto.UserResponseDTO;
import com.bolsin.entidades.User;
import com.bolsin.exception.ConflitoException;
import com.bolsin.exception.CredenciaisInvalidasException;
import com.bolsin.exception.RecursoNaoEncontradoException;
import com.bolsin.exception.RegraDeNegocioException;
import com.bolsin.repository.UserRepository;
import com.bolsin.security.LimiteLogin;
import com.bolsin.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final LimiteLogin limiteLogin;

    @Transactional
    public UserResponseDTO cadastrar(RegisterRequestDTO dto) {
        // Limite do BCrypt, contado em bytes e não em caracteres
        if (dto.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraDeNegocioException("A senha é longa demais.");
        }
        String email = normalizar(dto.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflitoException("Email já cadastrado.");
        }
        User user = new User();
        user.setNome(dto.nome());
        user.setEmail(email);
        user.setSenha(passwordEncoder.encode(dto.senha()));
        user.setRenda(dto.renda());
        return UserResponseDTO.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public TokenResponseDTO login(LoginRequestDTO dto) {
        String email = normalizar(dto.email());
        limiteLogin.tentar(email);
        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(dto.senha(), u.getSenha()))
                .orElseThrow(() -> new CredenciaisInvalidasException("Email ou senha inválidos."));
        limiteLogin.acertou(email);
        return new TokenResponseDTO(tokenService.gerar(user.getId()));
    }

    @Transactional(readOnly = true)
    public UserResponseDTO buscar(Long userId) {
        return UserResponseDTO.from(buscarEntidade(userId));
    }

    @Transactional
    public UserResponseDTO atualizarRenda(Long userId, BigDecimal renda) {
        User user = buscarEntidade(userId);
        user.setRenda(renda);
        return UserResponseDTO.from(user);
    }

    @Transactional
    public UserResponseDTO atualizarAntecedencia(Long userId, int dias) {
        User user = buscarEntidade(userId);
        user.setDiasAntecedencia(dias);
        return UserResponseDTO.from(user);
    }

    private User buscarEntidade(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    private static String normalizar(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
