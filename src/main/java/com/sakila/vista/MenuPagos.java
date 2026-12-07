package com.sakila.vista;

import com.sakila.controlers.CustomerController;
import com.sakila.controlers.PaymentController;
import com.sakila.data.DataException;
import com.sakila.models.Customer;
import com.sakila.models.Payment;
import com.sakila.util.Consola;

import java.math.BigDecimal;

/**
 * Menú de gestión de pagos y cobranzas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuPagos {

    private final PaymentController pagos;

    private final CustomerController clientes;

    public MenuPagos(PaymentController pagos, CustomerController clientes) {
        this.pagos = pagos;
        this.clientes = clientes;
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Pagos y cobranzas");
            Consola.info("1. Listar pagos");
            Consola.info("2. Registrar pago");
            Consola.info("3. Pagos por cliente");
            Consola.info("4. Total cobrado por cliente");
            Consola.info("5. Eliminar pago");
            Consola.info("0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        Consola.imprimirLista("Pagos", pagos.listar(), Payment.ENCABEZADOS);
                        break;
                    case 2:
                        registrar();
                        break;
                    case 3:
                        porCliente();
                        break;
                    case 4:
                        totalCliente();
                        break;
                    case 5:
                        eliminar();
                        break;
                    case 0:
                        salir = true;
                        break;
                    default:
                        Consola.error("Opción no válida.");
                        break;
                }
            } catch (DataException e) {
                Consola.error(e.getMessage());
            }
            if (!salir) {
                Consola.pausar();
            }
        }
    }

    private void registrar() throws DataException {
        Consola.imprimirLista("Clientes", clientes.listar(), Customer.ENCABEZADOS);
        int customerId = Consola.leerEntero("Id del cliente: ");
        int staffId = Consola.leerEnteroDefecto("Id del empleado que cobra", 1);
        Integer rentalId = Consola.leerEnteroOpcional(
                "Id de la renta (vacío = pago sin renta): ", null);
        BigDecimal monto = Consola.leerMonto("Monto del pago: ");
        Payment pago = pagos.registrar(customerId, staffId, rentalId, monto);
        Consola.exito("Pago registrado con id " + pago.getPaymentId() + ".");
    }

    private void porCliente() throws DataException {
        int customerId = Consola.leerEntero("Id del cliente: ");
        Consola.imprimirLista("Pagos del cliente " + customerId,
                pagos.porCliente(customerId), Payment.ENCABEZADOS);
    }

    private void totalCliente() throws DataException {
        int customerId = Consola.leerEntero("Id del cliente: ");
        Consola.info("Total cobrado al cliente " + customerId + ": "
                + pagos.totalDeCliente(customerId));
    }

    private void eliminar() throws DataException {
        int paymentId = Consola.leerEntero("Id del pago: ");
        if (!Consola.confirmar("¿Eliminar el pago " + paymentId + "?")) {
            return;
        }
        if (pagos.eliminar(paymentId)) {
            Consola.exito("Pago eliminado.");
        } else {
            Consola.error("No existe el pago con id " + paymentId + ".");
        }
    }
}
