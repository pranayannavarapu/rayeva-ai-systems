/* ── Tab Switching ───────────────────────────────────── */
function switchTab(tabId, clickedBtn) {
  document.querySelectorAll('.tab-content').forEach(el => el.classList.remove('active'));
  document.querySelectorAll('.tab-btn').forEach(el => el.classList.remove('active'));
  document.getElementById('tab-' + tabId).classList.add('active');
  clickedBtn.classList.add('active');
}

/* ── Helpers ─────────────────────────────────────────── */
function show(id)   { document.getElementById(id).classList.remove('hidden'); }
function hide(id)   { document.getElementById(id).classList.add('hidden'); }
function text(id,v) { document.getElementById(id).textContent = v; }

function renderTags(id, csv) {
  const el = document.getElementById(id);
  el.innerHTML = '';
  (csv || '').split(',').map(t => t.trim()).filter(Boolean).forEach(tag => {
    const span = document.createElement('span');
    span.textContent = tag;
    el.appendChild(span);
  });
}

/* ── Category Generator ──────────────────────────────── */
async function generateCategory() {
  const name = document.getElementById('cat-name').value.trim();
  const desc = document.getElementById('cat-desc').value.trim();

  if (!name || !desc) {
    alert('Please enter both a product name and description.');
    return;
  }

  // Reset UI
  hide('cat-result-card');
  hide('cat-error');
  show('cat-loader');
  const btn = document.getElementById('cat-btn');
  btn.disabled = true;

  try {
    const res = await fetch('/api/category', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, description: desc })
    });

    const data = await res.json();

    if (!res.ok) {
      throw new Error(data || 'Server error');
    }

    // Populate result card
    text('res-category',    data.category    || '—');
    text('res-subcategory', data.subCategory || '—');
    renderTags('res-seo',     data.seoTags               || '');
    renderTags('res-filters', data.sustainabilityFilters || '');
    document.getElementById('cat-raw').textContent = JSON.stringify(data, null, 2);

    hide('cat-loader');
    show('cat-result-card');

  } catch (err) {
    hide('cat-loader');
    const errEl = document.getElementById('cat-error');
    errEl.textContent = '⚠ ' + err.message;
    show('cat-error');
  } finally {
    btn.disabled = false;
  }
}

/* ── Proposal Generator ──────────────────────────────── */
async function generateProposal() {
  const company      = document.getElementById('prop-company').value.trim();
  const requirements = document.getElementById('prop-req').value.trim();
  const budget       = document.getElementById('prop-budget').value.trim();

  if (!company || !requirements) {
    alert('Please enter at least a company name and requirements.');
    return;
  }

  // Reset UI
  hide('prop-result-card');
  hide('prop-error');
  show('prop-loader');
  const btn = document.getElementById('prop-btn');
  btn.disabled = true;

  try {
    const res = await fetch('/api/proposal', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ company, requirements, budget })
    });

    const data = await res.json();

    if (!res.ok) {
      throw new Error(JSON.stringify(data));
    }

    // Product mix table
    const tbody = document.getElementById('prop-mix-body');
    tbody.innerHTML = '';
    (data.product_mix || []).forEach(item => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>${item.product  || '—'}</td>
        <td>${item.quantity  || '—'}</td>
        <td>${item.unit_price || '—'}</td>
        <td>${item.reason   || '—'}</td>`;
      tbody.appendChild(tr);
    });

    // Cost breakdown
    const cost = data.cost_breakdown || {};
    const costEl = document.getElementById('prop-cost');
    costEl.innerHTML = ['subtotal','logistics','taxes','total'].map(key => `
      <div class="result-item">
        <span class="label">${key.charAt(0).toUpperCase() + key.slice(1)}</span>
        <span class="value">${cost[key] || '—'}</span>
      </div>`).join('');

    // Impact summary
    const impact = data.impact_summary || {};
    const impactEl = document.getElementById('prop-impact');
    impactEl.innerHTML = Object.entries(impact).map(([k, v]) => `
      <div class="result-item">
        <span class="label">${k.replace(/_/g,' ')}</span>
        <span class="value">${v}</span>
      </div>`).join('');

    document.getElementById('prop-raw').textContent = JSON.stringify(data, null, 2);

    hide('prop-loader');
    show('prop-result-card');

  } catch (err) {
    hide('prop-loader');
    const errEl = document.getElementById('prop-error');
    errEl.textContent = '⚠ ' + err.message;
    show('prop-error');
  } finally {
    btn.disabled = false;
  }
}
