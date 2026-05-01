<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect — Analytics</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"/>
</head>
<body>

<div style="background:var(--primary);color:#fff;padding:9px 32px;display:flex;align-items:center;justify-content:space-between">
  <span style="font-size:14px;font-weight:700">🌾 Farmer Dashboard — Analytics</span>
  <a href="${pageContext.request.contextPath}/logout" style="color:#fff;font-size:12px">Logout</a>
</div>
<div style="padding:24px 32px">
  <div class="stats-grid" style="display:grid;grid-template-columns:repeat(4,1fr);gap:14px;margin-bottom:20px">
    <div class="stat-card"><div><div class="stat-label">Active Listings</div><div class="stat-val">${activeCount}</div></div></div>
    <div class="stat-card"><div><div class="stat-label">Total Incoming Orders</div><div class="stat-val">${fn:length(orders)}</div></div></div>
    <div class="stat-card"><div><div class="stat-label">Est. Revenue (R)</div><div class="stat-val">R <fmt:formatNumber value="${estRevenue}" pattern="#,##0.00"/></div></div></div>
    <div class="stat-card"><div><div class="stat-label">Pending Orders</div><div class="stat-val">${pendingOrders}</div></div></div>
  </div>
  <div style="margin-top:16px">
    <a href="${pageContext.request.contextPath}/farmer/listings" class="btn btn-outline">← Back to Listings</a>
  </div>
</div>

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
