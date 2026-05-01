<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8"/>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <title>Local Harvest Connect — Sign In</title>
        <link rel="stylesheet" href="<c:url value='/static/css/style.css'/>">
    </head>
    <body>

        <!-- Flash messages -->
        <c:if test="${not empty errorMsg}">
            <div style="position:fixed;top:16px;right:16px;background:#fee2e2;color:#dc2626;padding:10px 18px;border-radius:8px;z-index:9999">
                ${errorMsg}
            </div>
        </c:if>
        <c:if test="${not empty logoutMsg}">
            <div style="position:fixed;top:16px;right:16px;background:#dcfce7;color:#16a34a;padding:10px 18px;border-radius:8px;z-index:9999">
                ${logoutMsg}
            </div>
        </c:if>
        <c:if test="${not empty successMsg}">
            <div style="position:fixed;top:16px;right:16px;background:#dcfce7;color:#16a34a;padding:10px 18px;border-radius:8px;z-index:9999">
                ${successMsg}
            </div>
        </c:if>
        <div class="min-h-screen" style="background:var(--bg);">
            <header>
                <div class="header-inner">
                    <div class="logo">
                        <svg xmlns="http://www.w3.org/2000/svg" fill="none" stroke="currentColor" stroke-width="2"
                             stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24">
                        <path d="M11 20A7 7 0 0 1 9.8 6.1C15.5 5 17 4.48 19 2c1 2 2 4.18 2 8 0 5.5-4.78 10-10 10Z" />
                        <path d="M2 21c0-3 1.85-5.36 5.08-6C9.5 14.52 12 13 13 12" />
                        </svg>
                        Local Harvest Connect
                    </div>
                </div>
            </header>
            <div class="login-wrap">
                <div class="login-card">
                    <div class="login-icon">
                        <svg width="32" height="32" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <path
                            d="M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z" />
                        </svg>
                    </div>
                    <div class="login-title">Sign In</div>
                    <div class="login-sub">Access your Local Harvest Connect account</div>
                    <div style="background:var(--muted);border-radius:8px;padding:10px 14px;font-size:12px;color:var(--muted-fg);margin-bottom:16px;line-height:1.7">
                        💡 <strong>Demo logins:</strong> type <code>admin</code> for Admin · <code>farmer</code> for Farmer · <code>school</code> or <code>buyer</code> for Marketplace
                    </div>
                    <div class="form-group">
                        <label class="form-label">Username</label>
                        <input type="text" class="form-input" placeholder="Enter your username" id="login-user" />
                    </div>
                    <div class="form-group">
                        <div class="form-label-row">
                            <label class="form-label" style="margin:0">Password</label>
                            <a href="#" class="form-link">Forgot password?</a>
                        </div>
                        <input type="password" class="form-input" placeholder="Enter your password" id="login-pass" />
                    </div>
                    <div class="checkbox-row">
                        <input type="checkbox" id="remember" />
                        <label for="remember">Remember me on this device</label>
                    </div>
                    <form action="<c:url value='/login'/>" method="post">
                        <!-- Ensure inputs have the 'name' attribute for Spring Security -->
                        <input type="text" name="username" class="form-input" required />
                        <input type="password" name="password" class="form-input" required />

                        <button type="submit" class="btn btn-primary btn-full">Sign In</button>
                    </form>
                    <div class="login-footer">
                        <p>Don't have an account? <a href="register.jsp" class="form-link" style="font-weight:600"
                                                     onclick="navigate('register')">Register here</a></p>
                        <div class="login-terms">By signing in, you agree to our <a href="#" class="form-link">Terms of Service</a>
                            and <a href="#" class="form-link">Privacy Policy</a></div>
                    </div>
                </div>
            </div>
            <footer>
                <div class="footer-inner"><span>2026 Local Harvest Connect. All rights reserved.</span><span>Enterprise
                        Agricultural Platform v2.1.0</span></div>
            </footer>
        </div>
    </div>
    <!-- Override navigate() to use real URLs in Spring MVC -->
    <script>
        document.querySelector('form') && document.querySelector('form').addEventListener('submit', function (e) {
            e.preventDefault();
            window.location.href = '/login';
        });
    </script>

    <script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
