package com.hms.main.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hmsdata" )
public class HMSEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int pacientID;

	@OneToOne
	@JoinColumn(name = "auth_id", unique = true)
	private HMSAuth auth;

	public HMSAuth getAuth() {
		return auth;
	}

	public void setAuth(HMSAuth auth) {
		this.auth = auth;
	}
	
	public String name;
	
	public int age;
	
	public int weight;
	
	public String bloodgroup;

	public HMSEntity() {
		super();
		// TODO Auto-generated constructor stub
	}

	public HMSEntity(int pacientID, String name, int age, int weight, String bloodgroup) {
		super();
		this.pacientID = pacientID;
		this.name = name;
		this.age = age;
		this.weight = weight;
		this.bloodgroup = bloodgroup;
	}

	public int getPacientID() {
		return pacientID;
	}

	public void setPacientID(int pacientID) {
		this.pacientID = pacientID;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public int getWeight() {
		return weight;
	}

	public void setWeight(int weight) {
		this.weight = weight;
	}

	public String getBloodgroup() {
		return bloodgroup;
	}

	public void setBloodgroup(String bloodgroup) {
		this.bloodgroup = bloodgroup;
	}
	
	
	
}
