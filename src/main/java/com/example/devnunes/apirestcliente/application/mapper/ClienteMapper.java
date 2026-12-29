package com.example.devnunes.apirestcliente.application.mapper;

import com.example.devnunes.apirestcliente.application.dto.ClienteResponseDTO;
import com.example.devnunes.apirestcliente.application.dto.EnderecoDTO;
import com.example.devnunes.apirestcliente.domain.model.Cliente;
import com.example.devnunes.apirestcliente.domain.model.Endereco;
import com.example.devnunes.apirestcliente.entity.ClienteEntity;
import com.example.devnunes.apirestcliente.entity.EnderecoEntity;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Endereco toDomain(EnderecoDTO dto) {
        if (dto == null) return null;
        return Endereco.builder()
                .cep(dto.cep())
                .logradouro(dto.logradouro())
                .complemento(dto.complemento())
                .bairro(dto.bairro())
                .localidade(dto.localidade())
                .uf(dto.uf())
                .ibge(dto.ibge())
                .gia(dto.gia())
                .ddd(dto.ddd())
                .siafi(dto.siafi())
                .build();
    }

    public EnderecoDTO toDto(Endereco domain) {
        if (domain == null) return null;
        return new EnderecoDTO(
                domain.getCep(),
                domain.getLogradouro(),
                domain.getComplemento(),
                domain.getBairro(),
                domain.getLocalidade(),
                domain.getUf(),
                domain.getIbge(),
                domain.getGia(),
                domain.getDdd(),
                domain.getSiafi()
        );
    }

    public Endereco toDomain(EnderecoEntity entity) {
        if (entity == null) return null;
        return Endereco.builder()
                .cep(entity.getCep())
                .logradouro(entity.getLogradouro())
                .complemento(entity.getComplemento())
                .bairro(entity.getBairro())
                .localidade(entity.getLocalidade())
                .uf(entity.getUf())
                .ibge(entity.getIbge())
                .gia(entity.getGia())
                .ddd(entity.getDdd())
                .siafi(entity.getSiafi())
                .build();
    }

    public EnderecoEntity toEntity(Endereco domain) {
        if (domain == null) return null;
        return EnderecoEntity.builder()
                .cep(domain.getCep())
                .logradouro(domain.getLogradouro())
                .complemento(domain.getComplemento())
                .bairro(domain.getBairro())
                .localidade(domain.getLocalidade())
                .uf(domain.getUf())
                .ibge(domain.getIbge())
                .gia(domain.getGia())
                .ddd(domain.getDdd())
                .siafi(domain.getSiafi())
                .build();
    }

    public Cliente toDomain(ClienteEntity entity) {
        if (entity == null) return null;
        return Cliente.builder()
                .id(entity.getId())
                .nome(entity.getNome())
                .endereco(toDomain(entity.getEndereco()))
                .build();
    }

    public ClienteEntity toEntity(Cliente domain) {
        if (domain == null) return null;
        return ClienteEntity.builder()
                .id(domain.getId())
                .nome(domain.getNome())
                .endereco(toEntity(domain.getEndereco()))
                .build();
    }

    public ClienteResponseDTO toResponseDto(Cliente domain) {
        if (domain == null) return null;
        return new ClienteResponseDTO(
                domain.getId(),
                domain.getNome(),
                toDto(domain.getEndereco())
        );
    }
}
