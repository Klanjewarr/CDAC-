
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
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
                                <a class="nav-link" href="#">Features</a>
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
        <div class="container">
            <h1 class="text-center">Student Registration</h1>
        </div>
        <div class="container">
            <form:form method="Post" action="/student/save" modelAttribute="student">
                <div class="mb-3">
                    <form:label path="name" for="exampleInputEmail1" class="form-label">Name</form:label>
                    <form:input path="name" class="form-control" id="exampleInputEmail1" aria-describedby="emailHelp"/>
                    <form:errors path="name" cssStyle="color:red"/>
                </div>
                <div class="mb-3">
                    <form:label path="email" for="exampleInputEmail1" class="form-label">Email</form:label>
                    <form:input path="email" class="form-control" id="exampleInputEmail1" aria-describedby="emailHelp"/>
                    <form:errors path="email" cssStyle="color:red"/>
                </div>
                <div class="mb-3">
                    <form:label path="city" for="exampleInputPassword1" class="form-label">City</form:label>
                    <form:input path="city" class="form-control" id="exampleInputPassword1"/>
                    <form:errors path="city" cssStyle="color:red"/>
                </div>

                <button type="submit" class="btn btn-primary">Register</button>
            </form:form>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js" integrity="sha384-MrcW6ZMFYlzcLA8Nl+NtUVF0sA7MsXsP1UyJoMp4YLEuNSfAP+JcXn/tWtIaxVXM" crossorigin="anonymous"></script>
    </body>
</html>
