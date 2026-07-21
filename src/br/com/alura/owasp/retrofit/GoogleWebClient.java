package br.com.alura.owasp.retrofit;

import java.io.IOException;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

@Component
public class GoogleWebClient {

    public static final String SECRET = "6LdYd04tAAAAAH-cxKvsLsqRixxKSRkvSPg3vVwl";

    public boolean verifica(String recaptcha) throws IOException {
        Call<Resposta> token = new RetrofitInicializador().getGoogleService(SECRET, recaptcha);
        Response<Resposta> response = token.execute();


        if (!response.isSuccessful()) {
            throw new IllegalStateException("Erro HTTP: " + response.code() + " - " + response.message());
        }

        if (response.body() != null) {
            return response.body().isSuccess();
        } else {
            throw new IllegalStateException("Resposta do servidor é nula ou inválida.");
        }
    }
}
