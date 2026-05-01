<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect — My Listings</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"/>
</head>
<body>

<c:if test="${not empty successMsg}">
  <div class="toast-success" style="position:fixed;top:16px;right:16px;background:#dcfce7;color:#16a34a;padding:10px 18px;border-radius:8px;z-index:9999">${successMsg}</div>
</c:if>
<c:if test="${not empty errorMsg}">
  <div style="position:fixed;top:16px;right:16px;background:#fee2e2;color:#dc2626;padding:10px 18px;border-radius:8px;z-index:9999">${errorMsg}</div>
</c:if>
<!-- Farmer Dashboard — Listings Tab -->
<!-- The HTML frontend is kept intact; forms POST to Spring MVC endpoints -->
<!-- Add Listing form action -->
<script>
  // Override addListing() to POST to Spring MVC
  function addListingSpring() {
    document.getElementById('form-add-listing').submit();
  }
  // Override saveListing() for edit
  function saveListingSpring() {
    document.getElementById('form-edit-listing').submit();
  }
</script>
<div class="min-h-screen">
      <header class="primary-header">
        <div class="header-inner">
          <div style="display:flex;align-items:center;gap:20px">
            <div class="logo">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" stroke="currentColor" stroke-width="2"
                stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24" style="width:22px;height:22px">
                <path d="M11 20A7 7 0 0 1 9.8 6.1C15.5 5 17 4.48 19 2c1 2 2 4.18 2 8 0 5.5-4.78 10-10 10Z" />
                <path d="M2 21c0-3 1.85-5.36 5.08-6C9.5 14.52 12 13 13 12" />
              </svg>
              Local Harvest Connect
            </div>
            <nav>
              <button class="active" onclick="switchFarmerTab('listings')">My Listings</button>
              <a href="#" onclick="navigate('marketplace')">Marketplace</a>
              <button onclick="switchFarmerTab('orders')">Orders</button>
              <button onclick="switchFarmerTab('analytics')">Analytics</button>
            </nav>
          </div>
          <div class="header-right">
            <button class="btn-icon"><svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"
                viewBox="0 0 24 24">
                <path d="M10.268 21a2 2 0 0 0 3.464 0" />
                <path
                  d="M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 8c0 4.499-1.411 5.956-2.738 7.326" />
              </svg></button>
            <div class="user-btn">
              <div class="user-avatar"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2"
                  viewBox="0 0 24 24">
                  <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2" />
                  <circle cx="12" cy="7" r="4" />
                </svg></div><span>John Farmer</span>
            </div>
            <button class="btn btn-outline" style="height:34px;font-size:12px;padding:0 12px;gap:6px" onclick="navigate('login')">
              <svg width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" x2="9" y1="12" y2="12"/>
              </svg>
              Logout
            </button>
          </div>
        </div>
      </header>
      <main>
        <div style="background:var(--primary);color:#fff;padding:9px 32px;display:flex;align-items:center;justify-content:space-between;flex-shrink:0">
          <span style="font-size:14px;font-weight:700">🌾 Farmer Dashboard — Listings, Orders &amp; Analytics</span>
          <span style="font-size:11px;opacity:.75">Local Harvest Connect · Farmer Portal</span>
        </div>
        <div class="main-inner">
          <div class="stats-grid">
            <div class="stat-card">
              <div>
                <div class="stat-label">Active Listings</div>
                <div class="stat-val" id="fstat-listings">0</div>
              </div>
              <div class="stat-icon stat-icon-green"><svg width="22" height="22" fill="none" stroke="currentColor"
                  stroke-width="2" viewBox="0 0 24 24">
                  <path
                    d="M11 21.73a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73z" />
                  <path d="M12 22V12" />
                  <polyline points="3.29 7 12 12 20.71 7" />
                  <path d="m7.5 4.27 9 5.15" />
                </svg></div>
            </div>
            <div class="stat-card">
              <div>
                <div class="stat-label">Total Orders</div>
                <div class="stat-val" id="fstat-orders">0</div>
              </div>
              <div class="stat-icon stat-icon-green"><svg width="22" height="22" fill="none" stroke="currentColor"
                  stroke-width="2" viewBox="0 0 24 24">
                  <circle cx="8" cy="21" r="1" />
                  <circle cx="19" cy="21" r="1" />
                  <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" />
                </svg></div>
            </div>
            <div class="stat-card">
              <div>
                <div class="stat-label">Est. Revenue (R)</div>
                <div class="stat-val" id="fstat-revenue">R 0</div>
              </div>
              <div class="stat-icon stat-icon-green"><svg width="22" height="22" fill="none" stroke="currentColor"
                  stroke-width="2" viewBox="0 0 24 24">
                  <line x1="12" x2="12" y1="2" y2="22" />
                  <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
                </svg></div>
            </div>
            <div class="stat-card">
              <div>
                <div class="stat-label">Total Views</div>
                <div class="stat-val" id="fstat-views">0</div>
              </div>
              <div class="stat-icon stat-icon-green"><svg width="22" height="22" fill="none" stroke="currentColor"
                  stroke-width="2" viewBox="0 0 24 24">
                  <path d="M16 7h6v6" />
                  <path d="m22 7-8.5 8.5-5-5L2 17" />
                </svg></div>
            </div>
          </div>

          <div class="tabs-list tabs-list-3">
            <button class="tab-btn active" id="ftab-listings" onclick="switchFarmerTab('listings')">
              <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path
                  d="M11 21.73a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73z" />
              </svg>
              My Listings
            </button>
            <button class="tab-btn" id="ftab-orders" onclick="switchFarmerTab('orders')">
              <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <circle cx="8" cy="21" r="1" />
                <circle cx="19" cy="21" r="1" />
                <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" />
              </svg>
              Orders
              <span id="farmer-orders-badge" class="tab-badge" style="display:none">0</span>
            </button>
            <button class="tab-btn" id="ftab-analytics" onclick="switchFarmerTab('analytics')">
              <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path d="M16 7h6v6" />
                <path d="m22 7-8.5 8.5-5-5L2 17" />
              </svg>
              Analytics
            </button>
          </div>

          <div id="fpanel-listings" class="tab-panel active">
            <div class="card">
              <div class="card-header">
                <div>
                  <div class="card-title">My Produce Listings</div>
                  <div class="card-desc">Manage your active produce listings in the marketplace</div>
                </div>
                <button class="btn btn-primary" onclick="openAddListing()">
                  <svg width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
                    <path d="M5 12h14" />
                    <path d="M12 5v14" />
                  </svg>
                  Add New Listing
                </button>
              </div>
              <div class="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Photo</th>
                      <th>Crop Name</th>
                      <th>Category</th>
                      <th class="text-right">Quantity</th>
                      <th class="text-right">Price/kg</th>
                      <th class="text-right">AI Suggested</th>
                      <th class="text-center">Status</th>
                      <th class="text-center">Views</th>
                      <th class="text-center">Orders</th>
                      <th class="text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody id="listings-tbody"></tbody>
                </table>
              </div>
            </div>
          </div>

          <div id="fpanel-orders" class="tab-panel">
              <div class="card">
              <div class="card-header">
                <div>
                  <div class="card-title">Incoming Orders</div>
                  <div class="card-desc">Orders placed by buyers for your produce — approve or reject each one</div>
                </div>
              </div>
              <div class="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Order ID</th>
                      <th>Image</th>
                      <th>Product</th>
                      <th>Buyer</th>
                      <th>Price/kg</th>
                      <th class="text-center">Status</th>
                      <th class="text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody id="orders-tbody">
                    <tr>
                      <td colspan="7" style="text-align:center;padding:48px;color:var(--muted-fg)">
                        No incoming orders yet. Orders placed by buyers will appear here.
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
          <div id="fpanel-analytics" class="tab-panel">
            <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:14px;margin-bottom:20px" id="analytics-kpis"></div>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px">
              <div class="card">
                <div class="card-header"><div class="card-title">Revenue by Crop (R)</div></div>
                <div style="padding:16px 20px" id="analytics-bar"></div>
              </div>
              <div class="card">
                <div class="card-header"><div class="card-title">Listings by Status</div></div>
                <div style="padding:16px 20px" id="analytics-status"></div>
              </div>
              <div class="card" style="grid-column:1/-1">
                <div class="card-header"><div class="card-title">Incoming Orders Summary</div></div>
                <div style="padding:16px 20px" id="analytics-orders-summary"></div>
              </div>
            </div>
          </div>
        </div>
      </main>
      <footer>
        <div class="footer-inner"><span>2026 Local Harvest Connect. All rights reserved.</span><span>Enterprise
            Agricultural Platform v2.1.0</span></div>
      </footer>
    </div>
  </div>
