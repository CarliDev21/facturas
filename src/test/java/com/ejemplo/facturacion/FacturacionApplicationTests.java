package com.ejemplo.facturacion;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;


import com.ejemplo.facturacion.services.FacturaService;
import com.ejemplo.facturacion.valueobjects.Factura;
import com.ejemplo.facturacion.valueobjects.Orden;

@SpringBootTest
class FacturacionApplicationTests {

	private FacturaService facturaService;

	@BeforeEach
	void setUp() {
		facturaService = new FacturaService();
		ReflectionTestUtils.setField(facturaService, "autoReferencia", facturaService);
		facturaService.setFacturas(new ConcurrentHashMap<>());
	}

	@Test
	void debeGenerarFactura() throws Exception {
		Orden orden = new Orden();
		orden.setArticulos(new ArrayList<>());

		Factura factura = facturaService.generarFactura(orden);

		assertNotNull(factura);
		assertNotNull(factura.getId());
	}

	@Test
	void debeIniciarFacturaAsincrona() throws Exception {
		Orden orden = new Orden();
		orden.setArticulos(new ArrayList<>());

		String id = facturaService.iniciarFacturaAsincrona(orden);

		assertNotNull(id);
	}

	@Test
	void debeCambiarEstadoFacturaAsync() throws Exception {
		Orden orden = new Orden();
		orden.setArticulos(new ArrayList<>());

		String id = facturaService.iniciarFacturaAsincrona(orden);

		
		Optional<Factura> factura = facturaService.obtenerFacturaAsincrona(id);
		assertNotNull(factura);

		
		Thread.sleep(6000);

		factura = facturaService.obtenerFacturaAsincrona(id);

		assertTrue(factura.isPresent());
	}

	@Test
	void debeRetornarNullSiNoExiste() {
		Optional<Factura> factura = facturaService.obtenerFacturaAsincrona("no-existe");

		assertNull(factura);
	}
}
