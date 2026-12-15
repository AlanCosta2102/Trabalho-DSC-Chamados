package com.trabalho.sistemachamadosifrn.service;

import com.trabalho.sistemachamadosifrn.dto.request.CriarUsuarioRequest;
import com.trabalho.sistemachamadosifrn.exception.RecursoNaoEncontradoException;
import com.trabalho.sistemachamadosifrn.exception.RegraNegocioException;
import com.trabalho.sistemachamadosifrn.mapper.UsuarioMapper;
import com.trabalho.sistemachamadosifrn.model.Setor;
import com.trabalho.sistemachamadosifrn.model.Usuario;
import com.trabalho.sistemachamadosifrn.model.enums.TipoUsuario;
import com.trabalho.sistemachamadosifrn.repository.SetorRepository;
import com.trabalho.sistemachamadosifrn.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final SetorRepository setorRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            SetorRepository setorRepository,
            PasswordEncoder passwordEncoder,
            UsuarioMapper usuarioMapper) {

        this.usuarioRepository = usuarioRepository;
        this.setorRepository = setorRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioMapper = usuarioMapper;
    }

    public Page<Usuario> listar(Pageable pageable) {
        return usuarioRepository.findAll(pageable);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Usuário não encontrado: " + id));
    }

    @Transactional
    public Usuario criar(CriarUsuarioRequest request) {

        if (request.getTipo() != TipoUsuario.TECNICO) {
            throw new RegraNegocioException(
                    "Este cadastro permite apenas usuários do tipo TÉCNICO.");
        }

        if (request.getSenha() == null || request.getSenha().isBlank()) {
            throw new RegraNegocioException(
                    "A senha é obrigatória para cadastrar um usuário.");
        }

        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RegraNegocioException(
                    "Já existe um usuário cadastrado com esse e-mail.");
        }

        if (usuarioRepository.existsByMatricula(request.getMatricula())) {
            throw new RegraNegocioException(
                    "Já existe um usuário cadastrado com essa matrícula.");
        }

        Usuario usuario = usuarioMapper.toEntity(request);

        usuario.setSenha(passwordEncoder.encode(request.getSenha()));
        usuario.setAtivo(true);

        configurarSetor(usuario, request);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, CriarUsuarioRequest request) {

        Usuario usuario = buscarPorId(id);

        if (usuario.getTipo() != TipoUsuario.TECNICO) {
            throw new RegraNegocioException(
                    "Apenas usuários do tipo TÉCNICO podem ser editados por esta operação.");
        }

        if (request.getTipo() != TipoUsuario.TECNICO) {
            throw new RegraNegocioException(
                    "Não é permitido alterar o tipo do técnico.");
        }

        if (usuarioRepository.existsByEmailAndIdNot(
                request.getEmail(), id)) {
            throw new RegraNegocioException(
                    "O e-mail informado já pertence a outro usuário.");
        }

        if (usuarioRepository.existsByMatriculaAndIdNot(
                request.getMatricula(), id)) {
            throw new RegraNegocioException(
                    "A matrícula informada já pertence a outro usuário.");
        }

        usuarioMapper.updateEntity(request, usuario);

        if (request.getSenha() != null && !request.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(request.getSenha()));
        }

        configurarSetor(usuario, request);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario desativar(Long id) {

        Usuario usuario = buscarPorId(id);

        if (usuario.getTipo() != TipoUsuario.TECNICO) {
            throw new RegraNegocioException(
                    "Apenas usuários do tipo TÉCNICO podem ser desativados.");
        }

        if (!usuario.isAtivo()) {
            throw new RegraNegocioException(
                    "Este técnico já está desativado.");
        }

        usuario.setAtivo(false);

        return usuarioRepository.save(usuario);
    }

    private void configurarSetor(
            Usuario usuario,
            CriarUsuarioRequest request) {

        if (request.getTipo() == TipoUsuario.TECNICO) {

            if (request.getSetorId() == null) {
                throw new RegraNegocioException(
                        "Um técnico precisa estar associado a um setor.");
            }

            Setor setor = setorRepository.findById(request.getSetorId())
                    .orElseThrow(() ->
                            new RecursoNaoEncontradoException(
                                    "Setor não encontrado: "
                                            + request.getSetorId()));

            usuario.setSetor(setor);

        } else {
            usuario.setSetor(null);
        }
    }
}
