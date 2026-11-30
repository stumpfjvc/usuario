package com.stumpfjvc.usuario.business;

import com.stumpfjvc.usuario.business.converter.UsuarioConverter;
import com.stumpfjvc.usuario.business.dto.EnderecoDTO;
import com.stumpfjvc.usuario.business.dto.TelefoneDTO;
import com.stumpfjvc.usuario.business.dto.UsuarioDTO;
import com.stumpfjvc.usuario.infrastructure.entity.Endereco;
import com.stumpfjvc.usuario.infrastructure.entity.Telefone;
import com.stumpfjvc.usuario.infrastructure.entity.Usuario;
import com.stumpfjvc.usuario.infrastructure.exceptions.ConflictException;
import com.stumpfjvc.usuario.infrastructure.exceptions.ResourceNotFoundException;
import com.stumpfjvc.usuario.infrastructure.repository.EnderecoRepository;
import com.stumpfjvc.usuario.infrastructure.repository.TelefoneRepository;
import com.stumpfjvc.usuario.infrastructure.repository.UsuarioRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final PasswordEncoder passwordEncoder;
    private final EnderecoRepository enderecoRepository;
    private final TelefoneRepository telefoneRepository;

    @Transactional
    public UsuarioDTO salvaUsuario(UsuarioDTO usuarioDTO){
        emailExiste(usuarioDTO.getEmail());
        usuarioDTO.setSenha(passwordEncoder.encode(usuarioDTO.getSenha()));
        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);
        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));
    }

    public void emailExiste(String email){
        try{
            boolean existe =  verificaEmailExistente(email);
            if(existe){
                throw new ConflictException("Email já cadastrado: " + email);
            }
        } catch (ConflictException e) {
            throw new ConflictException("Email já cadastrado: " + e.getCause());
        }
    }

    public boolean verificaEmailExistente(String email){
        return usuarioRepository.existsByEmail(email);
    }

    public UsuarioDTO buscarUsuarioPorEmail(String email, String emailLogado){
        verificaSeEhODono(emailLogado, email);
        try {

            return usuarioConverter.paraUsuarioDTO(
                    usuarioRepository.findByEmail(email).orElseThrow(() ->
                    new ResourceNotFoundException("Email não encontrado: " + email)));

        } catch (ResourceNotFoundException e){
            throw new ResourceNotFoundException("Email não encontrado" + email);
        }
    }

    @Transactional
    public void deletaUsuarioPorEmail(String email, String emailLogado){
        verificaSeEhODono(emailLogado, email);
        if (!usuarioRepository.existsByEmail(email)) {
            throw new ResourceNotFoundException("Email não encontrado: " + email);
        }
        usuarioRepository.deleteByEmail(email);
    }

    @Transactional
    public UsuarioDTO atualizaDadosUsuario(String emailLogado, UsuarioDTO dto){

        dto.setSenha(dto.getSenha() != null ? passwordEncoder.encode(dto.getSenha()) : null);
        Usuario usuarioEntity = usuarioRepository.findByEmail(emailLogado).orElseThrow(() ->
                new ResourceNotFoundException("Email não localizado"));

        if (dto.getEmail() != null && !dto.getEmail().equals(emailLogado)) {
            emailExiste(dto.getEmail());
        }

        Usuario usuario =  usuarioConverter.updateUsuario(dto, usuarioEntity);


        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));
    }

    @Transactional
    public EnderecoDTO atualizaEndereco(Long idEndereco, EnderecoDTO enderecoDTO, String emailLogado){
        Usuario logado = buscaUsuarioLogado(emailLogado);
        Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(() ->
                new ResourceNotFoundException("Id não encontrado" + idEndereco));

        if (!logado.getId().equals(entity.getUsuario_id())) {
            throw new AccessDeniedException("Acesso negado: este endereço não pertence a você");
        }

        Endereco endereco = usuarioConverter.updateEndereco(enderecoDTO, entity);
        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }

    @Transactional
    public TelefoneDTO atualizaTelefone(Long idTelefone, TelefoneDTO dto, String emailLogado){
        Usuario logado = buscaUsuarioLogado(emailLogado);
        Telefone entity =  telefoneRepository.findById(idTelefone).orElseThrow(()->
                new ResourceNotFoundException("Id não encontrado" + idTelefone));

        if (!logado.getId().equals(entity.getUsuario_id())) {
            throw new AccessDeniedException("Acesso negado: este telefone não pertence a você");
        }

        Telefone telefone = usuarioConverter.updateTelefone(dto, entity);
        return usuarioConverter.paraTelefonesDTO(telefoneRepository.save(telefone));
    }

    @Transactional
    public EnderecoDTO cadastraEndereco(String emailLogado, EnderecoDTO dto){

        Usuario usuario = usuarioRepository.findByEmail(emailLogado).orElseThrow(()->
                new ResourceNotFoundException("Email não localizado" + emailLogado));

        Endereco endereco =  usuarioConverter.paraEnderecoEntity(dto, usuario.getId());
        Endereco enderecoEntity =  enderecoRepository.save(endereco);
        return usuarioConverter.paraEnderecoDTO(enderecoEntity);
    }

    @Transactional
    public TelefoneDTO cadastraTelefone(String emailLogado, TelefoneDTO dto){

        Usuario usuario = usuarioRepository.findByEmail(emailLogado).orElseThrow(()->
                new ResourceNotFoundException("Email não localizado" + emailLogado));

        Telefone telefone =  usuarioConverter.paraTelefoneEntity(dto, usuario.getId());
        Telefone telefoneEntity =  telefoneRepository.save(telefone);
        return usuarioConverter.paraTelefonesDTO(telefoneEntity);
    }

    private void verificaSeEhODono(String emailLogado, String emailSolicitado){
        if (!emailLogado.equals(emailSolicitado)) {
            throw new AccessDeniedException("Acesso negado: você só pode acessar os seus próprios dados");
        }
    }

    private Usuario buscaUsuarioLogado(String emailLogado){
        return usuarioRepository.findByEmail(emailLogado).orElseThrow(() ->
                new ResourceNotFoundException("Usuário não encontrado: " + emailLogado));
    }


}
