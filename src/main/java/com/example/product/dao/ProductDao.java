package com.example.product.dao;

import com.example.product.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<Product>();
        String sql = "SELECT id, name, price FROM product";
        Connection conn = DatabaseUtil.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            try {
                while (rs.next()) {
                    Product p = new Product(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getDouble("price"));
                    list.add(p);
                }
            } finally {
                rs.close();
                ps.close();
            }
        } finally {
            conn.close();
        }
        return list;
    }

    public Product findById(Long id) throws SQLException {
        String sql = "SELECT id, name, price FROM product WHERE id = ?";
        Connection conn = DatabaseUtil.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            try {
                if (rs.next()) {
                    return new Product(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getDouble("price"));
                }
            } finally {
                rs.close();
                ps.close();
            }
        } finally {
            conn.close();
        }
        return null;
    }

    public void create(Product p) throws SQLException {
        String sql = "INSERT INTO product(name, price) VALUES (?, ?)";
        Connection conn = DatabaseUtil.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, p.getName());
            ps.setDouble(2, p.getPrice());
            ps.executeUpdate();
            ps.close();
        } finally {
            conn.close();
        }
    }

    public void update(Product p) throws SQLException {
        String sql = "UPDATE product SET name = ?, price = ? WHERE id = ?";
        Connection conn = DatabaseUtil.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, p.getName());
            ps.setDouble(2, p.getPrice());
            ps.setLong(3, p.getId());
            ps.executeUpdate();
            ps.close();
        } finally {
            conn.close();
        }
    }

    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";
        Connection conn = DatabaseUtil.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ps.executeUpdate();
            ps.close();
        } finally {
            conn.close();
        }
    }
}
