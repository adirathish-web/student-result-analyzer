const API_BASE = 'http://localhost:8080';

function getAuth() {
  try { return JSON.parse(localStorage.getItem('sra-auth')) || null; } catch { return null; }
}
function setAuth(auth){ localStorage.setItem('sra-auth', JSON.stringify(auth)); }
function clearAuth(){ localStorage.removeItem('sra-auth'); }

function setDarkMode(enabled) {
  if (enabled) document.documentElement.classList.add('dark');
  else document.documentElement.classList.remove('dark');
  localStorage.setItem('sra-dark', enabled ? '1' : '0');
}
function initDarkMode() {
  const saved = localStorage.getItem('sra-dark');
  setDarkMode(saved === '1');
}

async function api(path, options = {}) {
  const res = await fetch(API_BASE + path, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });
  if (!res.ok) {
    try {
      const data = await res.json();
      throw new Error(data.message || 'Request failed');
    } catch (e) {
      window.location.href = './error.html';
      throw e;
    }
  }
  const contentType = res.headers.get('content-type') || '';
  if (contentType.includes('application/json')) return res.json();
  return res.text();
}

function qs(sel){ return document.querySelector(sel); }
function qsa(sel){ return Array.from(document.querySelectorAll(sel)); }

function formatNumber(n){ return new Intl.NumberFormat().format(n); }

function downloadBlob(filename, content, type='text/csv'){
  const blob = new Blob([content], {type});
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url; a.download = filename; a.click();
  URL.revokeObjectURL(url);
}

// Charts using Chart.js CDN (loaded per page)
function renderBarChart(ctx, labels, data){
  return new Chart(ctx, { type: 'bar', data: { labels, datasets:[{ label:'Avg CGPA', data, backgroundColor:'#3b82f6' }] }, options: { responsive:true, plugins:{ legend:{ display:false }}}});
}
function renderPieChart(ctx, labels, data){
  return new Chart(ctx, { type: 'pie', data: { labels, datasets:[{ data, backgroundColor:['#22c55e','#ef4444'] }] }, options: { responsive:true }});
}
function renderLineChart(ctx, labels, data, label='SGPA'){
  return new Chart(ctx, { type: 'line', data: { labels, datasets:[{ label, data, fill:false, borderColor:'#10b981' }] }, options: { responsive:true }});
}

export { api, qs, qsa, getAuth, setAuth, clearAuth, initDarkMode, setDarkMode, renderBarChart, renderPieChart, renderLineChart, formatNumber, downloadBlob };
