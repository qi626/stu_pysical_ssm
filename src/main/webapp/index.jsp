<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>学生体质信息管理系统</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; padding: 30px; background: #f5f7fa; }
        .container { max-width: 800px; margin: 0 auto; }
        h2 { color: #16324f; }
        .user-info { background: #e8f5e9; padding: 12px 18px; border-radius: 12px; margin: 16px 0; display: flex; justify-content: space-between; align-items: center; }
        .user-info .role { font-size: 0.85rem; color: #666; }
        .nav { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 20px; }
        .nav a { display: inline-block; padding: 12px 24px; background: linear-gradient(135deg, #0f766e, #0891b2); color: #fff; text-decoration: none; border-radius: 12px; font-size: 1rem; transition: transform 0.18s; }
        .nav a:hover { transform: translateY(-2px); }
        .nav a.logout { background: #ef4444; }
        .nav a.logs-link { background: #64748b; }
    </style>
</head>
<body>
    <div class="container">
        <h2>学生体质信息管理系统 - SSM</h2>

        <div class="user-info">
            <span>
                欢迎，<strong>${sessionScope.loginUser.nickname}</strong>
                <span class="role">(${sessionScope.loginUser.role})</span>
            </span>
            <a href="${pageContext.request.contextPath}/auth/logout" style="color:#b91c1c;text-decoration:none;">退出登录</a>
        </div>

        <p>请选择操作</p>
        <div class="nav">
            <a href="${pageContext.request.contextPath}/stu/insert">添加学生</a>
            <a href="${pageContext.request.contextPath}/stu/delete">删除学生</a>
            <a href="${pageContext.request.contextPath}/stu/find">查询学生</a>
            <a href="${pageContext.request.contextPath}/stu/update">修改学生</a>
            <a class="logs-link" href="${pageContext.request.contextPath}/auth/logs">登录日志</a>
            <c:if test="${sessionScope.loginUser.role == 'ADMIN'}">
                <a class="logs-link" href="${pageContext.request.contextPath}/stu/find" style="background:#7c3aed;">管理后台</a>
            </c:if>
        </div>
    </div>
</body>
</html>
