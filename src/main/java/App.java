import helpers.ConsoleHelper;
import modelo.Cliente;
import modelo.Cuenta;
import servicios.Servicio;
import servicios.ServicioImpl;

import java.io.Console;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class App {

    public static final int ALTA_CLIENTE = 1;
    public static final int ALTA_CUENTA = 2;
    public static final int LISTAR_CUENTAS = 3;
    public static final int OPERACION_CUENTAS = 4;
    public static final int TRANSFERENCIA = 5;
    public static final int SALDO_MEDIO = 6;
    public static final int SALIR = 0;

    public static int menu() {
        System.out.println("1.- ALTA CLIENTE");
        System.out.println("2.- ALTA CUENTA");
        System.out.println("3.- LISTAR CUENTAS");
        System.out.println("4.- OPERACION CUENTAS");
        System.out.println("5.- TRANSFERENCIA");
        System.out.println("6.- MEDIA SALDO POR CLIENTE");
        System.out.println("0.- SALIR");
        return ConsoleHelper.pedirEntero("Opcion", 0, 6);
    }

    public static void altaCliente() {
        try {
            Servicio servicio = new ServicioImpl();

            String dni = ConsoleHelper.pedirCadena("DNI del cliente: ");
            String nombre = ConsoleHelper.pedirCadena("Nombre del cliente: ");
            Cliente nuevoCliente = new Cliente(dni, nombre);

            servicio.altaCliente(nuevoCliente);

            System.out.println(nuevoCliente);
            System.out.println("Cliente dado de alta");
        } catch (SQLException ex) {
            System.out.println("Error dando de alta cliente: " + ex.getMessage());
        }
    }

    public static Cliente seleccionarCliente() throws SQLException {
        Servicio servicio = new ServicioImpl();
        Cliente clienteSeleccionado = null;
        List<Cliente> clientes = servicio.listarClientes();
        clientes.forEach(System.out::println);
        do {
            long id = ConsoleHelper.pedirEntero("Indica ID de cliente: ");
            clienteSeleccionado = clientes.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
            if (clienteSeleccionado == null) System.out.println("Cliente ID incorrecto.");
        } while (clienteSeleccionado == null);
        return clienteSeleccionado;
    }

    public static Cuenta seleccionarCuenta() throws SQLException {
        Servicio servicio = new ServicioImpl();
        Cuenta cuentaSeleccionada = null;
        List<Cuenta> cuentas = servicio.listarCuentas();
        cuentas.forEach(System.out::println);
        do {
            long id = ConsoleHelper.pedirEntero("Indica ID de cuenta: ");
            cuentaSeleccionada = cuentas.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
            if (cuentaSeleccionada == null) System.out.println("Cuenta ID incorrecto.");
        } while (cuentaSeleccionada == null);
        return cuentaSeleccionada;
    }

    public static void altaCuenta() {
        try {
            Servicio servicio = new ServicioImpl();

            Cliente clienteSeleccionado = seleccionarCliente();

            String iban = ConsoleHelper.pedirCadena("IBAN de nueva cuenta");
            Cuenta nuevaCuenta = new Cuenta(clienteSeleccionado, iban, LocalDate.now());

            servicio.altaCuenta(nuevaCuenta);

            System.out.println("Cuenta registrada.");
            System.out.println(nuevaCuenta);

        } catch (SQLException ex) {
            System.out.println("Error en alta cliente: " + ex.getMessage());
        }
    }

    public static void listarCuentas() {
        try {
            Servicio servicio = new ServicioImpl();
            List<Cuenta> cuentas = servicio.listarCuentas();
            if (!cuentas.isEmpty())
                cuentas.forEach(System.out::println);
            else System.out.println("No hay cuentas registradas");
        } catch (SQLException ex) {
            System.out.println("Error listando cuentas: " + ex.getMessage());
        }
    }

    public static void transferencia() {
        try {
            Servicio servicio = new ServicioImpl();

            List<Cuenta> cuentas = servicio.listarCuentas();
            if (cuentas.isEmpty()) {
                System.out.println("No hay cuentas registradas");
                return;
            }

            System.out.println("Selecciona cuenta de origen: ");
            Cuenta cuentaOrigen = seleccionarCuenta();
            Cuenta cuentaDestino = null;
            do {
                System.out.println("Selecciona cuenta destino: ");
                cuentaDestino = seleccionarCuenta();
                if ( cuentaOrigen.equals(cuentaDestino)) System.out.println("No pueden ser la misma cuenta: ");
            } while( cuentaOrigen.equals(cuentaDestino));

            float cantidad = ConsoleHelper.pedirDecimal("Indica cantidad transferencia: ", 0, 3000);

            servicio.transferencia(cuentaOrigen, cuentaDestino, cantidad);

            System.out.println("Transferencia completada");
            System.out.println("Cuenta Origen:");
            System.out.println(cuentaOrigen);
            System.out.println("Cuenta Destino: ");
            System.out.println(cuentaDestino);
            System.out.println("FIN");

        } catch (SQLException ex) {
            System.out.println("Error transfiriendo entre cuentas: " + ex.getMessage());
        }
    }

    public static void operacionCuentas() {
        try {
            Servicio servicio = new ServicioImpl();

            List<Cuenta> cuentas = servicio.listarCuentas();
            if (cuentas.isEmpty()) {
                System.out.println("No hay cuentas registradas");
                return;
            }

            Cuenta cuentaSeleccionada = seleccionarCuenta();

            int op = ConsoleHelper.pedirEntero("1.- INGRESO / 0.- RETIRADA: ", 0, 1);
            float saldo = ConsoleHelper.pedirDecimal("Saldo ", 0, 3000);
            if (op == 1)
                cuentaSeleccionada.ingresar(saldo);
            else
                cuentaSeleccionada.retirar(saldo);

            servicio.actualizarCuenta(cuentaSeleccionada);
            System.out.println("Cuenta actualizada:");
            System.out.println(cuentaSeleccionada);

        } catch (SQLException ex) {
            System.out.println("Error operando cuenta: " + ex.getMessage());
        }
    }

    public static void mediaSaldoCliente() {
        try {
            Servicio servicio = new ServicioImpl();
            Map<String, Double> totales = servicio.saldoMedioCliente();
            System.out.println("SALDO MEDIO POR CLIENTES: ");
            totales.forEach((nombre_cliente, recuento) -> {
                System.out.printf("%30s - %.2f€\n", nombre_cliente, recuento);
            });
        } catch (SQLException ex) {
            System.out.println("Error obteniendo saldos medios: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        int opcion;
        do {
            opcion = menu();
            if (opcion == ALTA_CLIENTE)
                altaCliente();
            else if (opcion == ALTA_CUENTA)
                altaCuenta();
            else if (opcion == LISTAR_CUENTAS)
                listarCuentas();
            else if (opcion == TRANSFERENCIA)
                transferencia();
            else if (opcion == OPERACION_CUENTAS)
                operacionCuentas();
            else if (opcion == SALDO_MEDIO)
                mediaSaldoCliente();
        } while (opcion != SALIR);
        System.out.println("Fin de programa.");
    }
}
