import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * Teste de fumaça (smoke test) da API REST do TodoList.
 *
 * Não usa nenhuma biblioteca externa: só o HttpClient do Java 11+.
 * Pré-requisito: a aplicação precisa estar rodando (./gradlew bootRun) com o banco H2 em memória
 * VAZIO, pois o teste espera que o primeiro registro criado receba o id 1.
 *
 * Execução (Java 21 ou superior, a partir da pasta do projeto):
 *     java testes/ApiSmokeTest.java                       (usa http://localhost:8080)
 *     java testes/ApiSmokeTest.java http://localhost:8081 (se você mudou a porta)
 *
 * Saída: uma linha OK/FALHA por verificação; código de saída 0 se tudo passou, 1 caso contrário.
 */
public class ApiSmokeTest {

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static String base;
    private static int falhas = 0;
    private static int total = 0;

    public static void main(String[] args) throws Exception {
        base = (args.length > 0 ? args[0] : "http://localhost:8080").replaceAll("/+$", "") + "/tasks";

        // ---------- CREATE ----------
        Resp r = enviar("POST", base, "{\"titulo\":\"Estudar Spring Boot\",\"descricao\":\"Testar POST\",\"concluida\":false}");
        verificar("POST válido retorna 200", r.status == 200);
        verificar("POST devolve o id gerado (1)", r.corpo.contains("\"id\":1"));
        verificar("POST devolve os campos titulo/descricao/concluida",
                r.corpo.contains("\"titulo\":\"Estudar Spring Boot\"")
                        && r.corpo.contains("\"descricao\":\"Testar POST\"")
                        && r.corpo.contains("\"concluida\":false"));

        // ---------- VALIDAÇÃO ----------
        r = enviar("POST", base, "{\"titulo\":\"\",\"descricao\":\"x\"}");
        verificar("POST com título vazio retorna 400", r.status == 400);
        // Título vazio viola @NotBlank e @Size(min = 3) ao mesmo tempo; o handler guarda uma única mensagem por
        // campo e a ordem das violações não é garantida, então qualquer uma das duas é aceita.
        verificar("400 traz a mensagem de validação do título",
                r.corpo.contains("O título é obrigatório") || r.corpo.contains("entre 3 e 100"));

        r = enviar("POST", base, "{\"titulo\":\"ab\"}");
        verificar("POST com título de 2 letras retorna 400", r.status == 400);
        verificar("400 traz a mensagem de tamanho do título", r.corpo.contains("entre 3 e 100"));

        r = enviar("POST", base, "{\"titulo\":\"Valido\",\"descricao\":\"" + "x".repeat(256) + "\"}");
        verificar("POST com descrição de 256 caracteres retorna 400", r.status == 400);

        // ---------- READ ----------
        r = enviar("GET", base, null);
        verificar("GET /tasks retorna 200 com a lista", r.status == 200 && r.corpo.startsWith("[") && r.corpo.contains("Estudar Spring Boot"));

        r = enviar("GET", base + "/1", null);
        verificar("GET /tasks/1 retorna 200", r.status == 200 && r.corpo.contains("\"id\":1"));

        r = enviar("GET", base + "/9999", null);
        verificar("GET /tasks/9999 retorna 404", r.status == 404);

        // ---------- UPDATE ----------
        r = enviar("PUT", base + "/1", "{\"titulo\":\"Estudar Spring Boot\",\"descricao\":\"Atualizado via PUT\",\"concluida\":true}");
        verificar("PUT /tasks/1 retorna 200 e mantém o id",
                r.status == 200 && r.corpo.contains("\"id\":1") && r.corpo.contains("Atualizado via PUT") && r.corpo.contains("\"concluida\":true"));

        r = enviar("PUT", base + "/1", "{\"titulo\":\"\"}");
        verificar("PUT com título vazio retorna 400", r.status == 400);

        r = enviar("PUT", base + "/9999", "{\"titulo\":\"Qualquer\",\"concluida\":true}");
        verificar("PUT /tasks/9999 retorna 404", r.status == 404);

        // ---------- DTO: o cliente não controla o id ----------
        r = enviar("POST", base, "{\"id\":999,\"titulo\":\"Cliente tenta mandar o id\",\"descricao\":\"\"}");
        boolean idIgnorado = r.status == 200 && r.corpo.contains("\"id\":2");
        verificar("POST com 'id' no corpo: o servidor gera o id (2) e ignora o 999  [comportamento do DTO]"
                + (idIgnorado ? "" : "  (status " + r.status + ")"), idIgnorado);

        // ---------- DELETE ----------
        r = enviar("DELETE", base + "/1", null);
        verificar("DELETE /tasks/1 retorna 204", r.status == 204);

        r = enviar("GET", base + "/1", null);
        verificar("GET /tasks/1 depois do DELETE retorna 404", r.status == 404);

        r = enviar("DELETE", base + "/1", null);
        verificar("DELETE repetido retorna 404", r.status == 404);

        System.out.println();
        System.out.println(total + " verificações, " + falhas + " falha(s)");
        System.exit(falhas == 0 ? 0 : 1);
    }

    private record Resp(int status, String corpo) {}

    private static Resp enviar(String metodo, String url, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url));
        if (json == null) {
            b.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            b.header("Content-Type", "application/json; charset=UTF-8");
            b.method(metodo, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        }
        HttpResponse<String> resp = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new Resp(resp.statusCode(), resp.body());
    }

    private static void verificar(String descricao, boolean ok) {
        total++;
        if (!ok) falhas++;
        System.out.println((ok ? "OK    " : "FALHA ") + descricao);
    }
}
