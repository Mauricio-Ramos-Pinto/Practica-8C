import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Cliente {

    private static final String BASE = "http://localhost:8080/api";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    static boolean post(String ruta, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + ruta))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        return Boolean.parseBoolean(resp.body().trim());
    }

    static boolean pagar(String tarjeta, double monto, String nombre, String cvv) throws Exception {
        String json = String.format(java.util.Locale.US,
                "{\"numero_tarjeta\":\"%s\",\"monto\":%.2f,\"nombre\":\"%s\",\"codigo_CVV\":\"%s\"}",
                tarjeta, monto, nombre, cvv);
        return post("/pagar", json);
    }

    static boolean comprar(int idProducto, double precio, int cantidad, double total) throws Exception {
        String json = String.format(java.util.Locale.US,
                "{\"id_producto\":%d,\"precio\":%.2f,\"numero_productos\":%d,\"total\":%.2f}",
                idProducto, precio, cantidad, total);
        return post("/comprar", json);
    }

    public static void main(String[] args) throws Exception {
        boolean pago = pagar("123456789", 1000, "Juan Perez", "456");
        System.out.println(pago ? "TRANSACCION EXITOSA" : "FALLO LA TRANSACCION");

        boolean compra = comprar(101, 250, 4, 900);
        System.out.println(compra ? "COMPRA EXITOSA" : "FALLO LA COMPRA");
    }
}