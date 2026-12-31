/* 三端统一左侧导航与顶栏：按当前登录角色渲染菜单 */
(function (global) {
  const MENUS = {
    ADMIN: {
      home: '/admin/home.html',
      groups: [
        { label: '工作台', items: [
          { key: 'home', text: '个人主页', ico: '⌂', href: '/admin/home.html' }
        ]},
        { label: '业务管理', items: [
          { key: 'audit', text: '用户审核', ico: '✓', href: '/admin/audit.html' },
          { key: 'user', text: '用户与角色管理', ico: '◈', soon: true },
          { key: 'loginlog', text: '账号与登录记录', ico: '▤', soon: true },
          { key: 'notice', text: '站内通知', ico: '✉', soon: true },
          { key: 'config', text: '系统参数', ico: '⚙', soon: true },
          { key: 'class', text: '班级与学生管理', ico: '▦', soon: true }
        ]},
        { label: '账户设置', items: [
          { key: 'profile', text: '个人信息', ico: '☰', href: '/common/profile.html' }
        ]}
      ]
    },
    TEACHER: {
      home: '/teacher/home.html',
      groups: [
        { label: '工作台', items: [
          { key: 'home', text: '个人主页', ico: '⌂', href: '/teacher/home.html' }
        ]},
        { label: '教学业务', items: [
          { key: 'class', text: '班级与业务管理', ico: '▦', soon: true },
          { key: 'course', text: '课程管理', ico: '▤', soon: true },
          { key: 'homework', text: '作业管理', ico: '✎', href: '/teacher/workspace.html?tab=homeworks' },
          { key: 'qb', text: '题型题库', ico: '▦', soon: true },
          { key: 'exam', text: '考试管理', ico: '◷', href: '/teacher/workspace.html?tab=exams' },
          { key: 'lab', text: '实验管理', ico: '⌘', href: '/teacher/workspace.html?tab=labs' },
          { key: 'kg', text: '知识图谱编辑', ico: '✧', href: '/teacher/workspace.html?tab=knowledge' },
          { key: 'notice', text: '站内通知', ico: '✉', href: '/teacher/workspace.html?tab=notifications' }
        ]},
        { label: '账户设置', items: [
          { key: 'profile', text: '个人信息', ico: '☰', href: '/common/profile.html' }
        ]}
      ]
    },
    STUDENT: {
      home: '/student/home.html',
      groups: [
        { label: '工作台', items: [
          { key: 'home', text: '个人主页', ico: '⌂', href: '/student/home.html' }
        ]},
        { label: '学习业务', items: [
          { key: 'course', text: '课程学习', ico: '▤', soon: true },
          { key: 'homework', text: '作业提交', ico: '✎', soon: true },
          { key: 'exam', text: '在线考试', ico: '◷', soon: true },
          { key: 'ai', text: '课程 AI 助教', ico: '✧', soon: true },
          { key: 'lab', text: '在线实验与评测', ico: '⌘', href: '/student/labs.html' },
          { key: 'kg', text: '知识图谱', ico: '◈', soon: true }
        ]},
        { label: '账户设置', items: [
          { key: 'profile', text: '个人信息', ico: '☰', href: '/common/profile.html' }
        ]}
      ]
    }
  };

  function todayText() {
    const d = new Date();
    const week = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'][d.getDay()];
    return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 ${week}`;
  }

  async function init(activeKey) {
    const user = await Edu.requireLogin();
    if (!user) return null;
    const config = MENUS[user.roleCode];
    if (!config || !isAllowedPath(user.roleCode, location.pathname)) {
      Edu.toast('已按角色跳转至对应客户端', true);
      location.href = user.homePath;
      return null;
    }

    const app = document.getElementById('app');
    const main = app.querySelector('.main');
    let activeText = '个人主页';

    const navHtml = config.groups.map(g => `
      <div class="sidebar-section">${g.label}</div>
      ${g.items.map(it => {
        const isActive = it.key === activeKey;
        if (isActive) activeText = it.text;
        return `<a class="nav-item ${isActive ? 'active' : ''}" ${it.href ? `href="${it.href}"` : 'data-soon="1"'} title="${it.text}">
          <span class="ico">${it.ico}</span><span class="label">${it.text}</span>
          ${it.soon ? '<span class="soon">待开放</span>' : ''}
        </a>`;
      }).join('')}`).join('');

    const sidebar = document.createElement('aside');
    sidebar.className = 'sidebar';
    sidebar.innerHTML = `
      <a class="sidebar-brand" href="${config.home}">
        <div class="brand-mark">E</div>
        <div class="brand-text"><strong>课程智慧教学平台</strong><small>EDUHUB · ACADEMIC</small></div>
      </a>
      <nav>${navHtml}</nav>
      <div class="sidebar-foot">EduHub</div>`;
    app.insertBefore(sidebar, main);

    const topbar = document.createElement('header');
    topbar.className = 'topbar';
    const initial = (user.realName || user.username || 'U').slice(0, 1);
    topbar.innerHTML = `
      <div class="topbar-title">
        <span class="crumb">${activeText}</span>
        <span class="divider"></span>
      </div>
      <div class="topbar-right">
        <span class="topbar-date">${todayText()}</span>
        <span class="topbar-sep"></span>
        <button class="topbar-icon" id="notice-btn" title="站内通知" type="button">✉</button>
        <span class="topbar-sep"></span>
        <div class="user-chip">
          <div class="avatar">${Edu.escapeHtml(initial)}</div>
          <span><strong>${Edu.escapeHtml(user.realName || user.username)}</strong> · ${Edu.escapeHtml(user.roleName)}</span>
        </div>
        <button class="btn btn-outline btn-sm" id="logout-btn" type="button">退出登录</button>
      </div>`;
    main.insertBefore(topbar, main.firstChild);
    document.getElementById('logout-btn').addEventListener('click', Edu.logout);
    document.getElementById('notice-btn').addEventListener('click', () => {
      if (user.roleCode === 'TEACHER') location.href = '/teacher/workspace.html?tab=notifications';
      else Edu.toast('「站内通知」模块开发中', false);
    });

    sidebar.querySelectorAll('[data-soon]').forEach(el => {
      el.addEventListener('click', ev => {
        ev.preventDefault();
        Edu.toast('「' + el.querySelector('.label').textContent + '」模块开发中', false);
      });
    });
    return user;
  }

  function isAllowedPath(roleCode, pathname) {
    if (pathname === '/common/profile.html') return true;
    if (roleCode === 'ADMIN' && (pathname === '/admin/home.html' || pathname === '/admin/audit.html')) return true;
    if (roleCode === 'TEACHER' && (pathname === '/teacher/home.html' || pathname === '/teacher/workspace.html')) return true;
    if (roleCode === 'STUDENT' && (pathname === '/student/home.html' || pathname === '/student/labs.html')) return true;
    return false;
  }

  global.EduLayout = { init, MENUS };
})(window);
