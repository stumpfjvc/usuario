package com.stumpfjvc.usuario.controller;

import com.stumpfjvc.usuario.business.UsuarioService;
import com.stumpfjvc.usuario.business.dto.EnderecoDTO;
import com.stumpfjvc.usuario.business.dto.TelefoneDTO;
import com.stumpfjvc.usuario.business.dto.UsuarioDTO;
import com.stumpfjvc.usuario.business.dto.ValidacaoCadastro;
import com.stumpfjvc.usuario.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.validation.annotation.Validated;
import com.stumpfjvc.usuario.business.dto.ValidacaoCadastro;

@RestController
@RequestMapping("/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<UsuarioDTO> salvaUsuario(
            @Validated({Default.class, ValidacaoCadastro.class}) @RequestBody UsuarioDTO usuarioDTO){
        return ResponseEntity.ok(usuarioService.salvaUsuario(usuarioDTO));
    }

    @PostMapping("/login")
    public String login(@RequestBody UsuarioDTO usuarioDTO){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(usuarioDTO.getEmail(),
                        usuarioDTO.getSenha())
        );
        return "Bearer " + jwtUtil.generateToken(authentication.getName());
    }

    @GetMapping
    public ResponseEntity<UsuarioDTO> buscaUsuarioPorEmail(@RequestParam("email") String email, Authentication authentication){
        return ResponseEntity.ok(usuarioService.buscarUsuarioPorEmail(email, authentication.getName()));
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deletaUsuarioPorEmail(@PathVariable String email, Authentication authentication){
        usuarioService.deletaUsuarioPorEmail(email, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping
    public ResponseEntity<UsuarioDTO> atualizaDadoUsuario(@Valid @RequestBody UsuarioDTO dto,
                                                          Authentication authentication){
        return ResponseEntity.ok(usuarioService.atualizaDadosUsuario(authentication.getName(), dto));
    }

    @PutMapping("/endereco")
    public ResponseEntity<EnderecoDTO> atualizaEndereco(@RequestBody EnderecoDTO dto,
                                                        @RequestParam("id") Long id,
                                                        Authentication authentication){
        return ResponseEntity.ok(usuarioService.atualizaEndereco(id, dto, authentication.getName()));
    }

    @PutMapping("/telefone")
    public ResponseEntity<TelefoneDTO> atualizaTelefone(@RequestBody TelefoneDTO dto,
                                                        @RequestParam("id") Long id,
                                                        Authentication authentication){
        return ResponseEntity.ok(usuarioService.atualizaTelefone(id, dto, authentication.getName()));
    }

    @PostMapping("/endereco")
    public ResponseEntity<EnderecoDTO> cadastraEndereco(@RequestBody EnderecoDTO dto,
                                                        Authentication authentication){
        return ResponseEntity.ok(usuarioService.cadastraEndereco(authentication.getName(), dto));
    }

    @PostMapping("/telefone")
    public ResponseEntity<TelefoneDTO> cadastraTelefone(@RequestBody TelefoneDTO dto,
                                                        Authentication authentication){
        return ResponseEntity.ok(usuarioService.cadastraTelefone(authentication.getName(), dto));
    }
}
