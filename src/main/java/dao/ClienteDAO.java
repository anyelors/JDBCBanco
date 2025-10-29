package dao;

import modelo.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements CrudDAO<Cliente> {

    private Connection con;

    public ClienteDAO( Connection con ) {
        this.con = con;
    }

    @Override
    public void insertar(Cliente obj) throws SQLException {
        String sql = "INSERT INTO clientes( dni, nombre ) VALUES ( ?, ? )";
        try(PreparedStatement pst = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, obj.getDni());
            pst.setString(2, obj.getNombre());
            pst.executeUpdate();
            ResultSet rs = pst.getGeneratedKeys();
            if ( rs.next()) {
                obj.setId(rs.getLong(1));
            }
        }
    }

    @Override
    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, dni, nombre FROM clientes";
        try(Statement st = con.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while( rs.next()) {
                long id = rs.getLong("id");
                String dni = rs.getString("dni");
                String nombre = rs.getString("nombre");
                clientes.add(new Cliente(id, dni, nombre));
            }
        }
        return clientes;
    }

    @Override
    public void eliminar(Cliente obj) throws SQLException {
        throw new SQLException("No implementado");
    }

    @Override
    public void actualizar(Cliente obj) throws SQLException {
        throw new SQLException("No implementado");
    }

    @Override
    public Cliente obtener(long id) throws SQLException {
        Cliente cliente = null;
        String sql = "SELECT id, dni, nombre FROM clientes WHERE id = ?";
        try(PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setLong(1, id);
            ResultSet rs = pst.executeQuery();
            if( rs.next()) {
                String dni = rs.getString("dni");
                String nombre = rs.getString("nombre");
                cliente = new Cliente(id, dni, nombre);
            }
        }
        return cliente;
    }
}


