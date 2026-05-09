package com.localharvestconnect.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a system user (Admin, Farmer, or Buyer).
 * JPA maps this class to the 'users' table in the database.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;   // BCrypt-encoded

    /** ADMIN, FARMER, or BUYER */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String email;
    private String phone;
    private String province;
    private String city;
    private String gpsLocation;
    private String idNumber;
    private String idDocument;      // file path or reference
    private String landDeedDocument;
    private String farmRegistrationDocument;
    private String organisationSize;
    private Double farmSizeHectares;

    @Column(nullable = false)
    private boolean isVerified = false;

    @Column(nullable = false)
    private boolean active = true;

    private LocalDateTime registeredDate = LocalDateTime.now();

    public enum Role { ADMIN, FARMER, BUYER }

    // ── Constructors ──────────────────────────────────────────────────────────
    public User() {}

    public User(String fullName, String username, String password, Role role) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public Long getId()                      { return id; }
    public String getFullName()              { return fullName; }
    public void setFullName(String v)        { this.fullName = v; }
    public String getUsername()              { return username; }
    public void setUsername(String v)        { this.username = v; }
    public String getPassword()              { return password; }
    public void setPassword(String v)        { this.password = v; }
    public Role getRole()                    { return role; }
    public void setRole(Role v)              { this.role = v; }
    public String getEmail()                 { return email; }
    public void setEmail(String v)           { this.email = v; }
    public String getPhone()                 { return phone; }
    public void setPhone(String v)           { this.phone = v; }
    public String getProvince()              { return province; }
    public void setProvince(String v)        { this.province = v; }
    public String getCity()                  { return city; }
    public void setCity(String v)            { this.city = v; }
    public String getGpsLocation()           { return gpsLocation; }
    public void setGpsLocation(String v)     { this.gpsLocation = v; }
    public String getIdNumber()              { return idNumber; }
    public void setIdNumber(String v)        { this.idNumber = v; }
    public String getIdDocument()            { return idDocument; }
    public void setIdDocument(String v)      { this.idDocument = v; }
    public String getLandDeedDocument()      { return landDeedDocument; }
    public void setLandDeedDocument(String v){ this.landDeedDocument = v; }
    public String getFarmRegistrationDocument() { return farmRegistrationDocument; }
    public void setFarmRegistrationDocument(String v) { this.farmRegistrationDocument = v; }
    public String getOrganisationSize()      { return organisationSize; }
    public void setOrganisationSize(String v){ this.organisationSize = v; }
    public Double getFarmSizeHectares()      { return farmSizeHectares; }
    public void setFarmSizeHectares(Double v){ this.farmSizeHectares = v; }
    public boolean isVerified()              { return isVerified; }
    public void setVerified(boolean v)       { this.isVerified = v; }
    public boolean isActive()                { return active; }
    public void setActive(boolean v)         { this.active = v; }
    public LocalDateTime getRegisteredDate() { return registeredDate; }
}
