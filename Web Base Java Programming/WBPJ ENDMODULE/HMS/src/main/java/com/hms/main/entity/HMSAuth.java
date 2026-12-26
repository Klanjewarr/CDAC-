package com.hms.main.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="AuthData")
public class HMSAuth {

	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    public int Id;
    
    public String name;
    public String mobileNo;
    @Column(unique = true, nullable = false)
    public String email;
    public String pass;
    public String role;
	public HMSAuth() {
		super();
		// TODO Auto-generated constructor stub
	}
	public HMSAuth(int id, String name, String mobileNo, String email, String pass, String role) {
		super();
		Id = id;
		this.name = name;
		this.mobileNo = mobileNo;
		this.email = email;
		this.pass = pass;
		this.role = role;
	}
	public int getId() {
		return Id;
	}
	public void setId(int id) {
		Id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getMobileNo() {
		return mobileNo;
	}
	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPass() {
		return pass;
	}
	public void setPass(String pass) {
		this.pass = pass;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}


    
    
    
}
