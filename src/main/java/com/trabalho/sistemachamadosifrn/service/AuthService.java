package com.trabalho.sistemachamadosifrn.service;

import com.trabalho.sistemachamadosifrn.dto.request.LoginRequest;
import com.trabalho.sistemachamadosifrn.dto.request.RegistroRequest;
import com.trabalho.sistemachamadosifrn.dto.response.AuthResponse;
import com.trabalho.sistemachamadosifrn.model.enums.TipoUsuario;
import com.trabalho.sistemachamadosifrn.model.Usuario;
import com.trabalho.sistemachamadosifrn.repository.UsuarioRepository;
import com.trabalho.sistemachamadosifrn.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {

        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está cadastrado"
            );
        }

        if (usuarioRepository.existsByMatricula(request.getMatricula())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta matrícula já está cadastrada"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setMatricula(request.getMatricula());
        usuario.setSenha(passwordEncoder.encode(request.getSenha()));

        // Todo cadastro público será de solicitante.
        usuario.setTipo(TipoUsuario.SOLICITANTE);
        usuario.setSetor(null);

        usuario = usuarioRepository.save(usuario);

        String token = jwtService.generateToken(usuario);

        return criarResposta(usuario, token);
    }


    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getSenha()
                    )
            );

            Usuario usuario = (Usuario) authentication.getPrincipal();

            String token = jwtService.generateToken(usuario);

            return criarResposta(usuario, token);

        } catch (RuntimeException e) {
            System.out.println("========== ERRO NO LOGIN ==========");
            System.out.println("Tipo: " + e.getClass().getName());
            System.out.println("Mensagem: " + e.getMessage());
            e.printStackTrace();
            System.out.println("===================================");

            throw e;
        }
    }


    private AuthResponse criarResposta(Usuario usuario, String token) {

        return new AuthResponse(
                token,
                "Bearer",
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo().name()
        );
    }
}
