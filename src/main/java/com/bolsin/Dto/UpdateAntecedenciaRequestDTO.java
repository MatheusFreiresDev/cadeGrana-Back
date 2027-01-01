package com.bolsin.Dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Até 28: assim o aviso nunca passa do mês seguinte, que é até onde as ocorrências são geradas
public record UpdateAntecedenciaRequestDTO(@NotNull @Min(0) @Max(28) Integer dias) {
}
