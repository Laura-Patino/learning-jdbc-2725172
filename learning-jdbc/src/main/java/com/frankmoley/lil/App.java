package com.frankmoley.lil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.frankmoley.lil.data.dao.CustomerDao;
import com.frankmoley.lil.data.dao.ServiceDao;
import com.frankmoley.lil.data.entity.Customer;
import com.frankmoley.lil.data.entity.Service;

public class App {
    public static void main(String[] args) {
        //-----TABELLA SERVICES wisdom.services
        ServiceDao serviceDao = new ServiceDao();

        List<Service> services = serviceDao.getAll();
        System.out.println("-------- SERVICES --------");
        System.out.println("\n*** GET_ALL ***");
        services.forEach(System.out::println);

<<<<<<< HEAD
        Optional<Service> service = serviceDao.getOne(services.get(0).getServiceId());
        System.out.println("\n*** GET ONE ***\n" + service.get());
        
=======
        //potrebbe non essere reistituito alcun "service" -> usiamo Optional
        Optional<Service> service = serviceDao.getOne(services.get(0).getServiceId());
        System.out.println("\n*** GET ONE ***\n" + service.get());

>>>>>>> 02_10
        Service newService = new Service();
        newService.setName("FooBarBaz" + System.currentTimeMillis());
        newService.setPrice(new BigDecimal(4.35));
        newService = serviceDao.create(newService);
        System.out.println("\n*** CREATE ***\n" + newService);

        newService.setPrice(new BigDecimal(13.45));
        newService = serviceDao.update(newService);
        System.out.println("\n*** UPDATE ***\n" + newService);
        
        serviceDao.delete(newService.getServiceId());
        System.out.println("\n*** DELETE ***\n");


        // ----TABELLA CUSTOMERS wisdom.customers
        CustomerDao customerDao = new CustomerDao();
        System.out.println("\n--------- CUSTOMERS ---------");
        System.out.println("***** GET_ALL() *****");
        List<Customer> customers = customerDao.getAll();
        customers.forEach(System.out::println);

        System.out.println("\n***** GET_ONE() *****");
        UUID firstCustomerID = customers.get(0).getCustomerId();
        System.out.println("ID user: " + firstCustomerID);
        Optional<Customer> customer = customerDao.getOne(firstCustomerID);
        System.out.println(customer.get()); //customer oggetto Optional -> per ottenere il valore
        
        System.out.println("***** CREATE() *****");
        Customer newCustomer = new Customer(); 
        newCustomer.setFirstName("Laura");
        newCustomer.setLastName("Neri");
        newCustomer.setEmail("laura@io.com");
        newCustomer.setPhone("377338920");
        newCustomer.setAddress("Peru");
        newCustomer = customerDao.create(newCustomer);
        System.out.println("Nuovo customer: " + newCustomer);

        System.out.println("***** UPDATE() *****");
        newCustomer.setEmail("cambio@email.com");
        newCustomer = customerDao.update(newCustomer);
        System.out.println("Email di Customer aggiornato: " + newCustomer);

        System.out.println("***** DELETE() *****");
        customerDao.delete(newCustomer.getCustomerId());
        System.out.println("Eliminato customer " + newCustomer.getFirstName() + " con ID: " + newCustomer.getCustomerId());
    }

}
