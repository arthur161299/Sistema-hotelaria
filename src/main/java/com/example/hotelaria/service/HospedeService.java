package com.example.hotelaria.service;

import com.example.hotelaria.dto.HospedeDTO;
import com.example.hotelaria.model.Hospede;
import com.example.hotelaria.repository.HospedeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Camada de serviço com as regras de negócio para gerenciamento de hóspedes.
 */
@Service
@RequiredArgsConstructor
public class HospedeService {

    private final HospedeRepository hospedeRepository;

    @Transactional(readOnly = true)
    public List<HospedeDTO> listarTodos() {
        return hospedeRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public HospedeDTO buscarPorId(Long id) {
        Hospede hospede = buscarEntidadePorId(id);
        return toDTO(hospede);
    }

    @Transactional(readOnly = true)
    public HospedeDTO buscarPorCpf(String cpf) {
        String cpfLimpo = normalizarCpf(cpf);
        Hospede hospede = hospedeRepository.findByCpf(cpfLimpo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hóspede não encontrado"));
        return toDTO(hospede);
    }

    @Transactional
    public HospedeDTO cadastrar(HospedeDTO dto) {
        String cpfLimpo = normalizarCpf(dto.getCpf());
        String emailLimpo = normalizarEmail(dto.getEmail());

        if (!validarCpf(cpfLimpo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
        }
        if (hospedeRepository.existsByCpf(cpfLimpo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
        }
        if (hospedeRepository.existsByEmail(emailLimpo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        Hospede hospede = new Hospede();
        hospede.setNome(dto.getNome().trim());
        hospede.setCpf(cpfLimpo);
        hospede.setEmail(emailLimpo);
        hospede.setTelefone(dto.getTelefone().trim());

        return toDTO(hospedeRepository.save(hospede));
    }

    @Transactional
    public HospedeDTO atualizar(Long id, HospedeDTO dto) {
        Hospede hospede = buscarEntidadePorId(id);
        String cpfLimpo = normalizarCpf(dto.getCpf());
        String emailLimpo = normalizarEmail(dto.getEmail());

        if (!validarCpf(cpfLimpo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF inválido");
        }
        if (!hospede.getCpf().equals(cpfLimpo) && hospedeRepository.existsByCpf(cpfLimpo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
        }
        if (!hospede.getEmail().equalsIgnoreCase(emailLimpo) && hospedeRepository.existsByEmail(emailLimpo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        hospede.setNome(dto.getNome().trim());
        hospede.setCpf(cpfLimpo);
        hospede.setEmail(emailLimpo);
        hospede.setTelefone(dto.getTelefone().trim());

        return toDTO(hospedeRepository.save(hospede));
    }

    @Transactional
    public void excluir(Long id) {
        if (!hospedeRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Hóspede não encontrado");
        }
        hospedeRepository.deleteById(id);
    }

    private Hospede buscarEntidadePorId(Long id) {
        return hospedeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hóspede não encontrado"));
    }

    private HospedeDTO toDTO(Hospede hospede) {
        return new HospedeDTO(
                hospede.getId(),
                hospede.getNome(),
                hospede.getCpf(),
                hospede.getEmail(),
                hospede.getTelefone()
        );
    }

    private String normalizarCpf(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("\\D", "");
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private boolean validarCpf(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        int primeiroDigito = calcularDigitoCpf(cpf, 9, 10);
        int segundoDigito = calcularDigitoCpf(cpf, 10, 11);
        return primeiroDigito == (cpf.charAt(9) - '0')
                && segundoDigito == (cpf.charAt(10) - '0');
    }

    private int calcularDigitoCpf(String cpf, int tamanho, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (cpf.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
