<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect — My Cart</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"/>
</head>
<body>

<div style="background:var(--primary);color:#fff;padding:9px 32px;display:flex;align-items:center;justify-content:space-between">
  <span style="font-size:14px;font-weight:700">🛒 My Cart</span>
  <a href="${pageContext.request.contextPath}/logout" style="color:#fff;font-size:12px">Logout</a>
</div>
<div style="padding:24px 32px">
  <div class="card">
    <div class="card-header"><div class="card-title">Cart Items</div></div>
    <div class="table-wrap">
      <table>
        <thead><tr><th>Product</th><th>Qty</th><th>Total</th><th>Status</th><th>Action</th></tr></thead>
        <tbody>
          <c:choose>
            <c:when test="${empty cartItems}">
              <tr><td colspan="5" style="text-align:center;padding:40px;color:var(--muted-fg)">Your cart is empty. <a href="${pageContext.request.contextPath}/marketplace">Browse Marketplace</a></td></tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="item" items="${cartItems}">
                <tr>
                  <td style="font-weight:600">${item.produce.cropName}</td>
                  <td>${item.quantityRequested} kg</td>
                  <td>R <fmt:formatNumber value="${item.totalPrice}" pattern="#,##0.00"/></td>
                  <td><span class="status-badge status-pending">⏳ Pending</span></td>
                  <td>
                    <form method="post" action="${pageContext.request.contextPath}/orders/cancel" style="display:inline">
                      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                      <input type="hidden" name="orderId" value="${item.id}"/>
                      <button type="submit" class="act-btn delete" title="Remove">🗑</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
    <c:if test="${not empty cartItems}">
      <div style="padding:16px 20px;border-top:1px solid var(--border);display:flex;justify-content:space-between;align-items:center">
        <strong>Total: R <fmt:formatNumber value="${total}" pattern="#,##0.00"/></strong>
        <a href="${pageContext.request.contextPath}/marketplace" class="btn btn-primary">Continue Shopping</a>
      </div>
    </c:if>
  </div>
</div>

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
