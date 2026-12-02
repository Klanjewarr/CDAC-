package com.dac.controller;

import com.dac.dao.StudentDao;
import com.dac.model.Student;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "StudentController", urlPatterns = {"/"})
public class StudentController extends HttpServlet {

    private StudentDao dao;

    @Override
    public void init() {
        dao = new StudentDao();
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/new":
                newStudent(request, response);
                break;
            case "/save":
                saveStudent(request, response);
                break;
            case "/edit":
                editStudent(request, response);
                break;
            case "/update":
                updateStudent(request, response);
                break;
            case "/delete":
                deleteStudent(request, response);
                break;
            default:
                showAllStudents(request, response);
                break;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    private void showAllStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Student> students = dao.getAllStuds();
        request.setAttribute("students", students);
        RequestDispatcher rd = request.getRequestDispatcher("students.jsp");
        rd.forward(request, response);
    }

    private void newStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher rd = request.getRequestDispatcher("studentRegister.jsp");
        rd.forward(request, response);
    }

    private void saveStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String city = request.getParameter("city");

        Student student = new Student(name, email, city);
        dao.saveStud(student);
        response.sendRedirect("list");
    }

    private void editStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        Student stud = dao.getStud(id);
        request.setAttribute("student", stud);
        RequestDispatcher rd = request.getRequestDispatcher("studentEdit.jsp");
        rd.forward(request, response);
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String city = request.getParameter("city");

        Student stud = new Student(id, name, email, city);
        dao.updateStud(stud);
        response.sendRedirect("list");
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        dao.deleteStud(id);
        response.sendRedirect("list");
    }
}