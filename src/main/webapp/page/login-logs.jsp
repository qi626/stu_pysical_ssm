<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>登录日志 - 学生体质信息管理系统</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; padding: 30px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
        th { background: #f0f0f0; }
        .tag-success { color: #166534; background: #dcfce7; padding: 2px 8px; border-radius: 6px; }
        .tag-fail { color: #b91c1c; background: #fee2e2; padding: 2px 8px; border-radius: 6px; }
    </style>
</head>
<body>
    <h3>登录日志</h3>
    <a href="${pageContext.request.contextPath}/">返回首页</a> |
    <a href="${pageContext.request.contextPath}/auth/logout">退出登录</a>
    <table>
        <thead>
            <tr>
                <th>用户名</th>
                <th>IP</th>
                <th>登录时间</th>
                <th>状态</th>
                <th>消息</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach items="${logs}" var="log">
                <tr>
                    <td>${log.username}</td>
                    <td>${log.ip}</td>
                    <td>${log.loginTime}</td>
                    <td><span class="${log.status == 'SUCCESS' ? 'tag-success' : 'tag-fail'}">${log.status}</span></td>
                    <td>${log.message}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</body>
</html>
