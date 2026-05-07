package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.dtos.DadosCadastroUsuario;
import com.fluxbarbearia.api.dtos.UsuarioResponseDTO;
import com.fluxbarbearia.api.exceptions.EntidadeNaoEncontradaException;
import com.fluxbarbearia.api.exceptions.RegraNegocioException;
import com.fluxbarbearia.api.models.PerfilUsuario;
import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private static final char[] SENHA_TEMP_CARACTERES =
            ("ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789").toCharArray();

    private final SecureRandom secureRandom = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registro público: cria perfil {@link PerfilUsuario#CLIENTE}.
     */
    @Transactional
    public UsuarioResponseDTO registrar(DadosCadastroUsuario dados) {
        if (userRepository.findByEmail(dados.email()).isPresent()) {
            throw new RegraNegocioException("Já existe usuário cadastrado com este e-mail.");
        }
        User usuario = new User();
        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());
        usuario.setWhatsapp(dados.whatsapp());
        usuario.setPerfil(PerfilUsuario.CLIENTE);
        usuario.setAtivo(true);
        usuario.setSenha(dados.senha());
        return new UsuarioResponseDTO(salvar(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return userRepository.findAllByAtivoTrueOrderByNomeAsc().stream()
                .map(UsuarioResponseDTO::new)
                .toList();
    }

    /**
     * Persistência centralizada de {@link User}: novos usuários têm a senha em texto plano hasheada;
     * em atualização, troca a senha apenas quando um novo valor em texto plano for informado.
     */
    @Transactional
    public User salvar(User usuario) {
        if (usuario.getId() == null) {
            garantirEspecialidadePadraoBarbeiro(usuario);
            if (usuario.getAtivo() == null) {
                usuario.setAtivo(true);
            }
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
            return userRepository.save(usuario);
        }
        User existente = userRepository.findById(usuario.getId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário", usuario.getId()));
        existente.setNome(usuario.getNome());
        existente.setEmail(usuario.getEmail());
        existente.setWhatsapp(usuario.getWhatsapp());
        existente.setAniversario(usuario.getAniversario());
        existente.setPerfil(usuario.getPerfil());
        existente.setEspecialidade(usuario.getEspecialidade());
        garantirEspecialidadePadraoBarbeiro(existente);

        if (usuario.getSenha() != null && !usuario.getSenha().isBlank()) {
            existente.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }
        return userRepository.save(existente);
    }

    private static void garantirEspecialidadePadraoBarbeiro(User usuario) {
        if (usuario.getPerfil() == PerfilUsuario.BARBEIRO
                && (usuario.getEspecialidade() == null || usuario.getEspecialidade().isBlank())) {
            usuario.setEspecialidade("Barbeiro");
        }
    }

    /**
     * Recuperação: gera uma senha temporária aleatória, persiste já com BCrypt e registra em log o valor em texto puro (ambiente DEV).
     */
    @Transactional
    public void recuperarSenha(String email) {
        User usuario = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado para o e-mail informado."));

        String temp = gerarSenhaAleatoria(12);
        usuario.setSenha(passwordEncoder.encode(temp));
        userRepository.save(usuario);
        log.warn("[RECUPERAÇÃO DE SENHA] email={} nova_senha_temporaria_plaintext={}", usuario.getEmail(), temp);
    }

    private String gerarSenhaAleatoria(int tamanho) {
        StringBuilder sb = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) {
            sb.append(SENHA_TEMP_CARACTERES[secureRandom.nextInt(SENHA_TEMP_CARACTERES.length)]);
        }
        return sb.toString();
    }

    /**
     * Remoção lógica sempre (preserva vínculos e histórico de agendamentos).
     */
    @Transactional
    public void deletar(Long id) {
        User usuario = userRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário", id));
        usuario.setAtivo(false);
        userRepository.save(usuario);
    }
}
