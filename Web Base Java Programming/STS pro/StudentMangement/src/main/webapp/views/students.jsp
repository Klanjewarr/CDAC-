<%@page contentType="text/html" pageEncoding="UTF-8" import="com.spr.student.model.Student,java.util.*"%>
<!doctype html>
<html lang="en">
    <head>
        <!-- Required meta tags -->
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <!-- Bootstrap CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">

        <title>New Student</title>
    </head>
    <body>
        <div>
            <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
                <div class="container-fluid">
                    <a class="navbar-brand" href="#">Student Management System</a>

                    <div class="collapse navbar-collapse" id="navbarText">
                        <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                            <li class="nav-item">
                                <a class="nav-link active" aria-current="page" href="#">Home</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="/student/new">Register New Student</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="#">Pricing</a>
                            </li>
                        </ul>
                        <span class="navbar-text">
                            Navbar text with an inline element
                        </span>
                    </div>
                </div>
            </nav>
        </div>
        <%
            List<Student> students=(List<Student>)request.getAttribute("students");
        %>
        <div class="container">
            <h1 class="text-center">Student Data</h1>
        </div>
        <div class="container">
            <table class="table table-success table-striped">
                <thead>
                    <tr>
                        <th>Id</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>City</th>
                        <th colspan="2">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <%for(Student student: students){%>
                    <tr class="table-active">
                        <td><%= student.getId()%></td>
                        <td><%= student.getName()%></td>
                        <td><%= student.getEmail()%></td>
                        <td><%= student.getCity()%></td>
                        <td><a href="/student/edit/<%=student.getId()%>"><button type="button" class="btn btn-warning">Edit</button></a></td>
                        <td><a href="/student/delete/<%=student.getId()%>"><button type="button" class="btn btn-danger">Delete</button></a></td>
                        <td></td>
                    </tr>
                    <%}%>
                </tbody>
            </table>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js" integrity="sha384-MrcW6ZMFYlzcLA8Nl+NtUVF0sA7MsXsP1UyJoMp4YLEuNSfAP+JcXn/tWtIaxVXM" crossorigin="anonymous"></script>
    </body>
</html>
