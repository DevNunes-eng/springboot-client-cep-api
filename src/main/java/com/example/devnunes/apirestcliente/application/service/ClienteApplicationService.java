package com.example.devnunes.apirestcliente.application.service;

import com.example.devnunes.apirestcliente.application.dto.ClienteRequestDTO;
import com.example.devnunes.apirestcliente.application.dto.ClienteResponseDTO;
import com.example.devnunes.apirestcliente.application.mapper.ClienteMapper;
import com.example.devnunes.apirestcliente.domain.model.Cliente;
import com.example.devnunes.apirestcliente.domain.model.Endereco;
import com.example.devnunes.apirestcliente.domain.repository.ClienteRepository;
import com.example.devnunes.apirestcliente.domain.repository.EnderecoRepository;
import com.example.devnunes.apirestcliente.domain.service.ViaCepService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteApplicationService {

    private final ClienteRepository clienteRepository;
    private final EnderecoRepository enderecoRepository;
    private final ViaCepService viaCepService;
    private final ClienteMapper mapper;

    public List<ClienteResponseDTO> buscarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(mapper::toResponseDto)
                .toList();
    }

    public Optional<ClienteResponseDTO> buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .map(mapper::toResponseDto);
    }

    public ClienteResponseDTO inserir(ClienteRequestDTO request) {
        Endereco endereco = obterOuConsultarEndereco(request.cep());
        Cliente cliente = Cliente.builder()
                .nome(request.nome())
                .endereco(endereco)
                .build();
        return mapper.toResponseDto(clienteRepository.save(cliente));
    }

    public Optional<ClienteResponseDTO> atualizar(Long id, ClienteRequestDTO request) {
        return clienteRepository.findById(id).map(existente -> {
            Endereco endereco = obterOuConsultarEndereco(request.cep());
            existente.setNome(request.nome());
            existente.setEndereco(endereco);
            return mapper.toResponseDto(clienteRepository.save(existente));
        });
    }

    public void deletar(Long id) {
        clienteRepository.deleteById(id);
    }

    private Endereco obterOuConsultarEndereco(String cep) {
        return enderecoRepository.findByCep(cep).orElseGet(() -> {
            Endereco novoEndereco = viaCepService.consultarCep(cep);
            return enderecoRepository.save(novoEndereco);
        });
    }
}
