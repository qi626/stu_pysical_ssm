<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>删除学生</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; padding: 30px; }
        form { max-width: 400px; }
        input { margin: 4px 0 12px; padding: 6px; width: 100%; }
        button { padding: 8px 20px; }
    </style>
</head>
<body>
    <h3>删除学生信息</h3>
    <form action="${pageContext.request.contextPath}/stu/delete" method="post">
        学号: <input name="stuNo" required/><br/>
        <button type="submit">删除</button>
    </form>
    <a href="${pageContext.request.contextPath}/">返回首页</a>
</body>
</html>
