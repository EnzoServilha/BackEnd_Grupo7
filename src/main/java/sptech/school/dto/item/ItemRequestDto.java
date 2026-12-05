package sptech.school.dto.item;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record ItemRequestDto(

        @NotBlank
        @Size(max = 50)
        String codigoInterno,

        @Size(max = 50)
        String marca,

        Integer ano,

        String descricao,

        @Size(max = 100)
        String localizacao,

        @Size(max = 20)
        String ncm,

        @Size(max = 20)
        String inscricaoNacional,

        LocalDateTime dataCadastro,

        List<Integer> codigosAssociadosIds,

        List<Integer> itensSimilaresIds
) {
}
