package br.com.alura.owasp.retrofit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.Retrofit;

public class RetrofitInicializador {

    private static final String BASE_URL = "https://www.google.com/recaptcha/api/";

    private Retrofit retrofit;

    public RetrofitInicializador() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient.Builder client = new OkHttpClient.Builder();
        client.addInterceptor(interceptor);

        Retrofit.Builder builder = new Retrofit.Builder();
        builder.baseUrl(BASE_URL);
        builder.addConverterFactory(GsonConverterFactory.create());
        builder.client(client.build());
        retrofit = builder.build();
    }
    public Object getGetGoogleService() {
        return retrofit.create(GoogleService.class);
    }

    public Call<Resposta> getGoogleService(String secret, String response) {
        GoogleService googleService = retrofit.create(GoogleService.class);
        return googleService.enviaToken(secret, response);
    }
}
