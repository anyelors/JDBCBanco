package dao;

import modelo.Cliente;
import modelo.Cuenta;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAO implements CrudDAO<Cuenta> {

    private Connection con;

    public CuentaDAO( Connection con ) {
        this.con = con;
    }

    @Override
    public void insertar(Cuenta obj) throws SQLException {
        String sql = "INSERT INTO cuentas( idcliente, iban, saldo, interes, fecha ) VALUES ( ?, ?, ?, ?, ? )";
        try(PreparedStatement pst = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pst.setLong(1, obj.getCliente().getId());
            pst.setString(2, obj.getIban());
            pst.setFloat(3, obj.getSaldo());
            pst.setFloat(4, obj.getInteres());
            pst.setDate(5, Date.valueOf(obj.getFecha()));
            pst.executeUpdate();
            ResultSet rs = pst.getGeneratedKeys();
            if ( rs.next()) {
                obj.setId(rs.getLong(1));
            }
        }
    }

    @Override
    public List<Cuenta> listar() throws SQLException {
        List<Cuenta> cuentas = new ArrayList<>();
        CrudDAO<Cliente> clienteDAO = new ClienteDAO(con);
        String sql = "SELECT id, idcliente, iban, saldo, interes, fecha FROM cuentas";
        try( Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while( rs.next()) {
                long id = rs.getLong("id");
                long idcliente = rs.getLong("idcliente");
                Cliente cliente = clienteDAO.obtener(idcliente);
                String cuenta = rs.getString("iban");
                float saldo = rs.getFloat("saldo");
                float interes = rs.getFloat("interes");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                cuentas.add(new Cuenta(id, cliente, cuenta, fecha, interes, saldo));
            }
        }
        return cuentas;
    }

    @Override
    public void eliminar(Cuenta obj) throws SQLException {
        String sql = "DELETE FROM cuentas WHERE id = ?";
        try( PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setLong(1, obj.getId());
            pst.executeUpdate();
        }
    }

    @Override
    public void actualizar(Cuenta obj) throws SQLException {
        String sql = "UPDATE cuentas SET idcliente = ?, iban = ?, saldo = ?, interes = ?, fecha = ? WHERE id = ?";
        try( PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setLong(1, obj.getCliente().getId());
            pst.setString(2, obj.getIban());
            pst.setFloat(3, obj.getSaldo());
            pst.setFloat(4, obj.getInteres());
            pst.setDate(5, Date.valueOf(obj.getFecha()));
            pst.setLong(6, obj.getId());
            pst.executeUpdate();
        }
    }

    @Override
    public Cuenta obtener(long id) throws SQLException {
        Cuenta objCuenta = null;
        CrudDAO<Cliente> clienteDAO = new ClienteDAO(con);
        String sql = "SELECT id, idcliente, iban, saldo, interes, fecha FROM cuentas WHERE id = ?";
        try( PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setLong(1, id);
            ResultSet rs = pst.executeQuery();
            if ( rs.next() ) {
                long idcliente = rs.getLong("idcliente");
                Cliente cliente = clienteDAO.obtener(idcliente);
                String cuenta = rs.getString("iban");
                float saldo = rs.getFloat("saldo");
                float interes = rs.getFloat("interes");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                objCuenta = new Cuenta(id, cliente, cuenta, fecha, interes, saldo);
            }
        }
        return objCuenta;
    }
}
