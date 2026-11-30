
package com.example.hotelaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.hotelaria.dto.HospedeDTO;
import com.example.hotelaria.service.HospedeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/hospedes")
public class HospedeController {

    private final HospedeService hospedeService;

    public HospedeController(HospedeService hospedeService) {
        this.hospedeService = hospedeService;
    }

    @GetMapping
    public List<HospedeDTO> listar() {
        return hospedeService.listarTodos();
    }

    @GetMapping("/{id}")
    public HospedeDTO buscarPorId(@PathVariable Long id) {
        return hospedeService.buscarPorId(id);
    }

    @GetMapping("/cpf/{cpf}")
    public HospedeDTO buscarPorCpf(@PathVariable String cpf) {
        return hospedeService.buscarPorCpf(cpf);
    }

    @PostMapping
    public ResponseEntity<HospedeDTO> cadastrar(
            @Valid @RequestBody HospedeDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hospedeService.cadastrar(dto));
    }

    @PutMapping("/{id}")
    public HospedeDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody HospedeDTO dto) {

        return hospedeService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        hospedeService.excluir(id);
    }
}
