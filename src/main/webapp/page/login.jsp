<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>登录 - 学生体质信息管理系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            background: linear-gradient(135deg, #f4efe6 0%, #f3f8fc 48%, #eef6f0 100%);
        }
        .login-card {
            width: 400px;
            padding: 40px;
            border-radius: 24px;
            background: rgba(255,255,255,0.85);
            backdrop-filter: blur(16px);
            box-shadow: 0 20px 45px rgba(60,72,88,0.12);
            border: 1px solid rgba(22,50,79,0.08);
        }
        .login-card h1 {
            font-size: 1.8rem;
            color: #16324f;
            margin-bottom: 8px;
        }
        .login-card .sub {
            color: #4b5d70;
            margin-bottom: 28px;
            font-size: 0.95rem;
        }
        .field {
            display: flex;
            flex-direction: column;
            gap: 6px;
            margin-bottom: 18px;
            color: #334155;
        }
        .field input {
            padding: 12px 14px;
            border: 1px solid rgba(71,85,105,0.18);
            border-radius: 14px;
            outline: none;
            font-size: 1rem;
            transition: border-color 0.2s, box-shadow 0.2s;
        }
        .field input:focus {
            border-color: #0f766e;
            box-shadow: 0 0 0 4px rgba(15,118,110,0.12);
        }
        .btn {
            width: 100%;
            padding: 12px;
            border: none;
            border-radius: 14px;
            background: linear-gradient(135deg, #0f766e, #0891b2);
            color: #fff;
            font-size: 1rem;
            cursor: pointer;
            transition: transform 0.18s, opacity 0.18s;
        }
        .btn:hover { transform: translateY(-1px); }
        .error {
            background: rgba(239,68,68,0.12);
            color: #b91c1c;
            padding: 12px 16px;
            border-radius: 14px;
            margin-bottom: 18px;
            font-size: 0.9rem;
        }
        .info {
            margin-top: 20px;
            padding: 14px;
            border-radius: 14px;
            background: rgba(15,118,110,0.08);
            color: #166534;
            font-size: 0.85rem;
        }
        .info p { margin: 4px 0; }
    </style>
</head>
<body>
    <div class="login-card">
        <h1>学生体质信息管理系统</h1>
        <p class="sub">请登录您的账号</p>

        <% if (request.getAttribute("error") != null) { %>
            <div class="error"><%= request.getAttribute("error") %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/auth/login" method="post">
            <label class="field">
                <span>用户名</span>
                <input name="username" type="text" placeholder="请输入用户名" required autofocus/>
            </label>
            <label class="field">
                <span>密码</span>
                <input name="password" type="password" placeholder="请输入密码" required/>
            </label>
            <button class="btn" type="submit">登 录</button>
        </form>

        <div class="info">
            <p><strong>测试账号:</strong></p>
            <p>管理员: admin / 123456</p>
            <p>教师: teacher / 123456</p>
            <p>学生: student / 123456</p>
        </div>
    </div>
</body>
</html>
