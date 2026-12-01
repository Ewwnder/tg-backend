package com.tg.avisaai.model.Usuario;

import java.util.List;
import java.util.Optional;

import com.tg.avisaai.model.valueobjects.CPF;
import com.tg.avisaai.model.valueobjects.Email;

public interface UsuarioRepository {

    void cadastrar(Usuario usuario) throws Exception;
    Usuario buscarPeloEmail(Email email);
    void atualizar(Usuario usuario);
    boolean existePeloEmail(Email email);
    boolean existePeloCPF(CPF cpf);
    Usuario buscarPeloCpf(CPF cpf);
    Usuario buscarPeloId(String id);
    Usuario buscarPeloEmailProvisorio(Email email);
    List<Usuario> buscarPelosIds(List<String> ids);
    List<Usuario> buscarTodosAdministradores();
}
