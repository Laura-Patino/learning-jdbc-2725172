package com.frankmoley.lil.data.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

import com.frankmoley.lil.data.entity.Customer;
import com.frankmoley.lil.data.util.DatabaseUtils;

public class CustomerDao implements Dao<Customer, UUID> {
  private static final Logger LOGGER = Logger.getLogger(CustomerDao.class.getName());

  //QUERIES
  private static final String GET_ALL = "select * from wisdom.customers";
  private static final String GET_BY_ID = "select * from wisdom.customers where customer_id = ?";
  private static final String CREATE = "insert into wisdom.customers (customer_id, first_name, last_name, email, phone, address) VALUES (?, ?, ?, ?, ?, ?)";
  private static final String UPDATE = "update wisdom.customers set first_name = ?, last_name = ?, email = ?, phone = ?, address = ? where customer_id = ?";
  private static final String DELETE = "delete from wisdom.customers where customer_id = ?";

  //Metodo processResultSet() serve a tradurre le righe del database in oggetti Java. 
  // È il "ponte" tra il mondo relazionale (tabelle, righe, colonne) e il mondo aoggetti (classi, istanze). 
  private List<Customer> processResultSet(ResultSet rs) throws SQLException {
    List<Customer> customers = new ArrayList<>();

    while(rs.next()) {
      Customer customer = new Customer();
      customer.setCustomerId((UUID)rs.getObject("customer_id"));
      customer.setFirstName(rs.getString("first_name"));
      customer.setLastName(rs.getString("last_name"));
      customer.setEmail(rs.getString("email"));
      customer.setPhone(rs.getString("phone"));
      customer.setAddress(rs.getString("address"));
      //aggiunta nella Lista di ogni customer
      customers.add(customer);
    }
    return customers;
  }

  //Implementazione dei metodi della interfaccia Dao per la tabella Customer
  @Override 
  public List<Customer> getAll() {
    // Solo richiesta di tutti i dati: 
    // - inizializzo la connessione
    // - creazione dello statement (richiesta della query)
    List<Customer> customers = new ArrayList<>();

    Connection connection = DatabaseUtils.getConnection();

    try(Statement statement = connection.createStatement()) {
      ResultSet rs = statement.executeQuery(GET_ALL);
      customers = this.processResultSet(rs); //restituisco la List di customer che rispondeono alla query
    } catch (SQLException e) {
      DatabaseUtils.handleSqlException("CustomerDAO.getAll", e, LOGGER);
    }

    return customers;
  }

  @Override
  public Optional<Customer> getOne(UUID id) {
    // Devo richiedere dei dati in base all'input ID
    // - inizializzo la connessione
    // - preparazione dello statement con la query (PreparedStatement)
    // - sostituzione dei valori ? con gli input -> setObject(parameterIndex, input)
    Connection connection = DatabaseUtils.getConnection();
    try (PreparedStatement statement = connection.prepareStatement(GET_BY_ID)) {
      //settiamo il valore di '?' con l'id (il primo simbolo è in posizione 1)
      statement.setObject(1, id);
      ResultSet rs = statement.executeQuery(); //per PreparedStatement è vuoto executeQuery()
      
      List<Customer> customers = this.processResultSet(rs);
      if (customers.isEmpty()) {
        return Optional.empty();
      }
      return Optional.of(customers.get(0));
    } catch (SQLException e) {
      DatabaseUtils.handleSqlException("CustomerDAO.getOne", e, LOGGER);
    }
    return Optional.empty();
  }

  @Override 
  public Customer create(Customer entity) {
    //inizializzazione connessione
    // - preparedstatement?
    UUID newCustomerId = UUID.randomUUID();
    Connection connection = DatabaseUtils.getConnection();
    try {
      connection.setAutoCommit(false);
      PreparedStatement statement = connection.prepareStatement(CREATE);
      //customer_id, first_name, last_name, email, phone, address
      statement.setObject(1, newCustomerId);
      statement.setString(2, entity.getFirstName());
      statement.setString(3, entity.getLastName());
      statement.setString(4, entity.getEmail());
      statement.setString(5, entity.getPhone());
      statement.setString(6, entity.getAddress());
      statement.execute();
      connection.commit(); //usato solo se setAutoCommit = false
      statement.close();
    } catch (SQLException e) {
      try {
        connection.rollback(); //usato quando autoCommit = false
      } catch (SQLException sqle) {
        //lancia un eccezione a livello di rollback (e ferma l'esecuzione)
        DatabaseUtils.handleSqlException("CustomerDao.create.rollback", sqle, LOGGER);
      }
      // lancia un eccezione a livello di create
      DatabaseUtils.handleSqlException("CustomerDao.create", e, LOGGER);
    }
    // Verifico la presenza del nuovo customer
    // --> Richiamo il customer con il metodo definito prima getOne(IDnewUser)
    Optional<Customer> customer = this.getOne(newCustomerId);
    if (!customer.isPresent()) { //controllo se Optional ha un ogetto Customer o meno
      return null;
    }
    return customer.get(); //ottengo l'oggetto Customer da Optional
  }

  @Override 
  public Customer update(Customer entity) {
    Connection connection = DatabaseUtils.getConnection();
    try {
      //Di default ogni query viene eseguita e salvata subito nel database. Se voglio fare più query e salvarle tutte insieme, devo disattivare l'autoCommit
      connection.setAutoCommit(false); 
      PreparedStatement statement = connection.prepareStatement(UPDATE);
      statement.setString(1, entity.getFirstName());
      statement.setString(2, entity.getLastName());
      statement.setString(3, entity.getEmail());
      statement.setString(4, entity.getPhone());
      statement.setString(5, entity.getAddress());
      statement.setObject(6, entity.getCustomerId()); //where id = ?
      statement.execute();
      connection.commit();
      statement.close();
    } catch (SQLException e) {
      try {
        connection.rollback();
      } catch (SQLException sqle) {
        DatabaseUtils.handleSqlException("CustomerDao.update.rollback", sqle, LOGGER);
      }
      DatabaseUtils.handleSqlException("CustomerDao.update", e, LOGGER);
    }
    // restituisco il customer con i dati aggiornati (richiamando il metodo getOne(idCustomer))
    return this.getOne(entity.getCustomerId()).get();
  }

  @Override 
  public void delete(UUID id){
    Connection connection = DatabaseUtils.getConnection();
    try {
      connection.setAutoCommit(false);
      PreparedStatement statement = connection.prepareStatement(DELETE);
      statement.setObject(1, id);
      statement.executeUpdate(); 
      connection.commit();
      statement.close();
    } catch (SQLException e) {
      try {
        connection.rollback();
      } catch (SQLException sqlerr) {
        DatabaseUtils.handleSqlException("CustomerDao.delete.rollback", sqlerr, LOGGER);
      }
      DatabaseUtils.handleSqlException("CustomerDao.delete", e, LOGGER);
    }
  }

}
