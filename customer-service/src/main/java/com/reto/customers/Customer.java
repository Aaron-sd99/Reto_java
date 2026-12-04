package com.reto.customers;
import jakarta.persistence.*;
@Entity @Table(name="customers") public class Customer extends Person { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long customerId; @Column(nullable=false) private String password; @Column(nullable=false) private Boolean active=true; public Long getCustomerId(){return customerId;} public void setCustomerId(Long v){customerId=v;} public String getPassword(){return password;} public void setPassword(String v){password=v;} public Boolean getActive(){return active;} public void setActive(Boolean v){active=v;} }
