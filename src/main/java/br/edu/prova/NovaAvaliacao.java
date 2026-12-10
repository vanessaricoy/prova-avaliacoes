package br.edu.prova;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NovaAvaliacao(
    @NotBlank @Size(max = 150) String autor,
    @NotBlank @Size(max = 4000) String conteudo,
    @NotNull @Min(1) @Max(5) Integer nota
) {}
