package org.acme.clientes.adapter.jpa.entity;


import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "customer_address")
public class AddressEntity {

    @Id
    @Column(name = "address_id", nullable = false)
    private UUID id;

    // make tenantId non-insertable/updatable to avoid duplicate mapping conflict
    @Column(name = "tenant_id", nullable = false, insertable = false, updatable = false)
    private UUID tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name="customer_id", referencedColumnName="customer_id"),
            @JoinColumn(name="tenant_id", referencedColumnName="tenant_id")
    })
    private CustomerEntity customer;

    @Column(name = "type", nullable = false)  private String type; // home|billing|business
    @Column(name = "street", nullable = false) private String street;
    @Column(name = "number") private String number;
    @Column(name = "city", nullable = false) private String city;
    @Column(name = "state", nullable = false) private String state;
    @Column(name = "zip", nullable = false)   private String zip;
    @Column(name = "country", nullable = false) private String country;

    // getters/setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public CustomerEntity getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerEntity customer) {
        this.customer = customer;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZip() {
        return zip;
    }

    public void setZip(String zip) {
        this.zip = zip;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
