package com.alura.litealura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResultadoLivrosDTO {
    private List<LivroDTO> results;

    public List<LivroDTO> getResults() { return results; }
}
