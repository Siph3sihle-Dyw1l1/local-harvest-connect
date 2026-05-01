<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core"     %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"      %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Local Harvest Connect — Marketplace</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"/>
</head>
<body>

<c:if test="${not empty successMsg}">
  <div style="position:fixed;top:16px;right:16px;background:#dcfce7;color:#16a34a;padding:10px 18px;border-radius:8px;z-index:9999">${successMsg}</div>
</c:if>
<c:if test="${not empty errorMsg}">
  <div style="position:fixed;top:16px;right:16px;background:#fee2e2;color:#dc2626;padding:10px 18px;border-radius:8px;z-index:9999">${errorMsg}</div>
</c:if>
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
              <a href="#" onclick="navigate('login')">My Account</a>
              <a class="active">Marketplace</a>
              <a href="#" onclick="openMyOrders()">Orders</a>
              <a href="#">Messages</a>
            </nav>
          </div>
          <div class="header-right">
            <button class="btn-icon" style="position:relative" onclick="openCart()"><svg width="20" height="20" fill="none"
                stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <circle cx="8" cy="21" r="1" />
                <circle cx="19" cy="21" r="1" />
                <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" />
              </svg><span class="badge-dot">0</span></button>
            <div class="user-btn">
              <div class="user-avatar"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2"
                  viewBox="0 0 24 24">
                  <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2" />
                  <circle cx="12" cy="7" r="4" />
                </svg></div><span>Metro School</span>
            </div>
          </div>
        </div>
      </header>
      <div style="background:var(--card);border-bottom:1px solid var(--border);padding:14px 24px;">
        <div style="max-width:1200px;margin:auto;display:flex;gap:12px;align-items:center;">
          <div style="position:relative;flex:1"><svg
              style="position:absolute;left:12px;top:50%;transform:translateY(-50%);color:var(--muted-fg)" width="16"
              height="16" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path d="m21 21-4.34-4.34" />
              <circle cx="11" cy="11" r="8" />
            </svg><input class="form-input" style="padding-left:38px;height:42px"
              placeholder="Search for produce, farmers, or locations..." id="mkt-search"
              oninput="applyMarketFilters()" /></div>
          <select class="select-input" style="width:180px;height:42px" id="mkt-cat" onchange="applyMarketFilters()">
            <option value="">All Categories</option>
            <option>Vegetables</option>
            <option>Fruits</option>
            <option>Grains</option>
            <option>Leafy Greens</option>
            <option>Dairy</option>
          </select>
          <button class="btn btn-outline" id="filter-toggle-btn" style="height:42px;gap:6px" onclick="toggleFilterSidebar()"><svg width="14" height="14" fill="none"
              stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path d="M10 5H3" />
              <path d="M12 19H3" />
              <path d="M14 3v4" />
              <path d="M16 17v4" />
              <path d="M21 12h-9" />
              <path d="M21 19h-5" />
              <path d="M21 5h-7" />
              <path d="M8 10v4" />
              <path d="M8 12H3" />
            </svg><span id="filter-btn-label">Filters</span></button>
        </div>
      </div>
      <main>
        <div style="background:var(--primary);color:#fff;padding:9px 32px;display:flex;align-items:center;justify-content:space-between;flex-shrink:0">
          <span style="font-size:14px;font-weight:700">🛒 Marketplace — Browse &amp; Buy Local Produce</span>
          <span style="font-size:11px;opacity:.75">Local Harvest Connect · Buyer Portal</span>
        </div>
        <div class="main-inner">
          <div class="marketplace-layout">
            <aside class="marketplace-sidebar hidden" id="filter-sidebar">
              <div class="filter-card">
                <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:16px">
                  <div class="filter-title"><svg width="14" height="14" fill="none" stroke="currentColor"
                      stroke-width="2" viewBox="0 0 24 24">
                      <path
                        d="M10 20a1 1 0 0 0 .553.895l2 1A1 1 0 0 0 14 21v-7a2 2 0 0 1 .517-1.341L21.74 4.67A1 1 0 0 0 21 3H3a1 1 0 0 0-.742 1.67l7.225 7.989A2 2 0 0 1 10 14z" />
                    </svg> Filters</div>
                  <button
                    style="background:none;border:none;cursor:pointer;font-size:12px;color:var(--muted-fg);font-family:inherit" onclick="clearMarketFilters()">Clear
                    All</button>
                </div>
                <div class="filter-section">
                  <label>Proximity Filter</label>
                  <input type="range" class="filter-range" min="5" max="100" value="50" id="mkt-km"
                    oninput="document.getElementById('km-val').textContent=this.value; applyMarketFilters()" />
                  <div class="range-labels"><span>Within</span><span class="range-val"><span id="km-val">50</span>
                      km</span></div>
                  <div
                    style="background:var(--muted);border-radius:8px;padding:10px;font-size:11.5px;color:var(--muted-fg);margin-top:8px;display:flex;align-items:center;gap:6px">
                    <svg width="12" height="12" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                      <path
                        d="M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0" />
                      <circle cx="12" cy="10" r="3" />
                    </svg>
                    Your location: Sandton, Johannesburg
                  </div>
                </div>
                <div class="filter-section">
                  <label>Price Range (per kg)</label>
                  <div class="price-inputs"><input type="number" class="price-input" id="mkt-min" placeholder="Min" oninput="applyMarketFilters()" /><span
                      style="color:var(--muted-fg)">–</span><input type="number" class="price-input" id="mkt-max"
                      placeholder="Max" oninput="applyMarketFilters()" /></div>
                </div>
                <div class="filter-section">
                  <label>Product Type</label>
                  <div class="check-row"><input type="checkbox" id="ch-organic" onchange="applyMarketFilters()" /><label for="ch-organic">Organic
                      Only</label></div>
                  <div class="check-row"><input type="checkbox" id="ch-cert" onchange="applyMarketFilters()" /><label for="ch-cert">Certified
                      Farms</label></div>
                  <div class="check-row"><input type="checkbox" id="ch-bulk" onchange="applyMarketFilters()" /><label for="ch-bulk">Bulk Orders
                      Available</label></div>
                </div>
                <div class="filter-section">
                  <label>Minimum Rating</label>
                  <div class="stars" id="star-filter">
                    <button class="star-btn" onclick="setStars(1)">⭐</button>
                    <button class="star-btn" onclick="setStars(2)">⭐</button>
                    <button class="star-btn" onclick="setStars(3)">⭐</button>
                    <button class="star-btn" onclick="setStars(4)">⭐</button>
                    <button class="star-btn" onclick="setStars(5)">☆</button>
                    <span style="font-size:12px;color:var(--muted-fg);margin-left:6px">& up</span>
                  </div>
                </div>
                <button class="apply-btn" onclick="applyMarketFilters()">Apply Filters</button>
              </div>
            </aside>
            <div class="marketplace-main">
              <div class="products-header">
                <div>
                  <h2 id="product-count">6 Products Available</h2>
                  <p>Fresh produce within 50km of your location</p>
                </div>
              </div>
              <div class="products-grid" id="products-grid"></div>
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

<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
