<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect — Create Account</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"/>
</head>
<body>

<c:if test="${not empty errorMsg}">
  <div style="position:fixed;top:16px;right:16px;background:#fee2e2;color:#dc2626;padding:10px 18px;border-radius:8px;z-index:9999">${errorMsg}</div>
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
      <div class="register-wrap">
        <div class="register-card">
          <div class="login-title" style="margin-bottom:4px">Create Account</div>
          <div class="login-sub">Join the Local Harvest Connect platform</div>
          <div class="form-group" style="margin-top:20px">
            <label class="form-label">Account Type</label>
            <div class="radio-group">
              <label class="radio-option"><input type="radio" name="actype" value="farmer" checked />
                <label>Farmer</label></label>
              <label class="radio-option"><input type="radio" name="actype" value="buyer" /> <label>Buyer
                  (School/Restaurant)</label></label>
            </div>
          </div>
          <div class="register-grid">
            <div class="form-group"><label class="form-label">First Name</label><input class="form-input"
                placeholder="First name" /></div>
            <div class="form-group"><label class="form-label">Last Name</label><input class="form-input"
                placeholder="Last name" /></div>
            <div class="form-group"><label class="form-label">Email</label><input type="email" class="form-input"
                placeholder="Email address" /></div>
            <div class="form-group"><label class="form-label">Phone</label><input class="form-input"
                placeholder="+27 xx xxx xxxx" /></div>
            <div class="form-group"><label class="form-label">Date of Birth</label><input type="date" class="form-input"
                value="2000-01-01" /></div>
            <div class="form-group"><label class="form-label">ID / Passport Number</label><input class="form-input"
                placeholder="SA ID or passport" /></div>
            <div class="form-group"><label class="form-label">Username</label><input class="form-input"
                placeholder="Choose username" /></div>
            <div class="form-group"><label class="form-label">Password</label><input type="password" class="form-input"
                placeholder="Create password" /></div>
          </div>
          <div class="form-group" style="margin-top:14px"><label class="form-label">Province</label>
            <select class="form-input select-input" style="height:44px">
              <option value="Gauteng" selected>Gauteng</option>
              <option value="Western Cape">Western Cape</option>
              <option value="KwaZulu-Natal">KwaZulu-Natal</option>
              <option value="Eastern Cape">Eastern Cape</option>
              <option value="Free State">Free State</option>
              <option value="Limpopo">Limpopo</option>
              <option value="Mpumalanga">Mpumalanga</option>
              <option value="North West">North West</option>
              <option value="Northern Cape">Northern Cape</option>
            </select>
          </div>
          <div class="form-group" style="margin-top:10px">
            <label class="form-label">Farm / Organisation Size</label>
            <select class="form-input select-input" style="height:44px">
              <option value="small" selected>Small (under 10 ha)</option>
              <option value="medium">Medium (10–50 ha)</option>
              <option value="large">Large (50+ ha)</option>
              <option value="school">School / Institution</option>
              <option value="restaurant">Restaurant / Business</option>
            </select>
          </div>
          <div class="check-row" style="margin-top:14px;gap:10px">
            <input type="checkbox" id="reg-terms" checked />
            <label for="reg-terms" style="font-size:13px;color:var(--muted-fg)">I agree to the
              <a href="#" class="form-link">Terms of Service</a> and
              <a href="#" class="form-link">Privacy Policy</a></label>
          </div>
          <div class="check-row" style="margin-top:8px;gap:10px">
            <input type="checkbox" id="reg-newsletter" />
            <label for="reg-newsletter" style="font-size:13px;color:var(--muted-fg)">Send me market price updates and harvest alerts</label>
          </div>
          <button class="btn btn-primary btn-full" style="margin-top:20px" onclick="navigate('login')">Create
            Account</button>
          <div style="text-align:center;margin-top:16px;font-size:13px;color:var(--muted-fg)">Already have an account?
            <a href="#" class="form-link" style="font-weight:600" onclick="navigate('login')">Sign in</a>
          </div>
        </div>
      </div>
      <footer>
        <div class="footer-inner"><span>2026 Local Harvest Connect. All rights reserved.</span><span>Enterprise
            Agricultural Platform v2.1.0</span></div>
      </footer>
    </div>
  </div>

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
