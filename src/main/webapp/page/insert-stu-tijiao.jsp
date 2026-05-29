<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>提交结果</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; padding: 30px; }
    </style>
</head>
<body>
    <h3>${message}</h3>
    <a href="${pageContext.request.contextPath}/stu/insert">继续添加</a>
    <a href="${pageContext.request.contextPath}/">返回首页</a>
</body>
</html>
