package com.tarea;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CompraController {

    // "Base de datos" simulada: número de tarjeta -> saldo disponible
    private static final Map<String, Double> SALDOS = new ConcurrentHashMap<>();
    static {
        SALDOS.put("123456789", 5000.0);   // con fondos
        SALDOS.put("987654321", 10.0);     // sin fondos suficientes
    }

    // Catálogo simulado: id_producto -> precio unitario
    private static final Map<Integer, Double> PRODUCTOS = Map.of(
            101, 250.0,
            102, 100.0
    );

    public record PagoRequest(String numero_tarjeta, double monto, String nombre, String codigo_CVV) {}

    public record CompraRequest(int id_producto, double precio, int numero_productos, double total) {}

    /** boolean Pagar(numero_tarjeta, monto, nombre, codigo_CVV) */
    @PostMapping("/pagar")
    public boolean pagar(@RequestBody PagoRequest r) {
        if (r.numero_tarjeta() == null || !r.numero_tarjeta().matches("\\d{9,19}")) return false;
        if (r.nombre() == null || r.nombre().isBlank()) return false;
        if (r.codigo_CVV() == null || !r.codigo_CVV().matches("\\d{3,4}")) return false;
        if (r.monto() <= 0) return false;

        // synchronized para evitar descuentos simultáneos sobre el mismo saldo
        synchronized (SALDOS) {
            Double saldo = SALDOS.get(r.numero_tarjeta());
            if (saldo == null || saldo < r.monto()) return false;
            SALDOS.put(r.numero_tarjeta(), saldo - r.monto());
            return true;
        }
    }

    /** boolean Comprar(id_producto, precio, numero_productos, total) */
    @PostMapping("/comprar")
    public boolean comprar(@RequestBody CompraRequest r) {
        Double precioReal = PRODUCTOS.get(r.id_producto());
        if (precioReal == null) return false;                      // producto no existe
        if (r.numero_productos() <= 0) return false;               // cantidad inválida
        if (Double.compare(r.precio(), precioReal) != 0) return false; // precio no coincide
        return Double.compare(r.precio() * r.numero_productos(), r.total()) == 0; // total correcto
    }
}