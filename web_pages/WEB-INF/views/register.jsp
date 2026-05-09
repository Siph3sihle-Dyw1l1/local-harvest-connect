<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect - Create Account</title>
  <link rel="stylesheet" href="<c:url value='/static/css/style.css'/>">
</head>
<body>

<c:if test="${not empty errorMsg}">
  <div style="position:fixed;top:16px;right:16px;background:#fee2e2;color:#dc2626;padding:10px 18px;border-radius:8px;z-index:9999">${errorMsg}</div>
</c:if>
<c:if test="${not empty successMsg}">
  <div style="position:fixed;top:16px;right:16px;background:#dcfce7;color:#166534;padding:10px 18px;border-radius:8px;z-index:9999">${successMsg}</div>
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

      <form id="register-form" action="<c:url value='/register'/>" method="post" enctype="multipart/form-data">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

        <div class="form-group" style="margin-top:20px">
          <label class="form-label">Account Type</label>
          <div class="radio-group">
            <label class="radio-option">
              <input type="radio" name="role" id="role-farmer" value="FARMER" checked onchange="updateRoleStyle()" />
              <label>Farmer</label>
            </label>
            <label class="radio-option">
              <input type="radio" name="role" id="role-buyer" value="BUYER" onchange="updateRoleStyle()" />
              <label>Buyer (School/Restaurant)</label>
            </label>
          </div>
        </div>

        <div class="register-grid">
          <div class="form-group">
            <label class="form-label" for="fullName">Full Name</label>
            <input class="form-input" id="fullName" name="fullName" placeholder="Full name" required />
          </div>
          <div class="form-group">
            <label class="form-label" for="username">Username</label>
            <input class="form-input" id="username" name="username" placeholder="Choose username" required minlength="3" maxlength="30" />
          </div>
          <div class="form-group">
            <label class="form-label" for="email">Email</label>
            <input type="email" class="form-input" id="email" name="email" placeholder="Email address" />
          </div>
          <div class="form-group">
            <label class="form-label" for="phone">Phone</label>
            <input class="form-input" id="phone" name="phone" placeholder="+27 xx xxx xxxx" />
          </div>
          <div class="form-group">
            <label class="form-label" for="password">Password</label>
            <input type="password" class="form-input" id="password" name="password" placeholder="Create password" required minlength="6" />
          </div>
          <div class="form-group">
            <label class="form-label" for="confirmPassword">Confirm Password</label>
            <input type="password" class="form-input" id="confirmPassword" name="confirmPassword" placeholder="Repeat password" required minlength="6" />
          </div>
          <div class="form-group">
            <label class="form-label" for="province">Province</label>
            <select class="form-input select-input" id="province" name="province" style="height:44px">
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
          <div class="form-group">
            <label class="form-label" for="organisationSize">Farm / Organisation Size</label>
            <select class="form-input select-input" id="organisationSize" name="organisationSize" style="height:44px">
              <option value="Small (under 10 ha)" selected>Small (under 10 ha)</option>
              <option value="Medium (10-50 ha)">Medium (10-50 ha)</option>
              <option value="Large (50+ ha)">Large (50+ ha)</option>
              <option value="School / Institution">School / Institution</option>
              <option value="Restaurant / Business">Restaurant / Business</option>
            </select>
          </div>
          <div class="form-group farmer-only" style="display:none">
            <label class="form-label" for="city">City</label>
            <input class="form-input" id="city" name="city" placeholder="e.g. Polokwane" />
          </div>
          <div class="form-group farmer-only" style="display:none">
            <label class="form-label" for="gpsLocation">GPS Location</label>
            <input class="form-input" id="gpsLocation" name="gpsLocation" placeholder="-25.7479, 28.2293" />
          </div>
          <div class="form-group farmer-only" style="display:none">
            <label class="form-label" for="idNumber">ID Number</label>
            <input class="form-input" id="idNumber" name="idNumber" placeholder="South African ID number" />
          </div>
          <div class="form-group farmer-only" style="display:none">
            <label class="form-label" for="farmSizeHectares">Farm Size (ha)</label>
            <input type="number" class="form-input" id="farmSizeHectares" name="farmSizeHectares" min="0.1" step="0.1" placeholder="e.g. 12.5" />
          </div>
        </div>

        <div class="farmer-only" style="display:none;margin-top:14px">
          <div class="form-group">
            <label class="form-label" for="idDocument">National ID Document (PDF)</label>
            <input type="file" class="form-input" id="idDocument" name="idDocument" accept=".pdf,application/pdf" />
          </div>
          <div class="form-group" style="margin-top:10px">
            <label class="form-label" for="landDeedDocument">Land Deed Document (PDF)</label>
            <input type="file" class="form-input" id="landDeedDocument" name="landDeedDocument" accept=".pdf,application/pdf" />
          </div>
          <div class="form-group" style="margin-top:10px">
            <label class="form-label" for="farmRegistrationDocument">Farm Registration Document (PDF)</label>
            <input type="file" class="form-input" id="farmRegistrationDocument" name="farmRegistrationDocument" accept=".pdf,application/pdf" />
          </div>
        </div>

        <div class="check-row" style="margin-top:14px;gap:10px">
          <input type="checkbox" id="reg-terms" checked required />
          <label for="reg-terms" style="font-size:13px;color:var(--muted-fg)">I agree to the
            <a href="#" class="form-link">Terms of Service</a> and
            <a href="#" class="form-link">Privacy Policy</a></label>
        </div>
        <div class="check-row" style="margin-top:8px;gap:10px">
          <input type="checkbox" id="reg-newsletter" />
          <label for="reg-newsletter" style="font-size:13px;color:var(--muted-fg)">Send me market price updates and harvest alerts</label>
        </div>

        <button type="submit" class="btn btn-primary btn-full" style="margin-top:20px">Create Account</button>
        <div style="text-align:center;margin-top:16px;font-size:13px;color:var(--muted-fg)">Already have an account?
          <a href="<c:url value='/login'/>" class="form-link" style="font-weight:600">Sign in</a>
        </div>
      </form>
    </div>
  </div>

  <footer>
    <div class="footer-inner"><span>2026 Local Harvest Connect. All rights reserved.</span><span>Enterprise Agricultural Platform v2.1.0</span></div>
  </footer>
</div>

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
<script>
  function updateRoleStyle() {
    var farmer = document.getElementById('role-farmer').checked;
    document.querySelectorAll('.farmer-only').forEach(function(el) {
      el.style.display = farmer ? '' : 'none';
    });
    ['city', 'gpsLocation', 'idNumber', 'farmSizeHectares', 'idDocument',
     'landDeedDocument', 'farmRegistrationDocument'].forEach(function(id) {
      var field = document.getElementById(id);
      if (field) {
        field.required = farmer;
      }
    });
  }

  document.getElementById('register-form').addEventListener('submit', function(e) {
    var password = document.getElementById('password').value;
    var confirmPassword = document.getElementById('confirmPassword').value;
    var farmer = document.getElementById('role-farmer').checked;

    if (password !== confirmPassword) {
      e.preventDefault();
      alert('Passwords do not match. Please try again.');
      document.getElementById('confirmPassword').focus();
      return;
    }

    if (farmer) {
      var gps = document.getElementById('gpsLocation').value;
      if (gps.indexOf(',') === -1) {
        e.preventDefault();
        alert('GPS location must be in latitude,longitude format.');
        document.getElementById('gpsLocation').focus();
      }
    }
  });

  updateRoleStyle();
</script>
</body>
</html>
