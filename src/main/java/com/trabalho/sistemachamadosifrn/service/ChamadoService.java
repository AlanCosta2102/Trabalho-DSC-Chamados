package com.trabalho.sistemachamadosifrn.service;

import com.trabalho.sistemachamadosifrn.dto.request.CriarChamadoRequest;
import com.trabalho.sistemachamadosifrn.dto.request.InteracaoRequest;
import com.trabalho.sistemachamadosifrn.dto.request.ResolverChamadoRequest;
import com.trabalho.sistemachamadosifrn.exception.RecursoNaoEncontradoException;
import com.trabalho.sistemachamadosifrn.exception.RegraNegocioException;
import com.trabalho.sistemachamadosifrn.mapper.ChamadoMapper;
import com.trabalho.sistemachamadosifrn.model.Categoria;
import com.trabalho.sistemachamadosifrn.model.Chamado;
import com.trabalho.sistemachamadosifrn.model.Interacao;
import com.trabalho.sistemachamadosifrn.model.Usuario;
import com.trabalho.sistemachamadosifrn.model.enums.Prioridade;
import com.trabalho.sistemachamadosifrn.model.enums.StatusChamado;
import com.trabalho.sistemachamadosifrn.model.enums.TipoUsuario;
import com.trabalho.sistemachamadosifrn.repository.CategoriaRepository;
import com.trabalho.sistemachamadosifrn.repository.ChamadoRepository;
import com.trabalho.sistemachamadosifrn.repository.ChamadoSpecifications;
import com.trabalho.sistemachamadosifrn.repository.InteracaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import java.time.LocalDateTime;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InteracaoRepository interacaoRepository;
    private final ChamadoMapper chamadoMapper;

    public ChamadoService(
            ChamadoRepository chamadoRepository,
            CategoriaRepository categoriaRepository,
            InteracaoRepository interacaoRepository,
            ChamadoMapper chamadoMapper) {

        this.chamadoRepository = chamadoRepository;
        this.categoriaRepository = categoriaRepository;
        this.interacaoRepository = interacaoRepository;
        this.chamadoMapper = chamadoMapper;
    }

    @Transactional(readOnly = true)
    public Page<Chamado> listar(
            Pageable pageable,
            Usuario usuarioAutenticado) {

        Specification<Chamado> acesso =
                filtroDeAcesso(usuarioAutenticado);

        Page<Chamado> chamados =
                chamadoRepository.findAll(acesso, pageable);

        chamados.forEach(this::inicializarRelacionamentos);

        return chamados;
    }

    @Transactional(readOnly = true)
    public Page<Chamado> listarFiltrados(
            StatusChamado status,
            Prioridade prioridade,
            Long setorId,
            Long categoriaId,
            Long solicitanteId,
            Long tecnicoId,
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            Pageable pageable,
            Usuario usuarioAutenticado) {

        Specification<Chamado> filtros =
                ChamadoSpecifications.porStatus(status)
                        .and(ChamadoSpecifications.porPrioridade(prioridade))
                        .and(ChamadoSpecifications.porSetor(setorId))
                        .and(ChamadoSpecifications.porCategoria(categoriaId))
                        .and(ChamadoSpecifications.porSolicitante(solicitanteId))
                        .and(ChamadoSpecifications.porTecnico(tecnicoId))
                        .and(ChamadoSpecifications.abertoApos(dataInicio))
                        .and(ChamadoSpecifications.abertoAntes(dataFim))
                        .and(filtroDeAcesso(usuarioAutenticado));

        Page<Chamado> chamados =
                chamadoRepository.findAll(filtros, pageable);

        chamados.forEach(this::inicializarRelacionamentos);

        return chamados;
    }

    @Transactional(readOnly = true)
    public Chamado buscarPorId(
            Long id,
            Usuario usuarioAutenticado) {

        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Chamado não encontrado: " + id));

        verificarAcesso(chamado, usuarioAutenticado);

        inicializarRelacionamentos(chamado);

        return chamado;
    }

    @Transactional
    public Chamado criar(
            CriarChamadoRequest request,
            Usuario usuarioAutenticado) {

        if (usuarioAutenticado.getTipo() != TipoUsuario.SOLICITANTE) {
            throw new AccessDeniedException(
                    "Somente solicitantes podem abrir chamados.");
        }

        Categoria categoria = categoriaRepository
                .findById(request.getCategoriaId())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Categoria não encontrada."));

        Chamado chamado = chamadoMapper.toEntity(request);

        chamado.setSolicitante(usuarioAutenticado);
        chamado.setCategoria(categoria);
        chamado.setStatus(StatusChamado.ABERTO);

        chamado.setPrioridade(
                request.getPrioridade() == null
                        ? Prioridade.MEDIA
                        : request.getPrioridade());

        chamado.setDataAbertura(LocalDateTime.now());

        Chamado chamadoSalvo = chamadoRepository.save(chamado);

        inicializarRelacionamentos(chamadoSalvo);

        return chamadoSalvo;
    }

    @Transactional
    public Chamado assumir(
            Long chamadoId,
            Usuario usuarioAutenticado) {

        Chamado chamado = buscarPorId(
                chamadoId, usuarioAutenticado);

        if (usuarioAutenticado.getTipo() != TipoUsuario.TECNICO) {
            throw new AccessDeniedException(
                    "Somente técnicos podem assumir chamados.");
        }

        verificarMesmoSetor(chamado, usuarioAutenticado);

        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new RegraNegocioException(
                    "Somente chamados ABERTOS podem ser assumidos.");
        }

        chamado.setTecnico(usuarioAutenticado);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);

        Chamado chamadoSalvo = chamadoRepository.save(chamado);

        inicializarRelacionamentos(chamadoSalvo);

        return chamadoSalvo;
    }

    @Transactional
    public Chamado resolver(
            Long chamadoId,
            ResolverChamadoRequest request,
            Usuario usuarioAutenticado) {

        Chamado chamado = buscarPorId(
                chamadoId, usuarioAutenticado);

        if (usuarioAutenticado.getTipo() != TipoUsuario.TECNICO) {
            throw new AccessDeniedException(
                    "Somente técnicos podem resolver chamados.");
        }

        verificarMesmoSetor(chamado, usuarioAutenticado);

        if (chamado.getStatus() != StatusChamado.EM_ATENDIMENTO) {
            throw new RegraNegocioException(
                    "Somente chamados EM_ATENDIMENTO podem ser resolvidos.");
        }

        if (chamado.getTecnico() == null
                || !chamado.getTecnico().getId()
                .equals(usuarioAutenticado.getId())) {

            throw new AccessDeniedException(
                    "Somente o técnico atribuído pode resolver o chamado.");
        }

        if (request.getSolucao() == null
                || request.getSolucao().isBlank()) {

            throw new RegraNegocioException(
                    "A solução do chamado é obrigatória.");
        }

        chamado.setSolucao(request.getSolucao());
        chamado.setStatus(StatusChamado.RESOLVIDO);
        chamado.setDataFechamento(LocalDateTime.now());

        Chamado chamadoSalvo = chamadoRepository.save(chamado);

        inicializarRelacionamentos(chamadoSalvo);

        return chamadoSalvo;
    }

    @Transactional
    public Chamado cancelar(
            Long chamadoId,
            Usuario usuarioAutenticado) {

        Chamado chamado = buscarPorId(
                chamadoId, usuarioAutenticado);

        if (usuarioAutenticado.getTipo() != TipoUsuario.SOLICITANTE
                || !chamado.getSolicitante().getId()
                .equals(usuarioAutenticado.getId())) {

            throw new AccessDeniedException(
                    "Somente o solicitante original pode cancelar o chamado.");
        }

        if (chamado.getStatus() != StatusChamado.ABERTO) {
            throw new RegraNegocioException(
                    "Somente chamados ABERTOS podem ser cancelados.");
        }

        chamado.setStatus(StatusChamado.CANCELADO);
        chamado.setDataFechamento(LocalDateTime.now());

        Chamado chamadoSalvo = chamadoRepository.save(chamado);

        inicializarRelacionamentos(chamadoSalvo);

        return chamadoSalvo;
    }

    @Transactional
    public Interacao interagir(
            Long chamadoId,
            InteracaoRequest request,
            Usuario usuarioAutenticado) {

        Chamado chamado = buscarPorId(
                chamadoId, usuarioAutenticado);

        if (chamado.getStatus() == StatusChamado.RESOLVIDO
                || chamado.getStatus() == StatusChamado.CANCELADO) {

            throw new RegraNegocioException(
                    "Chamados encerrados não aceitam novas interações.");
        }

        boolean ehSolicitante =
                chamado.getSolicitante().getId()
                        .equals(usuarioAutenticado.getId());

        boolean ehTecnicoAtribuido =
                usuarioAutenticado.getTipo() == TipoUsuario.TECNICO
                        && chamado.getTecnico() != null
                        && chamado.getTecnico().getId()
                        .equals(usuarioAutenticado.getId());

        if (!ehSolicitante && !ehTecnicoAtribuido) {
            throw new AccessDeniedException(
                    "Somente o solicitante ou o técnico atribuído "
                            + "podem interagir.");
        }

        if (request.getTexto() == null
                || request.getTexto().isBlank()) {

            throw new RegraNegocioException(
                    "O texto da interação é obrigatório.");
        }

        Interacao interacao = new Interacao();

        interacao.setTexto(request.getTexto());
        interacao.setDataHora(LocalDateTime.now());
        interacao.setChamado(chamado);
        interacao.setAutor(usuarioAutenticado);

        return interacaoRepository.save(interacao);
    }

    @Transactional(readOnly = true)
    public List<Interacao> listarInteracoes(
            Long chamadoId,
            Usuario usuarioAutenticado) {

        // Verifica se o usuário pode acessar o chamado.
        buscarPorId(chamadoId, usuarioAutenticado);

        // Retorna as interações em ordem cronológica.
        return interacaoRepository
                .findByChamadoIdOrderByDataHoraAsc(chamadoId);
    }

    private Specification<Chamado> filtroDeAcesso(
            Usuario usuarioAutenticado) {

        if (usuarioAutenticado == null) {
            throw new AccessDeniedException(
                    "Usuário não autenticado.");
        }

        if (usuarioAutenticado.getTipo() == TipoUsuario.ADMIN) {
            return (root, query, cb) -> cb.conjunction();
        }

        if (usuarioAutenticado.getTipo() == TipoUsuario.SOLICITANTE) {
            return (root, query, cb) ->
                    cb.equal(
                            root.get("solicitante").get("id"),
                            usuarioAutenticado.getId());
        }

        if (usuarioAutenticado.getTipo() == TipoUsuario.TECNICO) {

            if (usuarioAutenticado.getSetor() == null) {
                throw new AccessDeniedException(
                        "O técnico não possui setor cadastrado.");
            }

            return (root, query, cb) ->
                    cb.equal(
                            root.get("categoria")
                                    .get("setor")
                                    .get("id"),
                            usuarioAutenticado.getSetor().getId());
        }

        throw new AccessDeniedException(
                "Perfil sem permissão para acessar chamados.");
    }

    private void verificarAcesso(
            Chamado chamado,
            Usuario usuarioAutenticado) {

        if (usuarioAutenticado == null) {
            throw new AccessDeniedException(
                    "Usuário não autenticado.");
        }

        if (usuarioAutenticado.getTipo() == TipoUsuario.ADMIN) {
            return;
        }

        if (usuarioAutenticado.getTipo() == TipoUsuario.SOLICITANTE
                && chamado.getSolicitante().getId()
                .equals(usuarioAutenticado.getId())) {
            return;
        }

        if (usuarioAutenticado.getTipo() == TipoUsuario.TECNICO) {
            verificarMesmoSetor(chamado, usuarioAutenticado);
            return;
        }

        throw new AccessDeniedException(
                "Você não tem permissão para acessar este chamado.");
    }

    private void verificarMesmoSetor(
            Chamado chamado,
            Usuario tecnico) {

        if (tecnico.getSetor() == null
                || chamado.getCategoria().getSetor() == null
                || !tecnico.getSetor().getId().equals(
                chamado.getCategoria().getSetor().getId())) {

            throw new AccessDeniedException(
                    "O técnico só pode acessar chamados do próprio setor.");
        }
    }
    private void inicializarRelacionamentos(Chamado chamado) {

        if (chamado.getSolicitante() != null) {
            chamado.getSolicitante().getNome();
        }

        if (chamado.getCategoria() != null) {
            chamado.getCategoria().getNome();
            chamado.getCategoria().getId();

            if (chamado.getCategoria().getSetor() != null) {
                chamado.getCategoria().getSetor().getNome();
                chamado.getCategoria().getSetor().getSigla();
                chamado.getCategoria().getSetor().getId();
            }
        }

        if (chamado.getTecnico() != null) {
            chamado.getTecnico().getNome();
        }
    }
}
