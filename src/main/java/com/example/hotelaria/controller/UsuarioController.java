package com.example.hotelaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.hotelaria.dto.UsuarioDTO;
import com.example.hotelaria.model.Perfil;
import com.example.hotelaria.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioDTO> listar(@RequestParam(required = false) Perfil perfil) {
        return perfil == null
                ? usuarioService.listarTodos()
                : usuarioService.listarPorPerfil(perfil);
    }

    @GetMapping("/{id}")
    public UsuarioDTO buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> cadastrar(@Valid @RequestBody UsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.cadastrar(dto));
    }

    @PutMapping("/{id}")
    public UsuarioDTO atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioDTO dto) {
        return usuarioService.atualizar(id, dto);
    }

    @PatchMapping("/{id}/perfil")
    public UsuarioDTO alterarPerfil(@PathVariable Long id, @RequestParam Perfil perfil) {
        return usuarioService.alterarPerfil(id, perfil);
    }

    @PatchMapping("/{id}/status")
    public UsuarioDTO alterarStatus(@PathVariable Long id, @RequestParam boolean ativo) {
        return usuarioService.alterarStatus(id, ativo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
    }
}