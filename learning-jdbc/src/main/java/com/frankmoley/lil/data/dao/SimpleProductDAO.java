package com.frankmoley.lil.data.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Logger;

import com.frankmoley.lil.data.util.DatabaseUtils;

public class SimpleProductDAO {
  private static final Logger LOGGER = Logger.getLogger(SimpleProductDAO.class.getName());
  private static final String CREATE = "SELECT * FROM createproduct(?, ?, ?)";
  
  public UUID createProduct(String name, BigDecimal price, String vendorName) {
    Connection connection = DatabaseUtils.getConnection();
    UUID returnValue = null;
    try {
      connection.setAutoCommit(false);
      PreparedStatement statement = connection.prepareStatement(CREATE);
      // sostituisco '?' con i valori corrispondenti
      statement.setString(1, name);
      statement.setBigDecimal(2, price);
      statement.setString(3, vendorName);
      ResultSet rs = statement.executeQuery();
      while (rs.next()) {
        returnValue = (UUID)rs.getObject("createproduct");
      }
      connection.commit();
      rs.close();
      statement.close();
    } catch (SQLException e) {
      try {
        connection.rollback();
      } catch (SQLException  sqle) {
        DatabaseUtils.handleSqlException("SimpleProductDAO.createProduct.rollback", sqle, LOGGER);
      }
      DatabaseUtils.handleSqlException("SimpleProductDAO.createProduct", e, LOGGER);
    }
    return returnValue;
  }
}
