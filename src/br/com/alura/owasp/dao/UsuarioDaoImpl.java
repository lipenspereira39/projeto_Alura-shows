package br.com.alura.owasp.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Repository;

import br.com.alura.owasp.model.Usuario;
import br.com.alura.owasp.util.ConnectionFactory;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceException;
import javax.persistence.TypedQuery;

@Repository
public class UsuarioDaoImpl implements UsuarioDao {

@PersistenceContext
private EntityManager manager;
	public void salva(Usuario usuario) {
		try {
			transformaASenhaDoUsuarioEmHash(usuario);
			manager.persist(usuario);
		} catch (PersistenceException e) {
			throw new IllegalStateException("Erro ao salvar o usuário: " + e.getMessage(), e);
		}
	}

	private static void transformaASenhaDoUsuarioEmHash(Usuario usuario) {
		String salto = BCrypt.gensalt(12);
		String senhaHashed = BCrypt.hashpw(usuario.getSenha(), salto);
		usuario.setSenha(senhaHashed);
	}

	@Override
	public Usuario procuraUsuario(Usuario usuario) {
		try {
			validaEntradaUsuario(usuario);
			TypedQuery<Usuario> query = manager.createQuery("select u from Usuario u where u.email= :email", Usuario.class);
			query.setParameter("email", usuario.getEmail());
			Usuario usuarioRetornado = query.getResultList().stream().findFirst().orElse(null);

			if (usuarioRetornado == null) {
				throw new IllegalArgumentException("Usuário não encontrado.");
			}

			if (!validaASenhaDoUsuarioComHashDoBanco(usuario, usuarioRetornado)) {
				throw new IllegalArgumentException("Senha inválida.");
			}

			return usuarioRetornado;
		} catch (PersistenceException e) {
		}
        return usuario;
    }
	private boolean validaASenhaDoUsuarioComHashDoBanco(Usuario usuario, Usuario usuarioRetornado) {
		if (usuarioRetornado == null || usuarioRetornado.getSenha() == null) {
			return false; // Retorna falso se o usuário ou o hash não for encontrado
		}

		// Verifica se o hash segue o formato esperado pelo BCrypt
		if (!usuarioRetornado.getSenha().startsWith("$2a$") && !usuarioRetornado.getSenha().startsWith("$2b$")) {
			throw new IllegalArgumentException("Hash de senha inválido ou corrompido.");
		}

		// Verifica se a senha fornecida corresponde ao hash armazenado no banco
		return BCrypt.checkpw(usuario.getSenha(), usuarioRetornado.getSenha());
	}

	private void validaEntradaUsuario(Usuario usuario) {
		if (usuario == null || usuario.getEmail() == null || usuario.getEmail().isEmpty()) {
			throw new IllegalArgumentException("E-mail do usuário não pode ser nulo ou vazio.");
		}
		if (usuario.getSenha() == null || usuario.getSenha().isEmpty()) {
			throw new IllegalArgumentException("Senha do usuário não pode ser nula ou vazia.");
		}
	}
}
