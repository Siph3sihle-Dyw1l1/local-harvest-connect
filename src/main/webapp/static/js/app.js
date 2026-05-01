
    // ==================== DATA ====================
    let cartCount = 0;
    let orders = [];        // buyer's cart / pending orders
    let farmerOrders = [];  // incoming orders visible to the farmer

    let listings = [
      { id: 'LST001', name: 'Organic Tomatoes', cat: 'Vegetables', qty: 500, price: 25.00, aiPrice: 23.50, status: 'active', views: 145, orders: 12 },
      { id: 'LST002', name: 'Fresh Spinach', cat: 'Leafy Greens', qty: 200, price: 18.00, aiPrice: 19.25, status: 'active', views: 89, orders: 6 },
      { id: 'LST003', name: 'Sweet Corn', cat: 'Grains', qty: 1000, price: 12.00, aiPrice: 11.80, status: 'pending', views: 34, orders: 0 },
      { id: 'LST004', name: 'Red Onions', cat: 'Vegetables', qty: 0, price: 15.00, aiPrice: 14.50, status: 'soldout', views: 210, orders: 25 },
      { id: 'LST005', name: 'Butternut Squash', cat: 'Vegetables', qty: 300, price: 22.00, aiPrice: 21.75, status: 'active', views: 67, orders: 8 },
    ];

    let farmers = [
      { id: 'VER001', name: 'Sipho Ndlovu', idNum: '8505125XXXXXX', location: 'Pretoria East, Gauteng', gps: '-25.7461, 28.2538', size: '45 hectares', docs: ['National ID', 'Land Deed', 'Farm Registration'], status: 'pending', submitted: '2026-03-25' },
      { id: 'VER002', name: 'Maria van der Berg', idNum: '7203215XXXXXX', location: 'Stellenbosch, Western Cape', gps: '-33.9346, 18.8606', size: '120 hectares', docs: ['National ID', 'Farm Registration'], status: 'pending', submitted: '2026-03-24' },
      { id: 'VER003', name: 'Thabo Mokoena', idNum: '9108075XXXXXX', location: 'Bloemfontein, Free State', gps: '-29.0852, 26.1596', size: '78 hectares', docs: ['National ID', 'Land Deed', 'Water Rights'], status: 'pending', submitted: '2026-03-23' },
      { id: 'VER004', name: 'John Patel', idNum: '8807125XXXXXX', location: 'Durban North, KwaZulu-Natal', gps: '-29.7928, 31.0278', size: '32 hectares', docs: ['National ID', 'Farm Registration'], status: 'approved', submitted: '2026-03-20' },
      { id: 'VER005', name: 'Grace Mthembu', idNum: '9512185XXXXXX', location: 'Nelspruit, Mpumalanga', gps: '-25.4653, 30.9785', size: '55 hectares', docs: ['National ID'], status: 'rejected', submitted: '2026-03-18' },
    ];

    // ==================== UPDATED DATA WITH IMAGES ====================
    let marketProducts = [
      { id: 'PRD001', name: 'Organic Tomatoes',  cat: 'Vegetables',   farmer: 'Sipho Ndlovu',       location: 'Polokwane',    price: 25.00, qty: '500 kg',  rating: 4.8, img: 'https://images.unsplash.com/photo-1471194402529-8e0f5a675de6?w=400&fit=crop&auto=format' },
      { id: 'PRD002', name: 'Fresh Spinach',      cat: 'Leafy Greens', farmer: 'Maria van der Berg', location: 'Mankweng',     price: 18.00, qty: '200 kg',  rating: 4.9, img: 'https://images.unsplash.com/photo-1576045057995-568f588f82fb?w=400&fit=crop&auto=format' },
      { id: 'PRD003', name: 'Sweet Corn',         cat: 'Grains',       farmer: 'Thabo Mokoena',      location: 'Seshego',      price: 12.00, qty: '1000 kg', rating: 4.5, img: 'https://images.unsplash.com/photo-1551754655-cd27e38d2076?w=400&fit=crop&auto=format' },
      { id: 'PRD004', name: 'Butternut Squash',   cat: 'Vegetables',   farmer: 'John Patel',         location: 'Turfloop',     price: 22.00, qty: '300 kg',  rating: 4.7, img: 'https://images.unsplash.com/photo-1570586437263-ab629fccc818?w=400&fit=crop&auto=format' },
      { id: 'PRD005', name: 'Red Cabbage',        cat: 'Vegetables',   farmer: 'Grace Mthembu',      location: 'Lebowakgomo',  price: 14.50, qty: '150 kg',  rating: 4.6, img: 'https://images.unsplash.com/photo-1603048719539-9ecb4aa395e3?w=400&fit=crop&auto=format' }
    ];

    // ==================== EDIT/DELETE STATE ====================
    let editListingIdx = -1;
    let deleteListingIdx = -1;
    let editFarmerIdx = -1;
    let deleteFarmerIdx = -1;

    // ==================== NAVIGATION ====================
    function navigate(page) {
      document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
      document.getElementById('page-' + page).classList.add('active');
      if (page === 'farmer') { renderListings(); renderOrders(); renderFarmerStats(); updateFarmerOrdersBadge(); }
      if (page === 'admin')  { renderFarmers(); renderAdminStats(); renderReports(); }
      if (page === 'marketplace') renderProducts();
      window.scrollTo(0, 0);
    }

    function handleLogin() {
      const user = document.getElementById('login-user').value.trim().toLowerCase();
      if (!user) { showToast('Please enter your username', 'error'); return; }
      if (user.includes('admin'))               navigate('admin');
      else if (user.includes('school') || user.includes('buyer') || user.includes('market')) navigate('marketplace');
      else                                      navigate('farmer');
    }

    // ==================== FARMER TABS ====================
    function switchFarmerTab(tab) {
      ['listings', 'orders', 'analytics'].forEach(t => {
        document.getElementById('ftab-' + t).classList.toggle('active', t === tab);
        document.getElementById('fpanel-' + t).classList.toggle('active', t === tab);
      });
      if (tab === 'orders')    renderOrders();
      if (tab === 'listings')  renderListings();
      if (tab === 'analytics') renderAnalytics();
    }

    function renderFarmerStats() {
      const active  = listings.filter(l => l.status === 'active').length;
      const orders  = farmerOrders.length;
      const revenue = listings.reduce((s, l) => s + l.price * l.qty, 0);
      const views   = listings.reduce((s, l) => s + l.views, 0);
      const el = id => document.getElementById(id);
      if (el('fstat-listings')) el('fstat-listings').textContent = active;
      if (el('fstat-orders'))   el('fstat-orders').textContent   = orders;
      if (el('fstat-revenue'))  el('fstat-revenue').textContent  = 'R ' + revenue.toLocaleString();
      if (el('fstat-views'))    el('fstat-views').textContent    = views.toLocaleString();
    }

    function renderAdminStats() {
      const pending  = farmers.filter(f => f.status === 'pending').length;
      const active   = farmers.filter(f => f.status === 'approved').length;
      const rejected = farmers.filter(f => f.status === 'rejected').length;
      const orders   = farmerOrders.length;
      const el = id => document.getElementById(id);
      if (el('astat-pending'))  el('astat-pending').textContent  = pending;
      if (el('astat-active'))   el('astat-active').textContent   = active;
      if (el('astat-orders'))   el('astat-orders').textContent   = orders;
      if (el('astat-rejected')) el('astat-rejected').textContent = rejected;
      if (el('admin-verify-badge')) el('admin-verify-badge').textContent = pending;
    }

    function renderAnalytics() {
      // ── KPI cards ──────────────────────────────────────────────────────────
      const kpiEl = document.getElementById('analytics-kpis');
      if (!kpiEl) return;
      const totalRevenue = listings.reduce((s, l) => s + l.price * l.qty, 0);
      const activeCount  = listings.filter(l => l.status === 'active').length;
      const totalViews   = listings.reduce((s, l) => s + l.views, 0);
      const pendingOrds  = farmerOrders.filter(o => o.status === 'pending').length;
      const approvedOrds = farmerOrders.filter(o => o.status === 'approved').length;

      const kpis = [
        { label: 'Est. Revenue',    value: 'R ' + totalRevenue.toLocaleString(), icon: '💰', color: '#16a34a' },
        { label: 'Active Listings', value: activeCount,                           icon: '📦', color: '#2563eb' },
        { label: 'Total Views',     value: totalViews,                            icon: '👁',  color: '#7c3aed' },
        { label: 'Pending Orders',  value: pendingOrds,                           icon: '⏳', color: '#d97706' },
      ];
      kpiEl.innerHTML = kpis.map(k => `
        <div class="card" style="padding:16px 20px;display:flex;align-items:center;gap:14px">
          <div style="font-size:28px">${k.icon}</div>
          <div>
            <div style="font-size:11px;color:var(--muted-fg);font-weight:600;text-transform:uppercase;letter-spacing:.05em">${k.label}</div>
            <div style="font-size:22px;font-weight:800;color:${k.color};margin-top:2px">${k.value}</div>
          </div>
        </div>`).join('');

      // ── Bar chart — revenue per crop ──────────────────────────────────────
      const barEl = document.getElementById('analytics-bar');
      if (barEl) {
        const maxRev = Math.max(...listings.map(l => l.price * l.qty), 1);
        barEl.innerHTML = listings.length === 0
          ? '<p style="color:var(--muted-fg);font-size:13px">No listings yet.</p>'
          : listings.map(l => {
              const rev = l.price * l.qty;
              const pct = Math.round((rev / maxRev) * 100);
              return `
              <div style="margin-bottom:10px">
                <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:3px">
                  <span style="font-weight:600">${l.name}</span>
                  <span style="color:var(--primary)">R ${rev.toLocaleString()}</span>
                </div>
                <div style="background:var(--muted);border-radius:4px;height:10px;overflow:hidden">
                  <div style="width:${pct}%;background:var(--primary);height:100%;border-radius:4px;transition:width .4s"></div>
                </div>
              </div>`;
            }).join('');
      }

      // ── Status breakdown ──────────────────────────────────────────────────
      const statusEl = document.getElementById('analytics-status');
      if (statusEl) {
        const counts = {};
        listings.forEach(l => { counts[l.status] = (counts[l.status] || 0) + 1; });
        const colours = { active:'#16a34a', pending:'#d97706', soldout:'#6b7280', rejected:'#dc2626' };
        const total   = listings.length || 1;
        statusEl.innerHTML = Object.entries(counts).map(([s, n]) => `
          <div style="margin-bottom:10px">
            <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:3px">
              <span style="text-transform:capitalize;font-weight:600">${s}</span>
              <span>${n} listing${n !== 1 ? 's' : ''} (${Math.round(n/total*100)}%)</span>
            </div>
            <div style="background:var(--muted);border-radius:4px;height:10px;overflow:hidden">
              <div style="width:${Math.round(n/total*100)}%;background:${colours[s]||'var(--primary)'};height:100%;border-radius:4px"></div>
            </div>
          </div>`).join('') || '<p style="color:var(--muted-fg);font-size:13px">No listings yet.</p>';
      }

      // ── Orders summary ────────────────────────────────────────────────────
      const ordEl = document.getElementById('analytics-orders-summary');
      if (ordEl) {
        const total   = farmerOrders.length;
        const approved = farmerOrders.filter(o => o.status === 'approved').length;
        const rejected = farmerOrders.filter(o => o.status === 'rejected').length;
        const pending  = farmerOrders.filter(o => o.status === 'pending').length;
        const orderRevenue = farmerOrders.filter(o => o.status === 'approved').reduce((s,o) => s + o.price, 0);
        ordEl.innerHTML = total === 0
          ? '<p style="color:var(--muted-fg);font-size:13px;padding:8px 0">No incoming orders yet. Orders from buyers will appear here once they check out.</p>'
          : `<div style="display:grid;grid-template-columns:repeat(4,1fr);gap:12px">
              ${[
                ['Total Orders',    total,        '#2563eb'],
                ['Approved',        approved,     '#16a34a'],
                ['Pending',         pending,      '#d97706'],
                ['Rejected',        rejected,     '#dc2626'],
              ].map(([lbl, val, col]) => `
              <div style="background:var(--muted);border-radius:8px;padding:14px;text-align:center">
                <div style="font-size:24px;font-weight:800;color:${col}">${val}</div>
                <div style="font-size:11px;color:var(--muted-fg);margin-top:2px;font-weight:600">${lbl}</div>
              </div>`).join('')}
            </div>
            <div style="margin-top:12px;padding:10px 14px;background:#f0fdf4;border-radius:8px;font-size:13px">
              💰 Confirmed order value: <strong style="color:#16a34a">R ${orderRevenue.toFixed(2)}</strong>
            </div>`;
      }
    }
    function updateFarmerOrdersBadge() {
      const pending = farmerOrders.filter(o => o.status === 'pending').length;
      const badge = document.getElementById('farmer-orders-badge');
      if (badge) {
        badge.textContent = pending;
        badge.style.display = pending > 0 ? 'flex' : 'none';
      }
    }

    function updateAdminBadge() {
      const pending = farmers.filter(f => f.status === 'pending').length;
      const badge = document.getElementById('admin-verify-badge');
      if (badge) badge.textContent = pending;
    }

    function renderReports() {
      const total    = farmers.length || 1;
      const pending  = farmers.filter(f => f.status === 'pending').length;
      const approved = farmers.filter(f => f.status === 'approved').length;
      const rejected = farmers.filter(f => f.status === 'rejected').length;

      const el = id => document.getElementById(id);
      const pct = n => Math.round((n / total) * 100);

      // Farmer verification bars
      if (el('rpt-pending'))       el('rpt-pending').textContent       = pending;
      if (el('rpt-approved'))      el('rpt-approved').textContent      = approved;
      if (el('rpt-rejected'))      el('rpt-rejected').textContent      = rejected;
      if (el('rpt-pending-bar'))   el('rpt-pending-bar').style.width   = pct(pending)  + '%';
      if (el('rpt-approved-bar'))  el('rpt-approved-bar').style.width  = pct(approved) + '%';
      if (el('rpt-rejected-bar'))  el('rpt-rejected-bar').style.width  = pct(rejected) + '%';

      // Orders activity
      const totalOrd    = farmerOrders.length;
      const approvedOrd = farmerOrders.filter(o => o.status === 'approved').length;
      const pendingOrd  = farmerOrders.filter(o => o.status === 'pending').length;
      const rejectedOrd = farmerOrders.filter(o => o.status === 'rejected').length;
      if (el('rpt-total-orders'))    el('rpt-total-orders').textContent    = totalOrd;
      if (el('rpt-approved-orders')) el('rpt-approved-orders').textContent = approvedOrd;
      if (el('rpt-pending-orders'))  el('rpt-pending-orders').textContent  = pendingOrd;
      if (el('rpt-rejected-orders')) el('rpt-rejected-orders').textContent = rejectedOrd;

      // Category breakdown from listings
      const catEl = el('rpt-category-breakdown');
      if (catEl) {
        const cats = {};
        listings.forEach(l => { cats[l.cat] = (cats[l.cat] || 0) + 1; });
        const maxCat = Math.max(...Object.values(cats), 1);
        catEl.innerHTML = Object.keys(cats).length === 0
          ? '<p style="color:var(--muted-fg);font-size:13px">No listing data available.</p>'
          : Object.entries(cats).map(([cat, count]) => `
            <div style="margin-bottom:10px">
              <div style="display:flex;justify-content:space-between;font-size:13px;margin-bottom:3px">
                <span style="font-weight:600">${cat}</span>
                <span>${count} listing${count !== 1 ? 's' : ''}</span>
              </div>
              <div style="background:var(--muted);border-radius:4px;height:8px;overflow:hidden">
                <div style="width:${Math.round(count/maxCat*100)}%;background:var(--primary);height:100%;border-radius:4px"></div>
              </div>
            </div>`).join('');
      }
    }

    // ==================== ADMIN TABS ====================
    function switchAdminTab(tab) {
      ['verify', 'reports'].forEach(t => {
        document.getElementById('atab-' + t).classList.toggle('active', t === tab);
        document.getElementById('apanel-' + t).classList.toggle('active', t === tab);
      });
      if (tab === 'reports') renderReports();
    }

    // ==================== NEW BUY NOW / CART FUNCTIONS ====================

    function syncBadge() {
      // Only update the marketplace cart badge (buyer side).
      // The farmer's bell is a notification icon — separate concern.
      const marketBadge = document.querySelector('#page-marketplace .badge-dot');
      if (marketBadge) marketBadge.textContent = orders.length;
    }

    function buyNow(productName, price, img) {
      const newOrder = {
        id: 'ORD' + Math.floor(Math.random() * 9000 + 1000),
        name: productName,
        price: price,
        img: img || '',
        status: 'pending',
        date: new Date().toLocaleDateString('en-ZA')
      };
      orders.push(newOrder);
      cartCount = orders.length;
      syncBadge();
      renderOrders();
      renderCart();
      showToast(productName + ' added to your cart!', 'success');
    }

    function removeOrder(orderId) {
      orders = orders.filter(o => o.id !== orderId);
      cartCount = orders.length;
      syncBadge();
      renderOrders();
      renderCart();
      showToast('Item removed from cart', 'success');
    }

    function approveOrder(orderId) {
      const o = farmerOrders.find(x => x.id === orderId);
      if (!o) return;
      o.status = 'approved';
      renderOrders();
      renderMyOrders();
      updateFarmerOrdersBadge();
      showToast(o.name + ' order approved — buyer has been notified!', 'success');
    }

    function rejectFarmerOrder(orderId) {
      const o = farmerOrders.find(x => x.id === orderId);
      if (!o) return;
      o.status = 'rejected';
      renderOrders();
      renderMyOrders();
      updateFarmerOrdersBadge();
      showToast(o.name + ' order rejected — buyer will be notified', 'error');
    }

    function renderOrders() {
      const tbody = document.getElementById('orders-tbody');
      if (!tbody) return;
      if (farmerOrders.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;padding:48px;color:var(--muted-fg)">
          <svg width="40" height="40" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24" style="opacity:.3;display:block;margin:0 auto 10px">
            <circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/>
            <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/>
          </svg>
          No incoming orders yet. Orders placed by buyers will appear here.
        </td></tr>`;
        return;
      }
      tbody.innerHTML = farmerOrders.map(o => `
        <tr>
          <td class="td-mono">${o.id}</td>
          <td>
            ${o.img ? `<img src="${o.img}" style="width:44px;height:44px;object-fit:cover;border-radius:6px;border:1px solid var(--border);display:block" alt="${o.name}">` : '<div style="width:44px;height:44px;border-radius:6px;background:var(--muted);display:flex;align-items:center;justify-content:center;font-size:18px">🌱</div>'}
          </td>
          <td style="font-weight:600">${o.name}</td>
          <td style="font-size:12px;color:var(--muted-fg)">${o.buyer || '—'}</td>
          <td>R ${o.price.toFixed(2)}</td>
          <td class="td-center">
            <span class="status-badge status-${o.status === 'approved' ? 'approved' : o.status === 'rejected' ? 'rejected' : 'pending'}">
              ${o.status === 'approved' ? '✓ Approved' : o.status === 'rejected' ? '✕ Rejected' : '⏳ Pending'}
            </span>
          </td>
          <td class="td-right" style="white-space:nowrap">
            ${o.status === 'pending' ? `
              <button class="act-btn approve" title="Approve" onclick="approveOrder('${o.id}')">
                <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="m9 12 2 2 4-4"/></svg>
              </button>
              <button class="act-btn reject" title="Reject" onclick="rejectFarmerOrder('${o.id}')">
                <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6"/><path d="m9 9 6 6"/></svg>
              </button>` : ''}
          </td>
        </tr>
      `).join('');
    }

    // ==================== RENDER LISTINGS ====================
    function renderListings() {
      const tbody = document.getElementById('listings-tbody');
      tbody.innerHTML = listings.map((l, i) => {
        const mp = marketProducts.find(p => p.name === l.name || p.fromListing === l.id);
        const thumb = mp ? `<img src="${mp.img}" style="width:44px;height:44px;object-fit:cover;border-radius:6px;border:1px solid var(--border);display:block" alt="${l.name}">` : `<div style="width:44px;height:44px;border-radius:6px;background:var(--muted);display:flex;align-items:center;justify-content:center;font-size:18px">🌱</div>`;
        return `
    <tr>
      <td class="td-mono">${l.id}</td>
      <td>${thumb}</td>
      <td style="font-weight:600">${l.name}</td>
      <td class="text-muted">${l.cat}</td>
      <td class="td-right">${l.qty > 0 ? l.qty + ' kg' : '–'}</td>
      <td class="td-right" style="font-weight:600">R ${l.price.toFixed(2)}</td>
      <td class="td-right"><span class="ai-price"><svg width="11" height="11" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M11.017 2.814a1 1 0 0 1 1.966 0l1.051 5.558a2 2 0 0 0 1.594 1.594l5.558 1.051a1 1 0 0 1 0 1.966l-5.558 1.051a2 2 0 0 0-1.594 1.594l-1.051 5.558a1 1 0 0 1-1.966 0l-1.051-5.558a2 2 0 0 0-1.594-1.594l-5.558-1.051a1 1 0 0 1 0-1.966l5.558-1.051a2 2 0 0 0 1.594-1.594z"/></svg>R ${l.aiPrice.toFixed(2)}</span></td>
      <td class="td-center"><span class="status-badge status-${l.status}">${statusLabel(l.status)}</span></td>
      <td class="td-center text-muted">${l.views}</td>
      <td class="td-center text-muted">${l.orders}</td>
      <td>
        <div class="actions">
          <button class="act-btn" title="View" onclick="showToast('Viewing ${l.name}')"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0"/><circle cx="12" cy="12" r="3"/></svg></button>
          <button class="act-btn edit" title="Edit" onclick="openEditListing(${i})"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z"/><path d="m15 5 4 4"/></svg></button>
          <button class="act-btn delete" title="Delete" onclick="openDeleteListing(${i})"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M10 11v6"/><path d="M14 11v6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M3 6h18"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg></button>
        </div>
      </td>
    </tr>`;
      }).join('');
    }

    function statusLabel(s) {
      if (s === 'active') return '✓ Active';
      if (s === 'pending') return '⏳ Pending';
      if (s === 'soldout') return '✕ Sold Out';
      if (s === 'approved') return '✓ Approved';
      if (s === 'rejected') return '✕ Rejected';
      return s;
    }

    // ==================== LISTING MODALS ====================
    function openEditListing(i) {
      editListingIdx = i;
      const l = listings[i];
      document.getElementById('edit-crop-name').value = l.name;
      document.getElementById('edit-crop-cat').value = l.cat;
      document.getElementById('edit-crop-qty').value = l.qty;
      document.getElementById('edit-crop-price').value = l.price;
      document.getElementById('edit-crop-status').value = l.status;
      document.getElementById('modal-edit-listing').classList.add('open');
    }

    function openAddListing() {
      document.getElementById('add-crop-name').value  = '';
      document.getElementById('add-crop-qty').value   = '100';
      document.getElementById('add-crop-price').value = '20.00';
      document.getElementById('add-crop-desc').value  = '';
      document.getElementById('listingPhoto').value   = '';
      document.getElementById('add-crop-cat').value   = 'Vegetables';
      document.getElementById('modal-add-listing').classList.add('open');
    }

    function openDeleteListing(i) {
      deleteListingIdx = i;
      document.getElementById('delete-item-label').textContent = '"' + listings[i].name + '"';
      document.getElementById('modal-delete').classList.add('open');
    }

    function saveListing() {
      if (editListingIdx < 0) return;
      const l = listings[editListingIdx];
      l.name = document.getElementById('edit-crop-name').value || l.name;
      l.cat = document.getElementById('edit-crop-cat').value;
      l.qty = parseInt(document.getElementById('edit-crop-qty').value) || l.qty;
      l.price = parseFloat(document.getElementById('edit-crop-price').value) || l.price;
      l.status = document.getElementById('edit-crop-status').value;
      closeModal('modal-edit-listing');
      renderListings();
      showToast(l.name + ' updated successfully', 'success');
    }

    function addListing() {
      const name = document.getElementById('add-crop-name').value;
      if (!name) { showToast('Please enter a crop name', 'error'); return; }
      const newId = 'LST' + String(listings.length + 1).padStart(3, '0');
      const price = parseFloat(document.getElementById('add-crop-price').value) || 0;
      const qty = parseInt(document.getElementById('add-crop-qty').value) || 0;
      const cat = document.getElementById('add-crop-cat').value;

      // Handle optional photo
      const fileInput = document.getElementById('listingPhoto');
      let imgUrl = 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=400&fit=crop'; // default fallback
      if (fileInput && fileInput.files && fileInput.files[0]) {
        imgUrl = URL.createObjectURL(fileInput.files[0]);
      }

      // Push to farmer listings
      listings.push({
        id: newId, name, cat, qty, price,
        aiPrice: price * 0.97,
        status: 'pending', views: 0, orders: 0
      });

      // Push to marketProducts so it appears in Marketplace immediately
      const prdId = 'PRD' + String(marketProducts.length + 1).padStart(3, '0');
      marketProducts.push({
        id: prdId, name, cat,
        farmer: 'You',
        location: 'Your Farm',
        price, qty: qty + ' kg',
        rating: 5.0,
        img: imgUrl,
        fromListing: newId   // tag so deleteListing can find it
      });

      closeModal('modal-add-listing');
      renderListings();
      renderFarmerStats();
      showToast(name + ' added successfully', 'success');
    }

    function confirmDelete() {
      if (deleteListingIdx < 0) return;
      const listing = listings[deleteListingIdx];
      const name = listing.name;
      // Remove from farmer listings
      listings.splice(deleteListingIdx, 1);
      // Synchronize: remove matching product from the Marketplace by name OR fromListing tag
      marketProducts = marketProducts.filter(p => p.name !== name && p.fromListing !== listing.id);
      closeModal('modal-delete');
      renderListings();
      renderFarmerStats();
      showToast(name + ' deleted', 'success');
    }

    // ==================== RENDER FARMERS ====================
    function renderFarmers(filter = '', statusFilter = '') {
      const tbody = document.getElementById('farmers-tbody');
      const filtered = farmers.filter(f => {
        const matchText = !filter || f.name.toLowerCase().includes(filter.toLowerCase()) || f.id.toLowerCase().includes(filter.toLowerCase());
        const matchStatus = !statusFilter || f.status === statusFilter;
        return matchText && matchStatus;
      });
      tbody.innerHTML = filtered.map((f, i) => {
        const realIdx = farmers.indexOf(f);
        return `
    <tr>
      <td class="td-mono">${f.id}</td>
      <td><div class="farmer-name">${f.name}</div><div class="farmer-sub">Submitted: ${f.submitted}</div></td>
      <td class="td-mono" style="font-size:12.5px">${f.idNum}</td>
      <td><div style="font-size:13px">${f.location}</div><div class="gps"><svg width="10" height="10" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0"/><circle cx="12" cy="10" r="3"/></svg>${f.gps}</div></td>
      <td>${f.size}</td>
      <td><div class="doc-badges">${f.docs.map(d => `<span class="doc-badge">${d}</span>`).join('')}</div></td>
      <td class="td-center"><span class="status-badge status-${f.status}">${statusLabel(f.status)}</span></td>
      <td>
        <div class="actions">
          <button class="act-btn" title="View" onclick="showToast('Viewing ${f.name}')"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0"/><circle cx="12" cy="12" r="3"/></svg></button>
          <button class="act-btn edit" title="Edit" onclick="openEditFarmer(${realIdx})"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z"/><path d="m15 5 4 4"/></svg></button>
          ${f.status === 'pending' ? `
          <button class="act-btn approve" title="Approve" onclick="approveFarmer(${realIdx})"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="m9 12 2 2 4-4"/></svg></button>
          <button class="act-btn reject" title="Reject" onclick="rejectFarmer(${realIdx})"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6"/><path d="m9 9 6 6"/></svg></button>
          ` : `<button class="act-btn delete" title="Remove" onclick="openDeleteFarmer(${realIdx})"><svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M10 11v6"/><path d="M14 11v6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M3 6h18"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg></button>`}
        </div>
      </td>
    </tr>`;
      }).join('');
    }

    function filterFarmers(val) { renderFarmers(val); }
    function filterFarmerStatus(val) { renderFarmers('', val); }

    function approveFarmer(i) {
      farmers[i].status = 'approved';
      renderFarmers();
      renderAdminStats();
      renderReports();
      updateAdminBadge();
      showToast(farmers[i].name + ' approved', 'success');
    }
    function rejectFarmer(i) {
      farmers[i].status = 'rejected';
      renderFarmers();
      renderAdminStats();
      renderReports();
      updateAdminBadge();
      showToast(farmers[i].name + ' rejected', 'error');
    }

    function openEditFarmer(i) {
      editFarmerIdx = i;
      const f = farmers[i];
      document.getElementById('ef-name').value = f.name;
      document.getElementById('ef-id').value = f.idNum;
      document.getElementById('ef-location').value = f.location;
      document.getElementById('ef-gps').value = f.gps;
      document.getElementById('ef-size').value = parseInt(f.size);
      document.getElementById('ef-status').value = f.status;
      document.getElementById('modal-edit-farmer').classList.add('open');
    }

    function saveFarmer() {
      if (editFarmerIdx < 0) return;
      const f = farmers[editFarmerIdx];
      f.name = document.getElementById('ef-name').value || f.name;
      f.idNum = document.getElementById('ef-id').value || f.idNum;
      f.location = document.getElementById('ef-location').value || f.location;
      f.gps = document.getElementById('ef-gps').value || f.gps;
      f.size = (document.getElementById('ef-size').value || parseInt(f.size)) + ' hectares';
      f.status = document.getElementById('ef-status').value;
      closeModal('modal-edit-farmer');
      renderFarmers();
      showToast(f.name + ' updated successfully', 'success');
    }

    function openDeleteFarmer(i) {
      deleteFarmerIdx = i;
      document.getElementById('delete-farmer-label').textContent = '"' + farmers[i].name + '"';
      document.getElementById('modal-delete-farmer').classList.add('open');
    }
    function confirmDeleteFarmer() {
      if (deleteFarmerIdx < 0) return;
      const name = farmers[deleteFarmerIdx].name;
      farmers.splice(deleteFarmerIdx, 1);
      closeModal('modal-delete-farmer');
      renderFarmers();
      showToast(name + ' removed', 'success');
    }

    function renderProducts(list) {
      const grid = document.getElementById('products-grid');
      const countEl = document.getElementById('product-count');
      const products = list || marketProducts;
      if (countEl) countEl.textContent = products.length + ' Product' + (products.length !== 1 ? 's' : '') + ' Available';
      if (products.length === 0) {
        grid.innerHTML = `<div style="grid-column:1/-1;text-align:center;padding:60px 20px;color:var(--muted-fg)">
          <svg width="48" height="48" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24" style="opacity:.3;display:block;margin:0 auto 12px">
            <circle cx="11" cy="11" r="8"/><path d="m21 21-4.34-4.34"/>
          </svg>
          No products match your filters. Try adjusting your search.
        </div>`;
        return;
      }
      grid.innerHTML = products.map(p => `
    <div class="product-card">
      <div style="width:100%; height:150px; background: #eee; border-radius: 8px; margin-bottom: 12px; overflow: hidden;">
         <img src="${p.img}" style="width:100%; height:100%; object-fit: cover;" alt="${p.name}">
      </div>
      <div class="product-category">${p.cat}</div>
      <div class="product-name">${p.name}</div>
      <div class="product-farmer">🌱 ${p.farmer} · ${p.location}</div>
      <div class="product-price">R ${p.price.toFixed(2)} <span>/ kg</span></div>
      <div class="product-footer">
        <span style="font-size:12px;color:var(--muted-fg)">${p.qty} available</span>
        <span style="font-size:13px">⭐ ${p.rating}</span>
      </div>
      <button class="btn btn-primary btn-full" style="margin-top:12px;height:36px;font-size:13px" 
              onclick="buyNow('${p.name}', ${p.price}, '${p.img}')">Buy Now</button>
    </div>
  `).join('');
    }

    function addToCart(itemName, price, img) {
      buyNow(itemName, price || 0, img || '');
    }

    function openMyOrders() {
      renderMyOrders();
      document.getElementById('modal-my-orders').classList.add('open');
    }

    function renderMyOrders() {
      const body = document.getElementById('my-orders-body');
      if (!body) return;

      // Combine cart items + checked-out farmerOrders visible to buyer
      const allOrders = farmerOrders;

      if (allOrders.length === 0) {
        body.innerHTML = `<div style="text-align:center;padding:56px 24px;color:var(--muted-fg)">
          <svg width="48" height="48" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24" style="opacity:.3;display:block;margin:0 auto 12px">
            <path d="M9 12h6"/><path d="M9 16h6"/><path d="M9 8h6"/>
            <path d="M5 3a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2z"/>
          </svg>
          No orders yet. Browse the Marketplace and buy produce to see your orders here.
        </div>`;
        return;
      }

      // Track steps per status
      const getTrackingSteps = (status) => {
        const steps = [
          { key: 'ordered',    label: 'Order Placed',     icon: '📋' },
          { key: 'approved',   label: 'Approved by Farmer', icon: '✅' },
          { key: 'processing', label: 'Being Prepared',   icon: '📦' },
          { key: 'shipped',    label: 'Out for Delivery', icon: '🚚' },
          { key: 'delivered',  label: 'Delivered',        icon: '🎉' },
        ];
        const cancelledStep = { key: 'rejected', label: 'Order Cancelled', icon: '❌' };

        if (status === 'rejected') {
          return [
            { ...steps[0], done: true },
            { ...cancelledStep, done: true, active: true }
          ];
        }
        const activeIdx = status === 'pending' ? 0
                        : status === 'approved' ? 1
                        : status === 'processing' ? 2
                        : status === 'shipped' ? 3
                        : status === 'delivered' ? 4 : 0;
        return steps.map((s, i) => ({
          ...s,
          done: i <= activeIdx,
          active: i === activeIdx
        }));
      }

      body.innerHTML = allOrders.map(o => {
        const steps = getTrackingSteps(o.status);
        const isCancelled = o.status === 'rejected';

        const stepsHtml = steps.map((s, i) => `
          <div style="display:flex;flex-direction:column;align-items:center;flex:1;position:relative">
            ${i < steps.length - 1 ? `<div style="position:absolute;top:16px;left:calc(50% + 16px);right:calc(-50% + 16px);height:2px;background:${s.done && !isCancelled ? 'var(--primary)' : 'var(--border)'};z-index:0"></div>` : ''}
            <div style="width:32px;height:32px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:14px;z-index:1;
              background:${s.done ? (isCancelled && s.key === 'rejected' ? '#fee2e2' : s.active && !isCancelled ? 'var(--primary)' : s.done ? 'var(--primary-light)' : 'var(--muted)') : 'var(--muted)'};
              border:2px solid ${s.done ? (isCancelled && s.key === 'rejected' ? '#ef4444' : 'var(--primary)') : 'var(--border)'}">
              ${s.icon}
            </div>
            <div style="font-size:10.5px;margin-top:5px;text-align:center;font-weight:${s.active ? '700' : '400'};
              color:${s.active ? (isCancelled ? '#ef4444' : 'var(--primary)') : s.done ? 'var(--fg)' : 'var(--muted-fg)'};
              line-height:1.3">
              ${s.label}
            </div>
          </div>
        `).join('');

        return `
        <div style="padding:20px 24px;border-bottom:1px solid var(--border)">
          <div style="display:flex;align-items:center;gap:14px;margin-bottom:16px">
            ${o.img ? `<img src="${o.img}" style="width:56px;height:56px;object-fit:cover;border-radius:8px;border:1px solid var(--border);flex-shrink:0" alt="${o.name}">` : `<div style="width:56px;height:56px;border-radius:8px;background:var(--muted);display:flex;align-items:center;justify-content:center;font-size:24px;flex-shrink:0">🌱</div>`}
            <div style="flex:1;min-width:0">
              <div style="font-weight:700;font-size:15px">${o.name}</div>
              <div style="font-size:12px;color:var(--muted-fg);margin-top:2px">${o.id} · ${o.date} · <strong style="color:var(--primary)">R ${o.price.toFixed(2)}/kg</strong></div>
              <div style="margin-top:4px">
                <span style="font-size:11px;font-weight:600;padding:2px 8px;border-radius:20px;
                  background:${isCancelled ? '#fee2e2' : o.status === 'delivered' ? '#dcfce7' : o.status === 'pending' ? '#fef9c3' : '#dbeafe'};
                  color:${isCancelled ? '#dc2626' : o.status === 'delivered' ? '#16a34a' : o.status === 'pending' ? '#ca8a04' : '#1d4ed8'}">
                  ${isCancelled ? '❌ Order Cancelled' : o.status === 'pending' ? '⏳ Awaiting Farmer Approval' : o.status === 'approved' ? '✅ Approved — Being Prepared' : o.status === 'delivered' ? '🎉 Delivered' : '📦 ' + o.status.charAt(0).toUpperCase() + o.status.slice(1)}
                </span>
              </div>
            </div>
          </div>
          <div style="display:flex;align-items:flex-start;gap:0;padding:12px 8px;background:var(--muted);border-radius:10px">
            ${stepsHtml}
          </div>
          ${isCancelled ? `<div style="margin-top:10px;padding:10px 14px;background:#fee2e2;border-radius:8px;font-size:12.5px;color:#dc2626">
            <strong>Order could not be fulfilled.</strong> Please try ordering from another farmer.
          </div>` : ''}
        </div>`;
      }).join('');
    }

    function openCart() {
      renderCart();
      document.getElementById('modal-cart').classList.add('open');
    }

    function renderCart() {
      const container = document.getElementById('cart-items');
      const totalEl   = document.getElementById('cart-total');
      if (!container) return;
      if (orders.length === 0) {
        container.innerHTML = '<div style="text-align:center;padding:48px 24px;color:var(--muted-fg)"><svg width="48" height="48" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24" style="opacity:.3;display:block;margin:0 auto 12px"><circle cx="8" cy="21" r="1"/><circle cx="19" cy="21" r="1"/><path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/></svg>Your cart is empty</div>';
        if (totalEl) totalEl.textContent = 'R 0.00';
        return;
      }
      container.innerHTML = orders.map(o => `
        <div style="display:flex;align-items:center;gap:14px;padding:14px 24px;border-bottom:1px solid var(--border)">
          ${o.img
            ? `<img src="${o.img}" style="width:60px;height:60px;object-fit:cover;border-radius:8px;flex-shrink:0;border:1px solid var(--border)" alt="${o.name}">`
            : `<div style="width:60px;height:60px;background:var(--muted);border-radius:8px;flex-shrink:0;display:flex;align-items:center;justify-content:center;font-size:24px">🌱</div>`}
          <div style="flex:1;min-width:0">
            <div style="font-weight:600;font-size:14px">${o.name}</div>
            <div style="font-size:12px;color:var(--muted-fg);margin-top:2px">${o.date} · <span class="status-badge status-${o.status === 'approved' ? 'approved' : 'pending'}" style="font-size:10px;padding:1px 6px">${o.status === 'approved' ? '✓ Approved' : '⏳ Pending'}</span></div>
          </div>
          <div style="font-weight:700;color:var(--primary);font-size:15px;white-space:nowrap">R ${o.price.toFixed(2)}</div>
          <button class="act-btn delete" title="Remove" onclick="removeOrder('${o.id}')">
            <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path d="M10 11v6"/><path d="M14 11v6"/>
              <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/>
              <path d="M3 6h18"/><path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
            </svg>
          </button>
        </div>
      `).join('');
      const total = orders.reduce((s, o) => s + o.price, 0);
      if (totalEl) totalEl.textContent = 'R ' + total.toFixed(2);
    }

    function checkoutCart() {
      if (orders.length === 0) { showToast('Your cart is empty', 'error'); return; }
      // Push confirmed orders to farmer's incoming orders view
      orders.forEach(o => {
        farmerOrders.push({
          id: o.id,
          name: o.name,
          price: o.price,
          img: o.img,
          date: o.date,
          status: 'pending',
          buyer: 'School / Buyer'
        });
      });
      showToast('Order placed! Farmers have been notified.', 'success');
      orders = [];
      cartCount = 0;
      syncBadge();
      renderOrders();
      updateFarmerOrdersBadge();
      renderCart();
      closeModal('modal-cart');
    }

    // ==================== MODAL HELPERS ====================
    function closeModal(id) {
      document.getElementById(id).classList.remove('open');
    }

    // Close modal on overlay click
    document.querySelectorAll('.modal-overlay').forEach(overlay => {
      overlay.addEventListener('click', function (e) {
        if (e.target === this) this.classList.remove('open');
      });
    });

    // ==================== TOAST ====================
    function showToast(msg, type = '') {
      const c = document.getElementById('toast-container');
      const t = document.createElement('div');
      t.className = 'toast' + (type ? ' ' + type : '');
      t.innerHTML = `<svg width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24"><path d="m9 12 2 2 4-4"/><circle cx="12" cy="12" r="10"/></svg>${msg}`;
      c.appendChild(t);
      setTimeout(() => t.remove(), 3000);
    }

    // ==================== STARS ====================
    let minStarRating = 0; // tracks selected star filter

    function setStars(n) {
      minStarRating = n;
      const btns = document.querySelectorAll('#star-filter .star-btn');
      btns.forEach((b, i) => b.textContent = i < n ? '⭐' : '☆');
      applyMarketFilters();
    }

    function applyMarketFilters() {
      const search  = (document.getElementById('mkt-search')?.value || '').toLowerCase().trim();
      const cat     = document.getElementById('mkt-cat')?.value || '';
      const minP    = parseFloat(document.getElementById('mkt-min')?.value) || 0;
      const maxP    = parseFloat(document.getElementById('mkt-max')?.value) || Infinity;
      const organic = document.getElementById('ch-organic')?.checked || false;
      const bulk    = document.getElementById('ch-bulk')?.checked || false;

      const filtered = marketProducts.filter(p => {
        if (search && !p.name.toLowerCase().includes(search) &&
                      !p.farmer.toLowerCase().includes(search) &&
                      !p.location.toLowerCase().includes(search)) return false;
        if (cat && p.cat !== cat) return false;
        if (p.price < minP) return false;
        if (p.price > maxP) return false;
        if (minStarRating > 0 && p.rating < minStarRating) return false;
        // Organic: filter by name keyword (real data would have a flag)
        if (organic && !p.name.toLowerCase().includes('organic')) return false;
        // Bulk: filter products with qty >= 500
        if (bulk) {
          const qtyNum = parseInt(p.qty) || 0;
          if (qtyNum < 500) return false;
        }
        return true;
      });

      renderProducts(filtered);
    }

    function toggleFilterSidebar() {
      const sidebar = document.getElementById('filter-sidebar');
      const label   = document.getElementById('filter-btn-label');
      const btn     = document.getElementById('filter-toggle-btn');
      const isHidden = sidebar.classList.toggle('hidden');
      label.textContent = isHidden ? 'Filters' : '✕ Close Filters';
      btn.style.background = isHidden ? '' : 'var(--primary)';
      btn.style.color      = isHidden ? '' : '#fff';
      btn.style.borderColor = isHidden ? '' : 'var(--primary)';
    }

    function clearMarketFilters() {
      const s = document.getElementById('mkt-search'); if (s) s.value = '';
      const c = document.getElementById('mkt-cat');    if (c) c.value = '';
      const mn = document.getElementById('mkt-min');   if (mn) mn.value = '';
      const mx = document.getElementById('mkt-max');   if (mx) mx.value = '';
      const km = document.getElementById('mkt-km');    if (km) { km.value = 50; document.getElementById('km-val').textContent = '50'; }
      const co = document.getElementById('ch-organic'); if (co) co.checked = false;
      const cc = document.getElementById('ch-cert');    if (cc) cc.checked = false;
      const cb = document.getElementById('ch-bulk');    if (cb) cb.checked = false;
      minStarRating = 0;
      document.querySelectorAll('#star-filter .star-btn').forEach((b, i) => b.textContent = i < 4 ? '⭐' : '☆');
      renderProducts();
    }

    // ==================== INIT ====================
    renderListings();
    renderFarmers();
    renderProducts();
    renderFarmerStats();
    renderAdminStats();
    syncBadge();
    updateAdminBadge();
    updateFarmerOrdersBadge();
  