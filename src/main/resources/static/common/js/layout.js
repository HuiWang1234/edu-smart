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
          { key: 'account', text: '账号运维', ico: '▤', href: '/admin/account.html' },
          { key: 'student', text: '学生账号维护', ico: '◇', href: '/admin/student.html' },
          { key: 'notice', text: '站内通知', ico: '✉', href: '/admin/notice.html' },
          { key: 'template', text: '消息模板', ico: '✎', href: '/admin/template.html' },
          { key: 'config', text: '系统参数', ico: '⚙', href: '/admin/config.html' },
          { key: 'class', text: '班级与学生管理', ico: '▦', href: '/admin/class.html' }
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
        /* 教师端 A（/teacher/teachera/）：course / homework / qb */
        /* 教师端 B（/teacher/teacherb/）：exam / lab / kg */
        /* 教师端 C（/teacher/teacherc/）：class / import / notice */
        { label: '教学业务', items: [
          { key: 'class', text: '班级与业务管理', ico: '▦', soon: true }, // C: /teacher/teacherc/class.html
          { key: 'import', text: '学生账号导入', ico: '⇪', soon: true },  // C: /teacher/teacherc/import.html
          { key: 'course', text: '课程管理', ico: '▤', soon: true },      // A: /teacher/teachera/course.html
          { key: 'homework', text: '作业管理', ico: '✎', soon: true },    // A: /teacher/teachera/homework.html
          { key: 'qb', text: '题型题库', ico: '▦', soon: true },          // A: /teacher/teachera/qb.html
          { key: 'exam', text: '考试管理', ico: '◷', soon: true },        // B: /teacher/teacherb/exam.html
          { key: 'lab', text: '实验管理', ico: '⌘', soon: true },         // B: /teacher/teacherb/lab.html
          { key: 'kg', text: '知识图谱编辑', ico: '✧', soon: true },      // B: /teacher/teacherb/kg.html
          { key: 'notice', text: '消息中心', ico: '✉', href: '/teacher/teacherc/notice.html' } // C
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
          { key: 'home', text: '个人主页', ico: '⌂', href: '/student/home.html' } // 共用主页，组长维护
        ]},
        /* 学生端 A（/student/studenta/）：course / homework / exam / ai */
        /* 学生端 B（/student/studentb/）：lab / kg / notice / center */
        { label: '学习业务', items: [
          { key: 'course', text: '课程学习', ico: '▤', soon: true },   // A: /student/studenta/course.html
          { key: 'homework', text: '作业提交', ico: '✎', soon: true }, // A: /student/studenta/homework.html
          { key: 'exam', text: '在线考试', ico: '◷', soon: true },     // A: /student/studenta/exam.html
          { key: 'ai', text: '课程 AI 助教', ico: '✧', soon: true },   // A: /student/studenta/ai.html
          { key: 'lab', text: '在线实验与评测', ico: '⌘', href: '/student/studentb/lab.html' }, // B: /student/studentb/lab.html
          { key: 'kg', text: '知识图谱', ico: '◈', href: '/student/studentb/kg.html' }, // B: /student/studentb/kg.html
          { key: 'notice', text: '消息中心', ico: '✉', href: '/student/studentb/notice.html' } // B
        ]},
        { label: '账户设置', items: [
          { key: 'profile', text: '个人信息', ico: '☰', href: '/common/profile.html' }, // 共用页
          { key: 'center', text: '个人中心', ico: '◇', href: '/student/studentb/center.html' } // B: /student/studentb/center.html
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
        <button class="topbar-icon" id="notice-btn" title="站内通知" type="button" style="position:relative">✉<span id="notice-badge" style="display:none;position:absolute;top:0;right:0;min-width:15px;height:15px;padding:0 3px;border-radius:8px;background:#C0564B;color:#fff;font-size:10px;line-height:15px;text-align:center;font-weight:700"></span></button>
        <span class="topbar-sep"></span>
        <div class="user-chip">
          <div class="avatar">${Edu.escapeHtml(initial)}</div>
          <span><strong>${Edu.escapeHtml(user.realName || user.username)}</strong> · ${Edu.escapeHtml(user.roleName)}</span>
        </div>
        <button class="btn btn-outline btn-sm" id="logout-btn" type="button">退出登录</button>
      </div>`;
    main.insertBefore(topbar, main.firstChild);
    document.getElementById('logout-btn').addEventListener('click', Edu.logout);
    const noticeUrls = {
      ADMIN: '/admin/notice.html',
      TEACHER: '/teacher/teacherc/notice.html',
      STUDENT: '/student/studentb/notice.html'
    };
    document.getElementById('notice-btn').addEventListener('click', () => {
      location.href = noticeUrls[user.roleCode] || '/student/studentb/notice.html';
    });
    try {
      const res = await Edu.api('/api/notification/unread-count');
      const badge = document.getElementById('notice-badge');
      const count = Number(res.unreadCount || 0);
      if (badge && count > 0) {
        badge.textContent = count > 99 ? '99+' : String(count);
        badge.style.display = 'block';
      }
    } catch (e) { /* 未读徽标加载失败不影响页面 */ }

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
    // 管理员端放行 /admin/ 下全部页面，组员新增页面后只需在上方菜单登记 href
    if (roleCode === 'ADMIN' && pathname.startsWith('/admin/')) return true;
    // 教师端放行 /teacher/ 下全部页面（含 teachera/、teacherb/、teacherc/ 子目录），
    // 组员新增页面后只需在上方菜单登记 href，无需再改这里
    if (roleCode === 'TEACHER' && pathname.startsWith('/teacher/')) return true;
    // 学生端放行 /student/ 下全部页面（含 studenta/、studentb/ 子目录），
    // 组员新增页面后只需在上方菜单登记 href，无需再改这里
    if (roleCode === 'STUDENT' && pathname.startsWith('/student/')) return true;
    return false;
  }

  global.EduLayout = { init, MENUS };
})(window);
