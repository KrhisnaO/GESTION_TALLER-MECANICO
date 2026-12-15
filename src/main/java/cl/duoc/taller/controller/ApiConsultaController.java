package cl.duoc.taller.controller;

import cl.duoc.taller.dto.Indicadores;
import cl.duoc.taller.dto.api.ClienteApi;
import cl.duoc.taller.dto.api.EstadoBaseDatos;
import cl.duoc.taller.dto.api.OrdenApi;
import cl.duoc.taller.dto.api.OrdenDetalleApi;
import cl.duoc.taller.dto.api.RepuestoApi;
import cl.duoc.taller.service.ConsultaApiService;
import cl.duoc.taller.service.IndicadoresService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiConsultaController {

    private final ConsultaApiService consultas;
    private final IndicadoresService indicadores;

    public ApiConsultaController(ConsultaApiService consultas, IndicadoresService indicadores) {
        this.consultas = consultas;
        this.indicadores = indicadores;
    }

    @GetMapping("/base-datos")
    public EstadoBaseDatos baseDatos() throws SQLException {
        return consultas.estadoBaseDatos();
    }

    @GetMapping("/ordenes")
    public List<OrdenApi> ordenes() {
        return consultas.ordenesAbiertas();
    }

    @GetMapping("/ordenes/{id}")
    public OrdenDetalleApi orden(@PathVariable Long id) {
        return consultas.orden(id);
    }

    @GetMapping("/clientes")
    public List<ClienteApi> clientes(@RequestParam(required = false) String q) {
        return consultas.clientes(q);
    }

    @GetMapping("/clientes/{id}")
    public ClienteApi cliente(@PathVariable Long id) {
        return consultas.cliente(id);
    }

    @GetMapping("/inventario")
    public List<RepuestoApi> inventario() {
        return consultas.inventario();
    }

    @GetMapping("/indicadores")
    public Indicadores indicadores(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return indicadores.calcular(desde, hasta);
    }
}
