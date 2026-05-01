<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect — Reports</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"/>
</head>
<body>

<div style="background:var(--primary);color:#fff;padding:9px 32px;display:flex;align-items:center;justify-content:space-between">
  <span style="font-size:14px;font-weight:700">📊 Admin Reports</span>
  <a href="${pageContext.request.contextPath}/logout" style="color:#fff;font-size:12px">Logout</a>
</div>
<div style="padding:24px 32px">
  <!-- KPI cards -->
  <div class="stats-grid" style="display:grid;grid-template-columns:repeat(4,1fr);gap:14px;margin-bottom:20px">
    <div class="stat-card"><div><div class="stat-label">Pending Verifications</div><div class="stat-val text-amber">${pendingCount}</div></div></div>
    <div class="stat-card"><div><div class="stat-label">Active Farmers</div><div class="stat-val">${activeFarmers}</div></div></div>
    <div class="stat-card"><div><div class="stat-label">Total Orders</div><div class="stat-val">${totalOrders}</div></div></div>
    <div class="stat-card"><div><div class="stat-label">Active Listings</div><div class="stat-val">${fn:length(allListings)}</div></div></div>
  </div>

  <!-- Orders table -->
  <div class="card" style="margin-bottom:16px">
    <div class="card-header">
      <div class="card-title">All Orders</div>
      <form method="post" action="${pageContext.request.contextPath}/reports/generate">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <input type="hidden" name="reportType" value="PROCUREMENT_LOG"/>
        <button type="submit" class="btn btn-outline">Export CSV</button>
      </form>
    </div>
    <div class="table-wrap">
      <table>
        <thead><tr><th>ID</th><th>Buyer</th><th>Product</th><th>Qty</th><th>Total</th><th>Status</th><th>Date</th></tr></thead>
        <tbody>
          <c:forEach var="order" items="${allOrders}">
            <tr>
              <td class="td-mono">ORD-${order.id}</td>
              <td>${order.buyer.fullName}</td>
              <td>${order.produce.cropName}</td>
              <td>${order.quantityRequested} kg</td>
              <td>R <fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></td>
              <td><span class="status-badge status-${order.status.toString().toLowerCase()}">${order.status}</span></td>
              <td><fmt:formatDate value="${order.orderDate}" pattern="dd MMM yyyy"/></td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>
  <a href="${pageContext.request.contextPath}/admin" class="btn btn-outline">← Back to Admin</a>
</div>

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
