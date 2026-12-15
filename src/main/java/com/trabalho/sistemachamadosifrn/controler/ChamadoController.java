
package com.trabalho.sistemachamadosifrn.controler;

import com.trabalho.sistemachamadosifrn.dto.request.CriarChamadoRequest;
import com.trabalho.sistemachamadosifrn.dto.request.InteracaoRequest;
import com.trabalho.sistemachamadosifrn.dto.request.ResolverChamadoRequest;
import com.trabalho.sistemachamadosifrn.dto.response.ChamadoResponse;
import com.trabalho.sistemachamadosifrn.dto.response.InteracaoResponse;
import com.trabalho.sistemachamadosifrn.mapper.ChamadoMapper;
import com.trabalho.sistemachamadosifrn.mapper.InteracaoMapper;
import com.trabalho.sistemachamadosifrn.model.Chamado;
import com.trabalho.sistemachamadosifrn.model.Interacao;
import com.trabalho.sistemachamadosifrn.model.Usuario;
import com.trabalho.sistemachamadosifrn.model.enums.Prioridade;
import com.trabalho.sistemachamadosifrn.model.enums.StatusChamado;
import com.trabalho.sistemachamadosifrn.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService chamadoService;
    private final ChamadoMapper chamadoMapper;
    private final InteracaoMapper interacaoMapper;

    public ChamadoController(
            ChamadoService chamadoService,
            ChamadoMapper chamadoMapper,
            InteracaoMapper interacaoMapper) {

        this.chamadoService = chamadoService;
        this.chamadoMapper = chamadoMapper;
        this.interacaoMapper = interacaoMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<ChamadoResponse> criar(
            @Valid @RequestBody CriarChamadoRequest request,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        Chamado chamado = chamadoService.criar(
                request, usuarioAutenticado);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(chamadoMapper.toResponse(chamado));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SOLICITANTE', 'TECNICO')")
    public ResponseEntity<Page<ChamadoResponse>> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) Prioridade prioridade,
            @RequestParam(required = false) Long setorId,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long solicitanteId,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dataInicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dataFim,
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        Page<ChamadoResponse> chamados =
                chamadoService.listarFiltrados(
                        status,
                        prioridade,
                        setorId,
                        categoriaId,
                        solicitanteId,
                        tecnicoId,
                        dataInicio,
                        dataFim,
                        pageable,
                        usuarioAutenticado
                ).map(chamadoMapper::toResponse);

        return ResponseEntity.ok(chamados);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SOLICITANTE', 'TECNICO')")
    public ResponseEntity<ChamadoResponse> buscarPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        return ResponseEntity.ok(
                chamadoMapper.toResponse(
                        chamadoService.buscarPorId(
                                id, usuarioAutenticado)));
    }

    @PatchMapping("/{id}/assumir")
    @PreAuthorize("hasRole('TECNICO')")
    public ResponseEntity<ChamadoResponse> assumir(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        return ResponseEntity.ok(
                chamadoMapper.toResponse(
                        chamadoService.assumir(
                                id, usuarioAutenticado)));
    }

    @PatchMapping("/{id}/resolver")
    @PreAuthorize("hasRole('TECNICO')")
    public ResponseEntity<ChamadoResponse> resolver(
            @PathVariable Long id,
            @Valid @RequestBody ResolverChamadoRequest request,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        return ResponseEntity.ok(
                chamadoMapper.toResponse(
                        chamadoService.resolver(
                                id, request, usuarioAutenticado)));
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<ChamadoResponse> cancelar(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        return ResponseEntity.ok(
                chamadoMapper.toResponse(
                        chamadoService.cancelar(
                                id, usuarioAutenticado)));
    }

    @PostMapping("/{id}/interacoes")
    @PreAuthorize("hasAnyRole('SOLICITANTE', 'TECNICO')")
    public ResponseEntity<InteracaoResponse> interagir(
            @PathVariable Long id,
            @Valid @RequestBody InteracaoRequest request,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        Interacao interacao =
                chamadoService.interagir(
                        id, request, usuarioAutenticado);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(interacaoMapper.toResponse(interacao));
    }

    @GetMapping("/{id}/interacoes")
    @PreAuthorize("hasAnyRole('ADMIN', 'SOLICITANTE', 'TECNICO')")
    public ResponseEntity<java.util.List<InteracaoResponse>> listarInteracoes(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuarioAutenticado) {

        return ResponseEntity.ok(
                chamadoService.listarInteracoes(id, usuarioAutenticado)
                        .stream()
                        .map(interacaoMapper::toResponse)
                        .toList()
        );
    }
}
