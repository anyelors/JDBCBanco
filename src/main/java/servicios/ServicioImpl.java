package servicios;

import dao.ClienteDAO;
import dao.CrudDAO;
import dao.CuentaDAO;
import datasource.Database;
import modelo.Cliente;
import modelo.Cuenta;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ServicioImpl implements Servicio {
    @Override
    public List<Cliente> listarClientes() throws SQLException {
        try(Connection con = Database.getConexion()) {
            CrudDAO<Cliente> dao = new ClienteDAO(con);
            return dao.listar();
        }
    }

    @Override
    public void altaCliente(Cliente objCliente) throws SQLException {
        try(Connection con = Database.getConexion()) {
            CrudDAO<Cliente> dao = new ClienteDAO(con);
            dao.insertar(objCliente);
        }
    }

    @Override
    public void altaCuenta(Cuenta objCuenta) throws SQLException {
        try(Connection con = Database.getConexion()) {
            CrudDAO<Cuenta> dao = new CuentaDAO(con);
            dao.insertar(objCuenta);
        }
    }

    @Override
    public void actualizarCuenta(Cuenta objCuenta) throws SQLException {
        try( Connection con = Database.getConexion()) {
            CrudDAO<Cuenta> dao = new CuentaDAO(con);
            dao.actualizar(objCuenta);
        }
    }

    @Override
    public List<Cuenta> listarCuentas() throws SQLException {
        try( Connection con = Database.getConexion()) {
            CrudDAO<Cuenta> dao = new CuentaDAO(con);
            return dao.listar();
        }
    }

    @Override
    public void transferencia(Cuenta origen, Cuenta destino, float saldo) throws SQLException {
        try( Connection con = Database.getConexion()) {
            CrudDAO<Cuenta> dao = new CuentaDAO(con);
            try {
                con.setAutoCommit(false);
                origen.retirar(saldo);
                destino.ingresar(saldo);
                dao.actualizar(origen);
                dao.actualizar(destino);
                con.commit();
            } catch (SQLException ex ) {
                con.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void bajaCuenta(Cuenta cuenta) throws SQLException {
        try( Connection con = Database.getConexion()) {
            CrudDAO<Cuenta> dao = new CuentaDAO(con);
            dao.eliminar(cuenta);
        }
    }

    @Override
    public Map<String, Double> saldoMedioCliente() throws SQLException {
        List<Cuenta> cuentas = listarCuentas();
        Map<String, Double> mediaSaldo = cuentas.stream()
                .collect(Collectors.groupingBy(c -> c.getCliente().getNombre(), Collectors.averagingDouble(Cuenta::getSaldo) ));
        return mediaSaldo;
    }
}
