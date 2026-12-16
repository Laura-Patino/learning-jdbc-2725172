package com.frankmoley.lil.data.entity;

import java.math.BigDecimal;
import java.util.UUID;

public class Product {
  // dati product
  private UUID productId;
  private String name;
  private BigDecimal price;
  // dati vendor
  private UUID vendorId;
  private String verdorName;
  private String contact;
  private String phoneNumber;
  private String email;
  private String address;

  public UUID getUUIDProduct() { return this.productId; }

  public void setName(String name) { this.name = name; }
  public String getName() { return this.name; }

  public void setPrice(BigDecimal price) { this.price = price; }
  public BigDecimal getPrice() { return this.price; }

  public UUID getUUIDVendor() { return this.vendorId; }
  
  public void setVendorName(String name) { this.verdorName = name; }
  public String getVendorName() { return this.verdorName; }

  public void setContact(String contact) { this.contact = contact; }
  public String getContact() { return this.contact; }

  public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
  public String getPhoneNumber() { return this.phoneNumber; }

  public void setEmail(String email) { this.email = email; }
  public String getEmail() { return this.email; }

  public void setAddress(String address) { this.address = address; }
  public String getAddress() { return address; }

  @Override
  public String toString() {
    return "SimpleProduct [prodottoID= "+ productId +", name=" + name + ", price=" + price +
    ", vendorId=" + vendorId + ", vendorName="+ verdorName + ", contact="+ contact + ", phoneNumber=" + 
    phoneNumber + ", email=" + email + ", address=" + address + "]";
  }
}