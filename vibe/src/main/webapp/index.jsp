<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Vibe — Find Your Place</title>
  <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;0,900;1,400&family=DM+Sans:wght@300;400;500&display=swap" rel="stylesheet"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css"/>
</head>
<body>
  <nav>
    <div class="logo">vibe<span>.</span></div>
    <div class="nav-right">
      <c:choose>
        <c:when test="${not empty sessionScope.user}">
          <a href="${pageContext.request.contextPath}/dashboard" class="nav-cta">Go to Dashboard</a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/auth/login" class="nav-cta">Sign in with Google</a>
        </c:otherwise>
      </c:choose>
    </div>
  </nav>

  <section class="hero">
    <div class="hero-text">
      <span class="tag">✦ Powered by your personality</span>
      <h1>Find your <em>perfect vibe</em>, anywhere.</h1>
      <p>We match you to activities and places that fit who you actually are — using your personality type and real-time location.</p>
      <c:if test="${not empty param.error}">
        <div class="alert alert-error">Login failed. Please try again.</div>
      </c:if>
      <a href="${pageContext.request.contextPath}/auth/login" class="btn-primary">
        <svg width="20" height="20" viewBox="0 0 24 24"><path fill="#fff" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 14H9V8h2v8zm4 0h-2V8h2v8z"/></svg>
        Sign in with Google — It's Free
      </a>
    </div>
  </section>

  <%-- Inline the static landing page content --%>
  <jsp:include page="/index-static.html" flush="true"/>
</body>
</html>
