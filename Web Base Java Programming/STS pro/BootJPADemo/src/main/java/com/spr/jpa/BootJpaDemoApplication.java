package com.spr.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import com.spr.jpa.entity.User;
import com.spr.jpa.repository.UserRepository;

@SpringBootApplication
public class BootJpaDemoApplication {

	public static void main(String[] args) {
		ApplicationContext ctx=SpringApplication.run(BootJpaDemoApplication.class, args);
		UserRepository repo=ctx.getBean(UserRepository.class);
		
		// Insert Single Record
		User user=new User();
		user.setId(101);
		user.setName("Ramesh");
		user.setCity("Rampur");
		user.setOccupation("IT Manager");
		
		User u=repo.save(user);
		System.out.println(u);
		
		// Insert Multiple Records
//		User user1=new User(102,"Suresh", "Solapur", "Store Manager");
//		User user2=new User(103,"Mahesh", "Mumbai", "Account Manager");
//		repo.save(user2);
//		List<User> users=List.of(user1,user2);
////		
//		Iterable<User> itr=repo.saveAll(users);
//		itr.forEach(user->System.out.println(user));
		
		//Find Single Record
//		Optional<User> opUser=repo.findById(102);
//		User user=opUser.get();
//		User user=repo.findById(102).get();
//        System.out.println(user);
		
//		Find All Records
//		Iterable<User> itr=repo.findAll();
//		itr.forEach(user->System.out.println(user));
		
		// Update any Record
//		User user=repo.findById(102).get();
//		user.setCity("Satara");
//		repo.save(user);
		
//		Delete a Record
//		repo.deleteById(103);
		
		// Custom Query Methods
		
//		List<User> users.repo.findByName("Suresh");
//		users.forEach(user->System.out.println(user));
        
//		List<User> users1.repo.findByNameEndingWith("esh");
//	    users1.forEach(user->System.out.println(user));
//		
//		List<User> users1=repo.getAllUser();
//	    users1.forEach(user->System.out.println(user));
		
//		List<User> users1=repo.getUser("Mahesh");
//	    users1.forEach(user->System.out.println(user));
		
		List<User> users1=repo.getAllUsers();
	    users1.forEach(u1->System.out.println(u1));
		
	}

}