package com.stumpfjvc.usuario.business.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class UsuarioDTO {

    @NotBlank(message = "O nome é obrigatório", groups = ValidacaoCadastro.class)
    private String nome;
    @NotBlank(message = "O e-mail é obrigatório", groups = ValidacaoCadastro.class)
    @Email(message = "E-mail inválido")
    private String email;
    @NotBlank(message = "A senha é obrigatória", groups = ValidacaoCadastro.class)
    @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;
    private List<EnderecoDTO> enderecos;
    private List<TelefoneDTO> telefones;


}