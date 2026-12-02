<%@page contentType="text/html" pageEncoding="UTF-8" import="com.dac.model.Student"%>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <title>Edit Student</title>
    </head>
    <body>
        <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
            <div class="container-fluid">
                <a class="navbar-brand" href="<%=request.getContextPath()%>/list">Student Management System</a>
                <div class="collapse navbar-collapse">
                    <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                        <li class="nav-item">
                            <a class="nav-link" href="<%=request.getContextPath()%>/list">All Students</a>
                        </li>
                    </ul>
                </div>
            </div>
        </nav>

        <%
            Student student = (Student) request.getAttribute("student");
        %>

        <div class="container mt-4" style="max-width: 600px;">
            <h1 class="text-center mb-4">Student Update</h1>
            <form method="post" action="update">
                <input type="hidden" name="id" value="<%= student.getId() %>">
                <div class="mb-3">
                    <label for="name" class="form-label">Name</label>
                    <input type="text" name="name" value="<%= student.getName() %>" class="form-control" id="name" required>
                </div>
                <div class="mb-3">
                    <label for="email" class="form-label">Email</label>
                    <input type="email" name="email" value="<%= student.getEmail() %>" class="form-control" id="email" required>
                </div>
                <div class="mb-3">
                    <label for="city" class="form-label">City</label>
                    <input type="text" name="city" value="<%= student.getCity() %>" class="form-control" id="city" required>
                </div>
                <button type="submit" class="btn btn-primary">Update</button>
            </form>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>