<!-- Hidden Spring MVC forms (mirror the modal actions) -->
<form id="form-add-listing"  method="post" action="${pageContext.request.contextPath}/farmer/listings/add"    enctype="multipart/form-data" style="display:none">
  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
  <input type="hidden" id="spring-crop-name"     name="cropName"/>
  <input type="hidden" id="spring-category"      name="category"/>
  <input type="hidden" id="spring-qty"           name="qty"/>
  <input type="hidden" id="spring-price"         name="price"/>
  <input type="hidden" id="spring-location"      name="location"/>
</form>
<form id="form-edit-listing"  method="post" action="${pageContext.request.contextPath}/farmer/listings/edit"  style="display:none">
  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
  <input type="hidden" id="spring-edit-id"       name="id"/>
  <input type="hidden" id="spring-edit-name"     name="cropName"/>
  <input type="hidden" id="spring-edit-category" name="category"/>
  <input type="hidden" id="spring-edit-qty"      name="qty"/>
  <input type="hidden" id="spring-edit-price"    name="price"/>
</form>
<form id="form-delete-listing" method="post" action="${pageContext.request.contextPath}/farmer/listings/delete" style="display:none">
  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
  <input type="hidden" id="spring-delete-id" name="id"/>
</form>
<!-- ===================== MY ORDERS MODAL (BUYER ORDER TRACKING) ===================== -->
  <div class="modal-overlay" id="modal-my-orders">
    <div class="modal" style="max-width:680px">
      <div class="modal-header">
        <div class="modal-title">
          <svg width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path d="M9 12h6"/><path d="M9 16h6"/><path d="M9 8h6"/>
            <path d="M5 3a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2z"/>
          </svg>
          My Order History
        </div>
        <button class="modal-close" onclick="closeModal('modal-my-orders')">✕</button>
      </div>
      <div class="modal-body" style="padding:0;max-height:520px;overflow-y:auto" id="my-orders-body">
      </div>
      <div class="modal-footer">
        <button class="btn btn-outline" onclick="closeModal('modal-my-orders')">Close</button>
        <button class="btn btn-primary" onclick="closeModal('modal-my-orders');openCart()">
          <svg width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
            <circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/>
            <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/>
          </svg>
          Back to Cart
        </button>
      </div>
    </div>
  </div>

  <!-- ===================== CART MODAL (BUYER VIEW) ===================== -->
  <div class="modal-overlay" id="modal-cart">
    <div class="modal" style="max-width:600px">
      <div class="modal-header">
        <div class="modal-title">
          <svg width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/>
            <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/>
          </svg>
          My Cart
        </div>
        <button class="modal-close" onclick="closeModal('modal-cart')">✕</button>
      </div>
      <div class="modal-body" style="padding:0">
        <div id="cart-items" style="max-height:420px;overflow-y:auto"></div>
        <div id="cart-footer" style="padding:16px 24px;border-top:1px solid var(--border);display:flex;justify-content:space-between;align-items:center">
          <div style="font-size:13px;color:var(--muted-fg)">Total</div>
          <div id="cart-total" style="font-size:20px;font-weight:700;color:var(--primary)">R 0.00</div>
        </div>
      </div>
      <div class="modal-footer">
        <button class="btn btn-outline" onclick="closeModal('modal-cart')">Continue Shopping</button>
        <button class="btn btn-outline" onclick="closeModal('modal-cart');openMyOrders()" style="gap:6px">
          <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path d="M9 12h6"/><path d="M9 16h6"/><path d="M9 8h6"/>
            <path d="M5 3a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2z"/>
          </svg>
          Order History
        </button>
        <button class="btn btn-primary" onclick="checkoutCart()">
          <svg width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
            <path d="M5 12h14"/><path d="m12 5 7 7-7 7"/>
          </svg>
          Checkout
        </button>
      </div>
    </div>
  </div>

  <!-- ===================== MY ORDERS TRACKING MODAL (BUYER) ===================== -->
  <div class="modal-overlay" id="modal-my-orders">
    <div class="modal" style="max-width:680px">
      <div class="modal-header">
        <div class="modal-title">
          <svg width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path d="M9 12h6"/><path d="M9 16h6"/><path d="M9 8h6"/>
            <path d="M5 3a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2z"/>
          </svg>
          My Orders
        </div>
        <button class="modal-close" onclick="closeModal('modal-my-orders')">✕</button>
      </div>
      <div class="modal-body" style="padding:0;max-height:520px;overflow-y:auto" id="my-orders-body">
      </div>
      <div class="modal-footer">
        <button class="btn btn-outline" onclick="closeModal('modal-my-orders')">Close</button>
        <button class="btn btn-primary" onclick="closeModal('modal-my-orders');openCart()">
          <svg width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
            <circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/>
            <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/>
          </svg>
          Go to Cart
        </button>
      </div>
    </div>
  </div>

  

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
