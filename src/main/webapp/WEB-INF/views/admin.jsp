<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8"/>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <title>Local Harvest Connect — Admin Console</title>
        <link rel="stylesheet" href="<c:url value='/static/css/style.css'/>">
    </head>
    <body>

        <c:if test="${not empty successMsg}">
            <div style="position:fixed;top:16px;right:16px;background:#dcfce7;color:#16a34a;padding:10px 18px;border-radius:8px;z-index:9999">${successMsg}</div>
        </c:if>
        <c:if test="${not empty errorMsg}">
            <div style="position:fixed;top:16px;right:16px;background:#fee2e2;color:#dc2626;padding:10px 18px;border-radius:8px;z-index:9999">${errorMsg}</div>
        </c:if>
        <div class="min-h-screen">
            <header>
                <div class="header-inner">
                    <div style="display:flex;align-items:center;gap:12px">
                        <div class="logo">
                            <svg xmlns="http://www.w3.org/2000/svg" fill="none" stroke="currentColor" stroke-width="2"
                                 stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24" style="width:22px;height:22px">
                            <path d="M11 20A7 7 0 0 1 9.8 6.1C15.5 5 17 4.48 19 2c1 2 2 4.18 2 8 0 5.5-4.78 10-10 10Z" />
                            <path d="M2 21c0-3 1.85-5.36 5.08-6C9.5 14.52 12 13 13 12" />
                            </svg>
                            Local Harvest Connect
                        </div>
                        <span class="badge badge-admin"><svg width="10" height="10" fill="none" stroke="currentColor"
                                                             stroke-width="2" viewBox="0 0 24 24">
                            <path
                                d="M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z" />
                            </svg> ADMIN</span>
                    </div>
                    <div class="header-right">
                        <button class="btn-icon"><svg width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"
                                                      viewBox="0 0 24 24">
                            <path d="M10.268 21a2 2 0 0 0 3.464 0" />
                            <path
                                d="M3.262 15.326A1 1 0 0 0 4 17h16a1 1 0 0 0 .74-1.673C19.41 13.956 18 12.499 18 8A6 6 0 0 0 6 8c0 4.499-1.411 5.956-2.738 7.326" />
                            </svg><span class="badge-dot">3</span></button>
                        <div class="user-btn">
                            <div class="user-avatar"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2"
                                                          viewBox="0 0 24 24">
                                <path
                                    d="M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z" />
                                </svg></div><span>Admin User</span>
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
                <div class="main-inner">
                    <div class="page-heading">
                        <h1><svg width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                            <path
                                d="M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z" />
                            </svg>Admin Command Center</h1>
                        <p>Manage farmer verifications and monitor market activity</p>
                    </div>
                    <div class="stats-grid">
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Pending Verifications</div>
                                <div class="stat-val text-amber" id="astat-pending">3</div>
                            </div>
                            <div class="stat-icon stat-icon-amber"><svg width="22" height="22" fill="none" stroke="currentColor"
                                                                        stroke-width="2" viewBox="0 0 24 24">
                                <path d="M12 6v6l4 2" />
                                <circle cx="12" cy="12" r="10" />
                                </svg></div>
                        </div>
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Active Farmers</div>
                                <div class="stat-val" id="astat-active">0</div>
                            </div>
                            <div class="stat-icon stat-icon-green"><svg width="22" height="22" fill="none" stroke="currentColor"
                                                                        stroke-width="2" viewBox="0 0 24 24">
                                <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                                <path d="M16 3.128a4 4 0 0 1 0 7.744" />
                                <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
                                <circle cx="9" cy="7" r="4" />
                                </svg></div>
                        </div>
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Total Orders (System)</div>
                                <div class="stat-val" id="astat-orders">0</div>
                            </div>
                            <div class="stat-icon stat-icon-green"><svg width="22" height="22" fill="none" stroke="currentColor"
                                                                        stroke-width="2" viewBox="0 0 24 24">
                                <line x1="12" x2="12" y1="2" y2="22" />
                                <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
                                </svg></div>
                        </div>
                        <div class="stat-card">
                            <div>
                                <div class="stat-label">Rejected Farmers</div>
                                <div class="stat-val text-red" id="astat-rejected">0</div>
                            </div>
                            <div class="stat-icon stat-icon-red"><svg width="22" height="22" fill="none" stroke="currentColor"
                                                                      stroke-width="2" viewBox="0 0 24 24">
                                <path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3" />
                                <path d="M12 9v4" />
                                <path d="M12 17h.01" />
                                </svg></div>
                        </div>
                    </div>

                    <div class="tabs-list tabs-list-2">
                        <button class="tab-btn active" id="atab-verify" onclick="switchAdminTab('verify')">
                            <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                            <path
                                d="M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z" />
                            <path d="M14 2v5a1 1 0 0 0 1 1h5" />
                            <path d="m9 15 2 2 4-4" />
                            </svg>
                            Verify Farmers <span class="tab-badge" id="admin-verify-badge">3</span>
                        </button>
                        <button class="tab-btn" id="atab-reports" onclick="switchAdminTab('reports')">
                            <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                            <path d="M3 3v16a2 2 0 0 0 2 2h16" />
                            <path d="M18 17V9" />
                            <path d="M13 17V5" />
                            <path d="M8 17v-3" />
                            </svg>
                            Market Reports
                        </button>
                    </div>

                    <div id="apanel-verify" class="tab-panel active">
                        <div class="card">
                            <div class="card-header">
                                <div>
                                    <div class="card-title"><svg width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"
                                                                 viewBox="0 0 24 24">
                                        <path
                                            d="M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z" />
                                        <path d="M14 2v5a1 1 0 0 0 1 1h5" />
                                        <path d="m9 15 2 2 4-4" />
                                        </svg>Farmer Verification Queue</div>
                                    <div class="card-desc">Review ID documents and GPS data for farmer applications</div>
                                </div>
                                <div class="search-row">
                                    <div class="search-wrap"><svg class="search-icon" width="14" height="14" fill="none"
                                                                  stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                                        <path d="m21 21-4.34-4.34" />
                                        <circle cx="11" cy="11" r="8" />
                                        </svg><input class="search-input" placeholder="Search farmers..."
                                                     oninput="filterFarmers(this.value)" /></div>
                                    <select class="select-input" onchange="filterFarmerStatus(this.value)">
                                        <option value="">All Status</option>
                                        <option value="pending">Pending</option>
                                        <option value="approved">Approved</option>
                                        <option value="rejected">Rejected</option>
                                    </select>
                                </div>
                            </div>
                            <div class="table-wrap">
                                <table>
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Farmer Name</th>
                                            <th>ID Number</th>
                                            <th>Location / GPS</th>
                                            <th>Farm Size</th>
                                            <th>Documents</th>
                                            <th class="text-center">Status</th>
                                            <th class="text-right">Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="farmers-tbody"></tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                    <div id="apanel-reports" class="tab-panel">
                        <div class="card" style="margin-bottom:16px">
                            <div class="card-header">
                                <div>
                                    <div class="card-title">📊 Platform Reports</div>
                                    <div class="card-desc">System-wide analytics and market activity summaries</div>
                                </div>
                                <button class="btn btn-outline" onclick="showToast('Generating report...', 'success')">
                                    <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                                    <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" x2="12" y1="15" y2="3"/>
                                    </svg>
                                    Export CSV
                                </button>
                            </div>
                        </div>
                        <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px">
                            <div class="card">
                                <div class="card-header"><div class="card-title">Farmer Verification Report</div></div>
                                <div style="padding:16px 20px" id="report-farmer-breakdown">
                                    <div style="margin-bottom:10px">
                                        <div style="display:flex;justify-content:space-between;font-size:13px;margin-bottom:4px">
                                            <span>Pending</span><span id="rpt-pending">—</span>
                                        </div>
                                        <div style="background:var(--muted);border-radius:4px;height:8px"><div id="rpt-pending-bar" style="background:#d97706;height:100%;border-radius:4px;width:100%"></div></div>
                                    </div>
                                    <div style="margin-bottom:10px">
                                        <div style="display:flex;justify-content:space-between;font-size:13px;margin-bottom:4px">
                                            <span>Approved</span><span id="rpt-approved">—</span>
                                        </div>
                                        <div style="background:var(--muted);border-radius:4px;height:8px"><div id="rpt-approved-bar" style="background:#16a34a;height:100%;border-radius:4px;width:0%"></div></div>
                                    </div>
                                    <div>
                                        <div style="display:flex;justify-content:space-between;font-size:13px;margin-bottom:4px">
                                            <span>Rejected</span><span id="rpt-rejected">—</span>
                                        </div>
                                        <div style="background:var(--muted);border-radius:4px;height:8px"><div id="rpt-rejected-bar" style="background:#dc2626;height:100%;border-radius:4px;width:0%"></div></div>
                                    </div>
                                </div>
                            </div>
                            <div class="card">
                                <div class="card-header"><div class="card-title">Orders Activity Report</div></div>
                                <div style="padding:16px 20px">
                                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px">
                                        <div style="background:var(--muted);border-radius:8px;padding:14px;text-align:center">
                                            <div style="font-size:22px;font-weight:800;color:#2563eb" id="rpt-total-orders">0</div>
                                            <div style="font-size:11px;color:var(--muted-fg);font-weight:600">Total Orders</div>
                                        </div>
                                        <div style="background:var(--muted);border-radius:8px;padding:14px;text-align:center">
                                            <div style="font-size:22px;font-weight:800;color:#16a34a" id="rpt-approved-orders">0</div>
                                            <div style="font-size:11px;color:var(--muted-fg);font-weight:600">Approved</div>
                                        </div>
                                        <div style="background:var(--muted);border-radius:8px;padding:14px;text-align:center">
                                            <div style="font-size:22px;font-weight:800;color:#d97706" id="rpt-pending-orders">0</div>
                                            <div style="font-size:11px;color:var(--muted-fg);font-weight:600">Pending</div>
                                        </div>
                                        <div style="background:var(--muted);border-radius:8px;padding:14px;text-align:center">
                                            <div style="font-size:22px;font-weight:800;color:#dc2626" id="rpt-rejected-orders">0</div>
                                            <div style="font-size:11px;color:var(--muted-fg);font-weight:600">Rejected</div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="card" style="grid-column:1/-1">
                                <div class="card-header"><div class="card-title">Active Listings by Category</div></div>
                                <div style="padding:16px 20px" id="rpt-category-breakdown">
                                    <p style="color:var(--muted-fg);font-size:13px">No listing data available.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </main>
            <footer>
                <div class="footer-inner"><span>2026 Local Harvest Connect. All rights reserved.</span><span>Enterprise
                        Agricultural Platform v2.1.0 | Admin Console</span></div>
            </footer>
        </div>
    </div>
    <!-- Spring MVC hidden forms for admin actions -->
    <form id="form-approve" method="post" action="${pageContext.request.contextPath}/admin/approve" style="display:none">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <input type="hidden" id="approve-id" name="farmerId"/>
    </form>
    <form id="form-reject" method="post" action="${pageContext.request.contextPath}/admin/reject" style="display:none">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <input type="hidden" id="reject-id" name="farmerId"/>
    </form>
    <form id="form-delete-farmer" method="post" action="${pageContext.request.contextPath}/admin/delete" style="display:none">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <input type="hidden" id="spring-delete-farmer-id" name="farmerId"/>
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
