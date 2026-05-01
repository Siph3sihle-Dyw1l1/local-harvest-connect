<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect — Incoming Orders</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"/>
</head>
<body>

<c:if test="${not empty successMsg}">
  <div style="position:fixed;top:16px;right:16px;background:#dcfce7;color:#16a34a;padding:10px 18px;border-radius:8px;z-index:9999">${successMsg}</div>
</c:if>
<!-- Incoming Orders — rendered server-side from farmerOrders attribute -->
<div class="page active" id="page-farmer">
  <div class="min-h-screen">
    <!-- Re-use farmer header -->
    <div style="background:var(--primary);color:#fff;padding:9px 32px;display:flex;align-items:center;justify-content:space-between">
      <span style="font-size:14px;font-weight:700">🌾 Farmer Dashboard — Incoming Orders</span>
      <a href="${pageContext.request.contextPath}/logout" style="color:#fff;font-size:12px">Logout</a>
    </div>
    <div style="padding:24px 32px">
      <div class="card">
        <div class="card-header">
          <div class="card-title">Incoming Orders</div>
          <div class="card-desc">Orders placed by buyers — approve or reject each one</div>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Order ID</th><th>Product</th><th>Buyer</th>
                <th>Qty</th><th>Total (R)</th><th>Date</th>
                <th class="text-center">Status</th><th class="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              <c:choose>
                <c:when test="${empty orders}">
                  <tr><td colspan="8" style="text-align:center;padding:40px;color:var(--muted-fg)">No incoming orders yet.</td></tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="order" items="${orders}">
                    <tr>
                      <td class="td-mono">ORD-${order.id}</td>
                      <td style="font-weight:600">${order.produce.cropName}</td>
                      <td>${order.buyer.fullName}</td>
                      <td>${order.quantityRequested} kg</td>
                      <td>R <fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></td>
                      <td><fmt:formatDate value="${order.orderDate}" pattern="dd MMM yyyy"/></td>
                      <td class="td-center">
                        <span class="status-badge status-${order.status.toString().toLowerCase()}">
                          ${order.status}
                        </span>
                      </td>
                      <td class="td-right">
                        <c:if test="${order.status == 'PENDING'}">
                          <form method="post" action="${pageContext.request.contextPath}/farmer/orders/approve" style="display:inline">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <input type="hidden" name="orderId" value="${order.id}"/>
                            <button type="submit" class="act-btn approve" title="Approve">✓</button>
                          </form>
                          <form method="post" action="${pageContext.request.contextPath}/farmer/orders/reject" style="display:inline">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <input type="hidden" name="orderId" value="${order.id}"/>
                            <button type="submit" class="act-btn reject" title="Reject">✕</button>
                          </form>
                        </c:if>
                      </td>
                    </tr>
                  </c:forEach>
                </c:otherwise>
              </c:choose>
            </tbody>
          </table>
        </div>
      </div>
      <div style="margin-top:16px">
        <a href="${pageContext.request.contextPath}/farmer/listings" class="btn btn-outline">← Back to Listings</a>
      </div>
    </div>
  </div>
</div>

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
