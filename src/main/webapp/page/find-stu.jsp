<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>查询学生</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; padding: 30px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
        th { background: #f0f0f0; }
        form { margin-bottom: 16px; }
        input { padding: 6px; }
        button { padding: 6px 16px; }
    </style>
</head>
<body>
    <h3>查询学生信息</h3>
    <form action="${pageContext.request.contextPath}/stu/find" method="post">
        关键词: <input name="keyword" value="${keyword}"/>
        <button type="submit">搜索</button>
    </form>
    <a href="${pageContext.request.contextPath}/">返回首页</a>
    <table>
        <thead>
            <tr>
                <th>学号</th>
                <th>姓名</th>
                <th>性别</th>
                <th>年龄</th>
                <th>班级</th>
                <th>身高(cm)</th>
                <th>体重(kg)</th>
                <th>成绩</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach items="${students}" var="s">
                <tr>
                    <td>${s.stuNo}</td>
                    <td>${s.stuName}</td>
                    <td>${s.gender}</td>
                    <td>${s.age}</td>
                    <td>${s.className}</td>
                    <td>${s.height}</td>
                    <td>${s.weight}</td>
                    <td>${s.score}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</body>
</html>
