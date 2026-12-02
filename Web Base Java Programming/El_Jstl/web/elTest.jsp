<%@page contentType="text/html" pageEncoding="UTF-8" import="java.util.Date"%>
<%@taglib uri="jakarta.tags.core" prefix="c"%>
<%@taglib uri="jakarta.tags.functions" prefix="fn"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body>
        <%--<%
            String name=request.getParameter("un");
            out.println("Hello "+name);
        %>--%>
        
<%--        <h1>Hello ${param.un}</h1>--%>
<h1>Hello ${sessionScope.name}</h1>
<h1>Hello ${requestScope.name}</h1>
<h1>Hello ${applicationScope.name}</h1>

<c:set var="x" value="10"/>
<c:set var="y" value="20"/>
${x+y}
${x>y}
<c:remove var="y"/>
${x<y?"Hello":"Hi"}
<%--
<c:set var="marks" value="25"/>

<c:if test="${marks>50}">
    Pass
</c:if>
<c:if test="${marks<50}">
    Fail
</c:if>
    
    <c:set var="marks" value="25"/>
    <c.choose>
        <c:when test="${marks>90}">
            <h1>Distinction</h1>
        </c:when>
        <c:when test="${marks>70}">
            <h1>First Class</h1>
        </c:when>
        <c:when test="${marks>50}">
            <h1>Second Class</h1>
        </c:when>
        <c:when test="${marks>40}">
            <h1>Just Pass</h1>
        </c:when>
        <c:otherwise>
            <h1>Fail</h1>
        </c:otherwise>        
    </c.choose>
    
    <c:forEach var="x" begin="1" end="10">
        <c:out value="${x}"/>
    </c:forEach>--%>
<c:forEach var="stud" items="${applicationScope.name}">
    <h1>${fn:length(stud)}</h1>
    <h2><c:out value="${fn:toUpperCase(stud)}"/></h2>
</c:forEach>
    </body>
</html>