
package com.emp.day01;

//import com.mysql.cj.xdevapi.SessionFactory;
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
        
        Employee emp1 = new Employee(101,"Ramesh", 55000);
        
        Employee emp2= new Employee();
        emp2.setEmpId(102);
        emp2.setEmpName("Suresh");
        emp2.setEmpSalary(45000);
        
        //insert the record
        ses.save(emp1);
        ses.save(emp2);
        
        tx.commit();
        ses.close();
    }
}
