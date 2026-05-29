<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>修改学生</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; padding: 30px; }
        form { max-width: 400px; }
        input { margin: 4px 0 12px; padding: 6px; width: 100%; }
        button { padding: 8px 20px; }
    </style>
</head>
<body>
    <h3>修改学生信息</h3>
    <form action="${pageContext.request.contextPath}/stu/update" method="post">
        学号: <input name="stuNo" required/><br/>
        姓名: <input name="stuName" required/><br/>
        性别: <input name="gender"/><br/>
        年龄: <input name="age" type="number"/><br/>
        班级: <input name="className"/><br/>
        身高(cm): <input name="height" type="number" step="0.1"/><br/>
        体重(kg): <input name="weight" type="number" step="0.1"/><br/>
        成绩: <input name="score" type="number" step="0.1"/><br/>
        <button type="submit">提交</button>
    </form>
    <a href="${pageContext.request.contextPath}/">返回首页</a>
</body>
</html>
