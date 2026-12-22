package com.spr.jpa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.spr.jpa.entity.User;

public interface UserRepository extends CrudRepository<User, Integer> {
//Custom Query Methods
	
public List<User>findByName(String name);
public List<User> findByCity(String city);

public List<User> findByNameEndingWith(String end);

//JPQL
@Query("Select u from User u")
public List<User> getAllUser();

@Query("Select u from User u where u.name =:n")
public List<User> getUser(@Param ("n")String name);

//Native Query (Sql)
@Query(value="select * from User", nativeQuery =true)
public List<User> getAllUsers();

}
