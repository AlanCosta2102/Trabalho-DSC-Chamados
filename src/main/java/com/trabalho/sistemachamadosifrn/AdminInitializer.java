
package com.trabalho.sistemachamadosifrn;

import com.trabalho.sistemachamadosifrn.model.Usuario;
import com.trabalho.sistemachamadosifrn.model.enums.TipoUsuario;
import com.trabalho.sistemachamadosifrn.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner criarAdminInicial(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.nome:Administrador do Sistema}") String nome,
            @Value("${app.admin.email:admin@ifrn.edu.br}") String email,
            @Value("${app.admin.matricula:2026000}") String matricula,
            @Value("${app.admin.senha}") String senha,
            @Value("${ADMIN_RESET_PASSWORD:false}") boolean resetarSenha
    ) {
        return args -> {

            if (resetarSenha) {
                Usuario admin = usuarioRepository.findByEmail(email)
                        .orElseThrow(() -> new IllegalStateException(
                                "Administrador não encontrado para redefinição."
                        ));

                if (admin.getTipo() != TipoUsuario.ADMIN) {
                    throw new IllegalStateException(
                            "O usuário informado não possui perfil ADMIN."
                    );
                }

                admin.setSenha(passwordEncoder.encode(senha));
                usuarioRepository.save(admin);

                System.out.println("Senha do administrador redefinida com sucesso.");
                return;
            }

            if (usuarioRepository.existsByTipo(TipoUsuario.ADMIN)) {
                return;
            }

            if (usuarioRepository.existsByEmail(email)
                    || usuarioRepository.existsByMatricula(matricula)) {
                throw new IllegalStateException(
                        "O e-mail ou a matrícula configurados para o ADMIN "
                                + "já pertencem a outro usuário."
                );
            }

            Usuario admin = new Usuario();

            admin.setNome(nome);
            admin.setEmail(email);
            admin.setMatricula(matricula);
            admin.setSenha(passwordEncoder.encode(senha));
            admin.setTipo(TipoUsuario.ADMIN);
            admin.setSetor(null);

            usuarioRepository.save(admin);

            System.out.println("Administrador inicial criado com sucesso.");
        };
    }
}
