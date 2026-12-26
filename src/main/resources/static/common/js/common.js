/* 公共请求、登录态校验与展示工具 */
(function (global) {
  async function api(path, options = {}) {
    const opts = {
      credentials: 'same-origin',
      headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
      ...options
    };
    if (opts.body && typeof opts.body !== 'string') {
      opts.body = JSON.stringify(opts.body);
    }
    const resp = await fetch(path, opts);
    let json;
    try {
      json = await resp.json();
    } catch (e) {
      throw new Error('服务响应格式异常（HTTP ' + resp.status + '）');
    }
    if (!resp.ok || json.code !== 0) {
      const err = new Error(json.message || '请求失败（HTTP ' + resp.status + '）');
      err.code = json.code ?? resp.status;
      throw err;
    }
    return json.data;
  }

  function escapeHtml(value) {
    if (value === null || value === undefined) return '—';
    return String(value)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  function formatTime(value) {
    if (!value) return '—';
    const d = new Date(value);
    if (isNaN(d.getTime())) return String(value);
    const pad = n => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  function roleBadge(code, name) {
    const map = { ADMIN: 'badge-blue', TEACHER: 'badge-green', STUDENT: 'badge-amber' };
    return `<span class="badge ${map[code] || 'badge-gray'}">${escapeHtml(name || code || '未知')}</span>`;
  }

  function auditBadge(status) {
    const map = {
      PENDING: ['badge-amber', '待审核'],
      APPROVED: ['badge-green', '已通过'],
      REJECTED: ['badge-red', '已驳回']
    };
    const [cls, text] = map[status] || ['badge-gray', status || '—'];
    return `<span class="badge ${cls}">${text}</span>`;
  }

  function statusBadge(status) {
    return status === 'ACTIVE'
      ? '<span class="badge badge-green">正常</span>'
      : '<span class="badge badge-red">已停用</span>';
  }

  function alertBox(id, message, type = 'error') {
    const el = document.getElementById(id);
    if (!el) return;
    el.className = `alert alert-${type} show`;
    el.textContent = message;
  }

  function clearAlert(id) {
    const el = document.getElementById(id);
    if (el) el.className = 'alert';
  }

  let toastTimer;
  function toast(message, ok = true) {
    let el = document.getElementById('global-toast');
    if (!el) {
      el = document.createElement('div');
      el.id = 'global-toast';
      el.className = 'toast';
      document.body.appendChild(el);
    }
    el.textContent = message;
    el.className = 'toast ' + (ok ? 'ok' : 'err');
    el.style.display = 'block';
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => { el.style.display = 'none'; }, 2800);
  }

  async function logout() {
    try { await api('/api/auth/logout', { method: 'POST' }); } catch (e) { /* ignore */ }
    location.href = '/login.html';
  }

  /** 校验登录态；未登录直接跳转登录页 */
  async function requireLogin() {
    try {
      return await api('/api/auth/me');
    } catch (e) {
      const redirect = encodeURIComponent(location.pathname + location.search);
      location.href = '/login.html?redirect=' + redirect;
      return null;
    }
  }

  global.Edu = {
    api, escapeHtml, formatTime, roleBadge, auditBadge, statusBadge,
    alertBox, clearAlert, toast, logout, requireLogin
  };
})(window);
