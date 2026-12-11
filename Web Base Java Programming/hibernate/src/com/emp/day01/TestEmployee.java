
package com.emp.day01;

//import com.mysql.cj.xdevapi.SessionFactory;
import java.util.List;
import org.hibernate.Query;
import org.hibernate.SessionFactory;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.cfg.AnnotationConfiguration;

public class TestEmployee {
    public static void main(String[] args) {
        AnnotationConfiguration cfg = new  AnnotationConfiguration();
        cfg.configure("hibernate.cfg.xml");
        
        SessionFactory sf= (SessionFactory) cfg.buildSessionFactory();
        Session ses = sf.openSession();
        Transaction tx = ses.beginTransaction();
        
//        Fetch Multiple Records
        
        Query query = ses.createQuery("From Employee");
        List<Employee> emps=query.list();
        for(Employee emp:emps){
        System.out.println(emp.getEmpName());
        }
        
        //Fetch single Record 
//        Employee emp = (Employee)ses.load(Employee.class, 103);
//        System.out.println(emp);
        
//        Delete Any Record
//        Employee emp = (Employee)ses.load(Employee.class, 103);
//        ses.delete(emp);
        
        //Update Any Record 
//        Employee  emp = (Employee)ses.load(Employee.class, 104);
//        emp.setEmpSalary(65000);
//        ses.update(emp);
//        
//        Employee emp1 = new Employee(103, "Mahesh", 55000);
//        
//        Employee emp1 = new Employee(101,"Ramesh", 55000);
//        
        Employee emp2= new Employee();
        emp2.setEmpId(102);
        emp2.setEmpName("Suresh");
        emp2.setEmpSalary(45000);
//        
//        //insert the record
//        ses.save(emp1);
//        ses.save(emp2);
//        
        tx.commit();
        ses.close();
    }
}
