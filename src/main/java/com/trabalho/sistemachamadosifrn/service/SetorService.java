package com.trabalho.sistemachamadosifrn.service;

import com.trabalho.sistemachamadosifrn.dto.request.CriarSetorRequest;
import com.trabalho.sistemachamadosifrn.dto.response.SetorResponse;
import com.trabalho.sistemachamadosifrn.exception.RecursoNaoEncontradoException;
import com.trabalho.sistemachamadosifrn.exception.RegraNegocioException;
import com.trabalho.sistemachamadosifrn.mapper.SetorMapper;
import com.trabalho.sistemachamadosifrn.model.Setor;
import com.trabalho.sistemachamadosifrn.repository.CategoriaRepository;
import com.trabalho.sistemachamadosifrn.repository.SetorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetorService {

    private final SetorRepository setorRepository;
    private final CategoriaRepository categoriaRepository;
    private final SetorMapper setorMapper;

    public SetorService(
            SetorRepository setorRepository,
            CategoriaRepository categoriaRepository,
            SetorMapper setorMapper) {
        this.setorRepository = setorRepository;
        this.categoriaRepository = categoriaRepository;
        this.setorMapper = setorMapper;
    }

    @Transactional(readOnly = true)
    public Page<SetorResponse> listar(Pageable pageable) {
        return setorRepository.findAll(pageable)
                .map(setorMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SetorResponse buscarPorId(Long id) {
        Setor setor = obterSetor(id);
        return setorMapper.toResponse(setor);
    }

    @Transactional
    public SetorResponse criar(CriarSetorRequest request) {
        if (setorRepository.existsBySigla(request.getSigla())) {
            throw new RegraNegocioException(
                    "Já existe um setor cadastrado com essa sigla.");
        }

        Setor setor = setorMapper.toEntity(request);

        Setor salvo = setorRepository.save(setor);

        return setorMapper.toResponse(salvo);
    }

    @Transactional
    public SetorResponse atualizar(
            Long id,
            CriarSetorRequest request) {

        Setor setor = obterSetor(id);

        if (setorRepository.existsBySiglaAndIdNot(
                request.getSigla(), id)) {
            throw new RegraNegocioException(
                    "A sigla informada já pertence a outro setor.");
        }

        setorMapper.updateEntity(request, setor);

        Setor atualizado = setorRepository.save(setor);

        return setorMapper.toResponse(atualizado);
    }

    @Transactional
    public void excluir(Long id) {
        Setor setor = obterSetor(id);

        if (categoriaRepository.existsBySetorId(id)) {
            throw new RegraNegocioException(
                    "Não é possível excluir um setor que possui categorias vinculadas.");
        }

        setorRepository.delete(setor);
    }

    private Setor obterSetor(Long id) {
        return setorRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Setor não encontrado: " + id));
    }
}
