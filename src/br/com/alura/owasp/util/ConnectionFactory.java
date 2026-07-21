package br.com.alura.owasp.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionFactory {

	public Connection getConnection() {
		try {
			// Busca a senha guardada na variável de ambiente do sistema
			String DB_PASSWORD = System.getenv("DB_PASSWORD");

			// Caso a variável não esteja configurada, usa um fallback vazio ou gera aviso
			if (DB_PASSWORD == null) {
				DB_PASSWORD = ""; // Ou mantenha uma senha padrão de teste local
			}

			return DriverManager.getConnection(
					"jdbc:mysql://localhost:3306/owasp?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8",
					"root", DB_PASSWORD);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}

