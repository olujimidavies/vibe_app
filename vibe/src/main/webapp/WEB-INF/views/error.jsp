<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <title>Vibe — Error</title>
  <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@900&family=DM+Sans:wght@400&display=swap" rel="stylesheet"/>
  <style>
    body { font-family:'DM Sans',sans-serif; background:#f5f0e8; display:flex; align-items:center; justify-content:center; min-height:100vh; text-align:center; }
    h1 { font-family:'Playfair Display',serif; font-size:5rem; color:#c8572b; margin-bottom:.5rem; }
    p { opacity:.6; margin-bottom:2rem; }
    a { background:#0f0e0c; color:#f5f0e8; padding:.7rem 1.8rem; border-radius:2rem; text-decoration:none; font-size:.9rem; }
  </style>
</head>
<body>
  <div>
    <h1><%= response.getStatus() %></h1>
    <p>Something went wrong. Let's get you back on track.</p>
    <a href="${pageContext.request.contextPath}/">Go Home</a>
  </div>
</body>
</html>
