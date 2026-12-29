package com.example.devnunes.apirestcliente.infrastructure.client;

import com.example.devnunes.apirestcliente.application.dto.EnderecoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "viacep", url = "https://viacep.com.br/ws")
public interface ViaCepFeignClient {

    @GetMapping("/{cep}/json/")
    EnderecoDTO consultarCep(@PathVariable("cep") String cep);
}
