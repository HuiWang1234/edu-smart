const query = new URLSearchParams(location.search);
const teachingTab = document.body.dataset.module;

async function initTeachingPage() {
  if (await EduLayout.init(teachingTab)) await startTeaching();
}

initTeachingPage().catch(err => {
  if (err.code === 401) location.href = "/login.html";
  else document.querySelector(".content").textContent = "页面加载失败，请刷新重试。";
});

async function startTeaching() {
  const base = "/api/teacher",
    root = document.querySelector(".content");
  root.classList.add("teach");
  const $ = (s) => document.querySelector(s),
    all = (s) => Array.from(document.querySelectorAll(s));
  const e = (x) => Edu.escapeHtml(x ?? ""),
    time = Edu.formatTime;
  const api = (p = "", body, method = "POST") =>
    Edu.api(base + p, body === undefined ? {} : { method, body });
  const statuses = { DRAFT: "草稿", PUBLISHED: "已发布", CLOSED: "已结课" };
  const levels = { EASY: "简单", MEDIUM: "中等", HARD: "困难" };
  const btn = (text, action, id = "", kind = "outline") =>
    `<button type="button" class="btn btn-sm btn-${kind}" data-act="${action}" data-id="${id}">${e(text)}</button>`;
  const opt = (v, t, s) =>
    `<option value="${e(v)}" ${String(v) === String(s) ? "selected" : ""}>${e(t)}</option>`;
  const options = (o, s) =>
    Object.entries(o)
      .map(([v, t]) => opt(v, t, s))
      .join("");
  const field = (label, name, value = "", attrs = "required") =>
    `<label>${label}<input name="${name}" value="${e(value)}" ${attrs}></label>`;
  const area = (label, name, value = "", attrs = "") =>
    `<label>${label}<textarea rows="3" name="${name}" ${attrs}>${e(value)}</textarea></label>`;
  const select = (label, name, opts) =>
    `<label>${label}<select required name="${name}">${opts}</select></label>`;
  const checked = (n) =>
    all('input[name="' + n + '"]:checked').map((i) => +i.value);
  const badge = (t) => `<span class="tag">${e(t)}</span>`;
  const table = (heads, rows, empty = "暂无记录") =>
    `<div class="scroll"><table><thead><tr>${heads.map((h) => "<th>" + h + "</th>").join("")}</tr></thead><tbody>${rows.map((row) => "<tr>" + row.map((cell) => "<td>" + cell + "</td>").join("") + "</tr>").join("")}</tbody></table>${rows.length ? "" : '<p class="blank">' + empty + "</p>"}</div>`;
  const head = (title, sub, actions) =>
    `<div class="bar"><div><h1>${e(title)}</h1><small>${e(sub)}</small></div>${actions}</div>`;
  const link = (url, name) =>
    url && /^(https?:\/\/|\/(?![\/\\]))/i.test(url)
      ? `<a href="${e(url)}" target="_blank" rel="noopener noreferrer">↓ ${e(name || "下载附件")}</a>`
      : "";
  const ids = (s) => (s ? String(s).split(",").map(Number) : []);
  let data,
    detail,
    course = Number(query.get("course")) || 0,
    type = 0,
    work = 0,
    roster = [],
    filters = "",
    busy = false;
  const route = () => "/qb/" + course;
  const courseOptions = (c) =>
    data.courses.map((x) => opt(x.course_id, x.course_name, c)).join("");
  const groupOptions = (id, list = data.classes) =>
    list
      .map((x) => opt(x.class_id, x.grade + " · " + x.class_name, id))
      .join("");
  const dialog = document.createElement("dialog");
  dialog.className = "teach";
  document.body.append(dialog);
  const error = (err) => {
    if (err.code === 401) location.href = "/login.html";
    else if (dialog.open)
      dialog.querySelector(".err").textContent = err.message;
    else Edu.toast(err.message, false);
  };
  function modal(title, html, save, label = "保存") {
    dialog.innerHTML = `<form><div class="bar"><h2>${e(title)}</h2>${btn("关闭", "close")}</div>${html}<div class="err" role="alert"></div>${save ? '<button class="btn btn-primary">' + label + "</button>" : ""}</form>`;
    if (!dialog.open) dialog.showModal();
    const form = dialog.querySelector("form");
    form.onsubmit = async (ev) => {
      ev.preventDefault();
      if (!save || busy) return;
      busy = true;
      try {
        const fd = new FormData(form);
        await save(Object.fromEntries(fd), fd);
        dialog.close();
        Edu.toast("已保存", true);
        await load();
      } catch (err) {
        error(err);
      } finally {
        busy = false;
      }
    };
    return form.elements;
  }
  async function load() {
    data = await api("/course/overview" + filters);
    const aliases = { NOT_STARTED: "DRAFT", IN_PROGRESS: "PUBLISHED", FINISHED: "CLOSED" };
    for (const c of data.courses) c.status = aliases[c.status] ?? c.status;
    if (teachingTab === "course") return courses();
    if (teachingTab === "homework") return work ? showWork() : homework();
    if (!data.courses.some((c) => c.course_id === course))
      course = data.courses[0]?.course_id || 0;
    if (course) detail = await api("/course/" + course);
    bank();
  }
  function courses() {
    const kw = new URLSearchParams(filters).get("keyword") || "";
    root.innerHTML =
      head(
        "课程管理",
        "共 " + data.courses.length + " 门课程",
        btn("＋ 新建课程", "editCourse", 0, "primary"),
      ) +
      `<section class="card"><form id="filter" class="tools"><input aria-label="课程名称" name="keyword" placeholder="输入课程名" value="${e(kw)}"><button class="btn btn-outline">搜索</button>${btn("重置", "reset")}</form>` +
      table(
        ["课程名称", "授课教师", "关联班级", "状态", "管理"],
        data.courses.map((c) => [
          `<strong>${e(c.course_name)}</strong><br><small>${e(c.course_code)}</small>`,
          e(c.real_name),
          e(c.classes || "未关联"),
          badge(statuses[c.status]),
          btn("详情", "detail", c.course_id) +
            btn("编辑", "editCourse", c.course_id) +
            btn("删除", "delCourse", c.course_id),
        ]),
        "未找到课程，可新建课程或重置搜索",
      ) +
      "</section>";
  }
  function editCourse(id) {
    const c = data.courses.find((x) => x.course_id === id) || {};
    modal(
      id ? "编辑课程" : "新建课程",
      field("课程名称", "name", c.course_name, 'required maxlength="150"') +
        `<div class="pair">${field("课程编号", "code", c.course_code, 'maxlength="50"')}${select("状态", "status", options(statuses, c.status))}</div>` +
        area("课程大纲", "outline", c.outline) +
        `<div>课程介绍<div class="tools" id="formats" role="group" aria-label="文字格式">${btn("粗体", "bold")}${btn("斜体", "italic")}${btn("下划线", "underline")}${btn("列表", "insertUnorderedList")}</div>
        <small id="format-help">选中文字后点击按钮可修改格式。只放光标时，格式将用于接下来输入的文字。</small>
        <div id="intro" contenteditable="true" role="textbox" aria-label="课程介绍" aria-describedby="format-help" aria-multiline="true"></div></div>
 <fieldset><legend>关联班级</legend>${data.classes.map((b) => `<label><input type="checkbox" name="classes" value="${b.class_id}" ${ids(c.class_ids).includes(b.class_id) ? "checked" : ""}>${e(b.grade + " · " + b.class_name + " · " + b.major)}</label>`).join("") || "暂无班级，请联系班级管理员"}</fieldset>`,
      async (v) => {
        await api("/course/" + id, {
          ...v,
          classes: checked("classes"),
          intro: $("#intro").innerHTML,
        });
        filters = "";
      },
    );
    rich($("#intro"), c.description_html);
    // Keep the editor selection when pressing a formatting button.
    $("#formats").onmousedown = (ev) => ev.preventDefault();
    updateFormats();
    $("#intro").onpaste = (ev) => {
      ev.preventDefault();
      document.execCommand(
        "insertText",
        false,
        ev.clipboardData.getData("text/plain"),
      );
    };
  }
  function updateFormats() {
    const editor = dialog.querySelector("#intro[contenteditable]");
    if (!dialog.open || !editor) return;
    const inside = editor.contains(window.getSelection()?.anchorNode);
    for (const button of dialog.querySelectorAll("#formats button")) {
      button.setAttribute("aria-pressed", String(inside && document.queryCommandState(button.dataset.act)));
    }
  }
  document.addEventListener("selectionchange", updateFormats);
  dialog.addEventListener("input", updateFormats);
  dialog.addEventListener("keyup", updateFormats);

  function rich(node, html) {
    const template = document.createElement("template");
    template.innerHTML = html || "";
    for (const el of template.content.querySelectorAll("*")) {
      if (!/^(B|I|U|STRONG|EM|P|DIV|BR|UL|OL|LI|H3)$/.test(el.tagName))
        el.replaceWith(el.textContent);
      else for (const a of [...el.attributes]) el.removeAttribute(a.name);
    }
    node.replaceChildren(template.content);
  }
  async function showCourse(id) {
    const c = data.courses.find((x) => x.course_id === id),
      d = await api("/course/" + id);
    modal(
      c.course_name,
      `<p>${badge(statuses[c.status])}　${e(c.real_name)}　${e(c.classes || "未关联班级")}</p>
 <h3>课程介绍</h3><div id="intro"></div><h3>课程大纲</h3><div class="text">${e(c.outline || "暂无")}</div>
 <h3>历史作业</h3>${table(
   ["作业", "班级", "截止时间"],
   data.work
     .filter((x) => x.course_id === id)
     .map((x) => [e(x.title), e(x.class_name), time(x.deadline)]),
 )}
 <h3>考试记录</h3>${table(
   ["考试", "开始时间"],
   d.exams.map((x) => [e(x.name), time(x.start_time)]),
 )}
 <a href="qb.html?course=${id}">进入课程题库 →</a>`,
    );
    rich($("#intro"), c.description_html);
  }

  function homework() {
    const f = new URLSearchParams(filters);
    root.innerHTML =
      head(
        "作业管理",
        "按课程、班级和时间状态查看提交进度",
        btn("＋ 创建作业", "publish", 0, "primary"),
      ) +
      `<section class="card"><form class="tools" id="filter"><select name="course">${opt(0, "全部课程") + courseOptions(f.get("course"))}</select><select name="groupId">${opt(0, "全部班级") + groupOptions(f.get("groupId"))}</select><select name="phase">${opt("", "全部状态") + ["未开始", "进行中", "已截止"].map((p) => opt(p, p, f.get("phase"))).join("")}</select><button class="btn btn-outline">筛选</button>${btn("重置", "reset")}</form>` +
      table(
        [
          "作业",
          "课程 / 班级",
          "状态",
          "截止时间",
          "已交 / 总人数",
          "已批",
          "",
        ],
        data.work.map((h) => [
          e(h.title),
          e(h.course_name) + "<br>" + e(h.class_name),
          badge(h.phase),
          time(h.deadline),
          h.submitted + " / " + h.total,
          h.graded,
          btn("查看与批改", "work", h.homework_id),
        ]),
      ) +
      "</section>";
  }
  function publish() {
    const local = (d) =>
      new Date(d - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
    const inputs = modal(
      "创建作业",
      field("作业名称", "title", "", 'required maxlength="200"') +
        select("关联课程", "course", courseOptions()) +
        select("关联班级", "groupId", "") +
        `<div class="pair">${field("开始时间", "start", local(new Date()), 'required type="datetime-local"')}${field("截止时间", "deadline", local(new Date(Date.now() + 604800000)), 'required type="datetime-local"')}</div>` +
        area("作业要求", "requirement", "", "required") +
        field("附件（可选，最多 1 MB）", "file", "", 'type="file"') +
        "<small>发布后将立即通知关联班级的学生。</small>",
      async (v, fd) => {
        if (v.file.size > 1048576) throw Error("附件不能超过 1 MB");
        for (const k of ["start", "deadline"])
          fd.set(k, new Date(v[k]).toISOString());
        const res = await fetch(base + "/homework", {
          method: "POST",
          body: fd,
          headers: { "X-Teaching": "1" },
        });
        const json = await res.json();
        if (json.code !== 0) throw Error(json.message || "发布失败");
        filters = "";
      },
      "发布作业",
    );
    inputs.course.onchange = () => {
      const c = data.courses.find((c) => c.course_id === +inputs.course.value);
      inputs.groupId.innerHTML =
        groupOptions(
          0,
          data.classes.filter((b) => ids(c?.class_ids).includes(b.class_id)),
        ) || opt("", "请先在课程管理中关联班级");
    };
    inputs.course.onchange();
  }
  async function showWork() {
    const h = data.work.find((h) => h.homework_id === work);
    if (!h) {
      work = 0;
      return homework();
    }
    roster = await api("/homework/" + work);
    const scores = roster.filter((r) => r.score != null).map((r) => +r.score),
      missing = roster.filter((r) => !r.submission_id);
    root.innerHTML =
      head(
        h.title,
        h.course_name + " · " + h.class_name + " · " + h.phase,
        btn("返回列表", "back"),
      ) +
      `<section class="card"><small>${time(h.start_time)} 至 ${time(h.deadline)}</small><p class="text">${e(h.requirement)}</p>${link(h.attachment_url, h.attachment_name)}</section>
 <section class="card"><h2>成绩汇总</h2><div class="stats">${["已交 " + h.submitted + "/" + h.total, "已批 " + scores.length, "未批 " + (h.submitted - scores.length), "平均分 " + (scores.length ? (scores.reduce((a, b) => a + b, 0) / scores.length).toFixed(2) : "—"), "最高分 " + (scores.length ? Math.max(...scores) : "—"), "最低分 " + (scores.length ? Math.min(...scores) : "—")].map(badge).join("")}</div>` +
      table(
        ["学生", "提交时间", "批改状态", "成绩", "操作"],
        roster
          .filter((r) => r.submission_id)
          .map((r) => [
            e(r.real_name) + " · " + e(r.student_no),
            time(r.submit_time),
            badge(r.status === "GRADED" ? "已批" : "未批"),
            r.score ?? "—",
            btn("查看与评分", "grade", r.submission_id),
          ]),
        "还没有学生提交",
      ) +
      `</section><section class="card"><div class="bar"><h2>未交名单（${missing.length}）</h2>${missing.length && h.phase === "进行中" ? btn("发送催交提醒", "remind") : ""}</div>${missing.map((r) => badge(r.real_name + " · " + r.student_no)).join(" ") || "无"}</section>`;
  }
  function grade(id) {
    const r = roster.find((x) => x.submission_id === id);
    modal(
      "批改 · " + r.real_name,
      `<small>${time(r.submit_time)}</small><div class="text">${e(r.content_text || "无文字内容")}</div>${link(r.file_url, r.file_name)}` +
        field(
          "得分（0–100）",
          "score",
          r.score,
          'required type="number" min="0" max="100" step="0.01"',
        ) +
        area("评语", "comment", r.comment),
      (v) => api("/homework/grades/" + id, { ...v, score: +v.score }),
    );
  }

  const typeOptions = (t) =>
    detail.types.map((x) => opt(x.type_id, x.type_name, t)).join("");
  // Keep the current bank intact until the new course has loaded.
  root.addEventListener("change", async (ev) => {
    if (teachingTab !== "qb" || ev.target.id !== "course") return;
    const select = ev.target;
    const next = Number(select.value);
    if (busy || course === next) {
      select.value = course;
      return;
    }
    const card = root.querySelector(".qb");
    select.disabled = card.inert = busy = true;
    card.setAttribute("aria-busy", "true");
    try {
      const result = await api("/course/" + next);
      history.replaceState(null, "", "qb.html?course=" + next);
      course = next;
      detail = result;
      type = 0;
      bank();
      $("#course").focus({preventScroll: true});
    } catch (err) {
      select.value = course;
      error(err);
    } finally {
      select.disabled = card.inert = busy = false;
      card.removeAttribute("aria-busy");
    }
  });
  let page = 1, pendingType = "";
  const picks = new Set();
  const pageSize = 10;
  function bank() {
    picks.clear();
    page = 1;
    root.innerHTML = head(
      "题型与题库",
      course ? `${detail.types.length} 种题型 · ${detail.questions.length} 道题目 · ${detail.knowledge.length} 个知识点`
        : "选择课程后管理题型与题目",
      course ? `<label class="qb-select">课程<select id="course">${courseOptions(course)}</select></label>` : "",
    );
    if (!course) {
      root.innerHTML += '<section class="card"><a href="course.html">请先创建课程 →</a></section>';
      return;
    }
    const current = detail.types.find(t => pendingType ? t.type_code === pendingType : t.type_id === type) || detail.types[0];
    pendingType = "";
    type = current?.type_id || 0;
    const counts = new Map();
    for (const q of detail.questions) counts.set(q.type_id, (counts.get(q.type_id) || 0) + 1);
    const choices = detail.types.map(t =>
      opt(t.type_id, t.type_name + "（" + (counts.get(t.type_id) || 0) + " 题）", type)
    ).join("");
    root.innerHTML += `<section class="card qb">
      <div class="qb-type-row">
        ${current ? `<label for="qb-type">课程题型</label><select id="qb-type">${choices}</select>
          ${btn("管理题型","manageTypes")}` : `<strong>本课程暂无题型</strong>${btn("＋ 新增题型","newType")}`}
      </div>
      ${current ? `<div class="qb-line qb-search">
        <input id="qb-key" type="search" aria-label="搜索题干或知识点" placeholder="搜索题干或知识点">
        <select id="qb-filter" aria-label="筛选难度">${opt("","全部难度") + options(levels)}</select>
        ${btn("重置","clearFilter")}
        <div class="qb-actions">${btn("导入 JSON","import")}${btn("导出结果","export")}${btn("＋ 添加题目","question",0,"primary")}</div>
      </div>
      <div id="qb-batch" class="qb-line" hidden>
        <strong id="qb-count" aria-live="polite"></strong>
        ${btn("取消选择","unpick")}
        <select id="level" aria-label="目标难度">${opt("","选择目标难度") + options(levels)}</select>
        ${btn("批量改难度","difficulty")}${btn("批量删除","remove")}
      </div>
      <div id="qb-results"></div>` : ""}
    </section>`;
    if (!current) return;
    $("#qb-type").onchange = ev => {
      type = +ev.target.value;
      bank();
      $("#qb-type").focus();
    };
    $("#qb-key").oninput = $("#qb-filter").onchange = resetResults;
    $("#level").onchange = syncPicks;
    results();
  }

  function resetResults() {
    page = 1;
    picks.clear();
    results();
  }

  function matching() {
    const key = $("#qb-key").value.trim().toLowerCase();
    const level = $("#qb-filter").value;
    const names = new Map(detail.knowledge.map(k => [k.knowledge_id, k.name]));
    return detail.questions.filter(q => q.type_id === type && (!level || level === q.difficulty)
      && (!key || [q.stem, ...ids(q.knowledge).map(id => names.get(id))].join(" ").toLowerCase().includes(key)));
  }

  function syncPicks() {
    const boxes = all('[name="pick"]');
    const count = boxes.filter(b => b.checked).length;
    $("#all").checked = count > 0 && count === boxes.length;
    $("#all").indeterminate = count > 0 && count < boxes.length;
    $("#qb-batch").hidden = !picks.size;
    if (!picks.size) $("#level").value = "";
    $("#qb-count").textContent = "已选 " + picks.size + " 题";
    $('[data-act="difficulty"]').disabled = !$("#level").value;
    $('[data-act="export"]').textContent = picks.size ? "导出所选 JSON" : "导出筛选结果 JSON";
  }

  function results() {
    const rows = matching();
    const pages = Math.max(1, Math.ceil(rows.length / pageSize));
    const visible = rows.slice((page - 1) * pageSize, page * pageSize);
    $("#qb-results").innerHTML = table(
      ['<input type="checkbox" id="all" aria-label="全选本页" title="全选本页">',"题干","难度","知识点","操作"],
      visible.map(q => [
        `<input type="checkbox" name="pick" aria-label="选择题目 ${q.question_id}" value="${q.question_id}" ${picks.has(q.question_id) ? "checked" : ""}>`,
        `<div class="qb-stem">${e(q.stem)}</div>`,badge(levels[q.difficulty]),
        detail.knowledge.filter(k => ids(q.knowledge).includes(k.knowledge_id)).map(k => e(k.name)).join("、") || "—",
        btn("查看 / 编辑","question",q.question_id),
      ]), $("#qb-key").value || $("#qb-filter").value ? "没有匹配的题目，请调整筛选条件" : "该题型暂无题目，可添加题目或导入 JSON 文件",
    ) + `<div class="qb-line qb-pages"><small>共 ${rows.length} 题</small>${pages > 1 ?
      btn("上一页","page",page-1) + page + " / " + pages + btn("下一页","page",page+1) : ""}</div>`;
    for (const b of all('[data-act="page"]')) b.disabled = +b.dataset.id < 1 || +b.dataset.id > pages;
    $('[data-act="export"]').disabled = !rows.length;
    $("#all").disabled = !rows.length;
    const boxes = all('[name="pick"]');
    $("#qb-results").onchange = ev => {
      if (ev.target.id === "all") boxes.forEach(b => b.checked = ev.target.checked);
      for (const b of boxes) b.checked ? picks.add(+b.value) : picks.delete(+b.value);
      syncPicks();
    };
    syncPicks();
  }

  function availableTypes() {
    return Object.entries(detail.typeNames).filter(
      ([code]) => !detail.types.some(t => t.type_code === code),
    );
  }

  // Only selectable rows participate in "select all" and in the submitted batch.
  function bindTypeSelection(action, label) {
    const boxes = [...dialog.querySelectorAll('[name="typeChoice"]:enabled')];
    const toggle = dialog.querySelector("#type-all");
    const submit = dialog.querySelector(action);
    function sync() {
      const n = boxes.filter(b => b.checked).length;
      toggle.disabled = !boxes.length;
      toggle.indeterminate = n > 0 && n < boxes.length;
      toggle.checked = n > 0 && n === boxes.length;
      submit.disabled = n === 0;
      submit.textContent = n ? label + "（" + n + "）" : label;
    }
    toggle.onchange = () => {
      for (const box of boxes) box.checked = toggle.checked;
      sync();
    };
    boxes.forEach(box => box.onchange = sync);
    sync();
  }

  function manageTypes() {
    const counts = new Map();
    for (const q of detail.questions) counts.set(q.type_id, (counts.get(q.type_id) || 0) + 1);
    const rows = detail.types.map(t => {
      const count = counts.get(t.type_id) || 0;
      return `<div class="qb-type-item">
        <label><input type="checkbox" name="typeChoice" value="${t.type_id}" ${count ? "disabled" : ""}>
          <span>${e(t.type_name)}</span></label>
        <small>${count} 题</small>
        ${btn("修改名称", "rename", t.type_id)}
      </div>`;
    }).join("");
    modal("管理题型", `<div class="bar"><small>仅空题型可勾选删除</small>
      ${availableTypes().length ? btn("＋ 新增题型","newType",0,"primary") : "<small>已添加全部可用题型</small>"}</div>
      ${rows}
      <div class="bar qb-type-footer">
        <label><input type="checkbox" id="type-all">全选空题型</label>
        ${btn("删除所选", "delType")}
      </div>`);
    bindTypeSelection('[data-act="delType"]', "删除所选");
  }

  function addTypes() {
    const available = availableTypes();
    if (!available.length) throw Error("已添加全部可用题型");
    const choices = available.map(([code, names]) =>
      `<label><input type="checkbox" name="typeChoice" value="${e(code)}">${e(names[0])}</label>`,
    ).join("");
    modal("新增题型",
      `<div class="bar qb-type-footer"><small>可多选，仅显示本课程尚未添加的题型</small>
       <label><input type="checkbox" id="type-all">全选</label></div>
       <div class="qb-type-grid">${choices}</div>`,
      async (_, fd) => {
        const codes = fd.getAll("typeChoice");
        await api(route() + "/types/add", codes);
        pendingType = codes[0];
      }, "添加所选");
    bindTypeSelection("button:not([type])", "添加所选");
  }

  function renameType(id) {
    const t = detail.types.find(x => x.type_id === id);
    const names = detail.typeNames[t.type_code];
    const choices = names.map(name => opt(name, name, t.type_name)).join("");
    modal("修改题型名称",
      `<p>当前名称：${e(t.type_name)}</p><small>只修改显示名称，题目内容和答题方式保持不变。</small>` +
        select("显示名称", "name", (names.includes(t.type_name) ? "" : opt("", "请选择名称", "")) + choices),
      v => api(route() + "/types/" + id, v));
  }

  function question(id) {
    const q = detail.questions.find((x) => x.question_id === id) || {};
    const fields = modal(
      id ? "编辑题目" : "添加题目",
      `<div class="pair">${select("题型", "type", typeOptions(type))}${select("难度", "difficulty", options(levels, q.difficulty || "MEDIUM"))}</div>` +
        area("题干", "stem", q.stem, "required") +
        area(
          "选项（每行一个，自动编号 A、B…）",
          "options",
          JSON.parse(q.options || "[]")
            .map((o) => o.text)
            .join("\n"),
        ) +
        area("参考答案", "answer", q.answer, "required") +
        area("解析", "analysis", q.analysis) +
        `<fieldset><legend>关联知识点</legend>${detail.knowledge.map((k) => `<label><input type="checkbox" name="knowledge" value="${k.knowledge_id}" ${ids(q.knowledge).includes(k.knowledge_id) ? "checked" : ""}>${e(k.name)}</label>`).join("") || "本课程暂无知识点"}</fieldset>`,
      async (v) => {
        await api(route() + "/questions/" + id, [
          {
            ...v,
            type: +v.type,
            options: v.options
              .split("\n")
              .filter((s) => s.trim())
              .map((text, i) => ({ key: String.fromCharCode(65 + i), text })),
            knowledge: checked("knowledge"),
          },
        ]);
        type = +v.type;
      },
    );
    fields.type.onchange = () =>
      (fields.options.parentElement.hidden = !detail.types
        .find((t) => t.type_id === +fields.type.value)
        .type_code.endsWith("_CHOICE"));
    fields.type.onchange();
  }

  function download(rows) {
    const items = rows.map((q) => ({
      code: detail.types.find((t) => t.type_id === q.type_id).type_code,
      stem: q.stem,
      answer: q.answer,
      analysis: q.analysis,
      difficulty: q.difficulty,
      options: JSON.parse(q.options || "[]"),
      knowledge: ids(q.knowledge),
    }));
    const a = document.createElement("a");
    a.href = URL.createObjectURL(
      new Blob([JSON.stringify(items, null, 2)], { type: "application/json" }),
    );
    a.download = "questions-" + course + ".json";
    a.click();
    setTimeout(() => URL.revokeObjectURL(a.href), 1000);
  }
  function importQuestions() {
    modal(
      "导入题目",
      field(
        "选择 JSON 文件",
        "file",
        "",
        'type="file" accept=".json" required',
      ) +
        "<small>可使用本课程导出的 JSON 文件。题型须先创建，知识点填写本课程的 ID。导入会新增题目。</small>" +
        area(
          "格式示例",
          "example",
          JSON.stringify(
            [
              {
                code: "SHORT_ANSWER",
                stem: "题干",
                options: [],
                answer: "参考答案",
                analysis: "解析",
                difficulty: "MEDIUM",
                knowledge: [],
              },
            ],
            null,
            2,
          ),
          'readonly rows="8"',
        ),
      async (v) => {
        if (v.file.size > 5 * 1024 * 1024) throw Error("文件不能超过 5 MB");
        const rows = JSON.parse(await v.file.text());
        if (!Array.isArray(rows) || !rows.length) throw Error("文件应为题目数组");
        const batch = rows.map((row, i) => {
          const t = detail.types.find((t) => t.type_code === row?.code);
          if (!t || !Object.hasOwn(levels, row.difficulty))
            throw Error("第 " + (i + 1) + " 题的题型或难度无效");
          return { ...row, type: t.type_id, knowledge: row.knowledge ?? [] };
        });
        await api(route() + "/questions/0", batch);
        type = batch[0].type;
      },
      "确认导入",
    );
  }
  async function act(action, id) {
    switch (action) {
      case "close":
        return dialog.close();
      case "bold":
      case "italic":
      case "underline":
      case "insertUnorderedList":
        $("#intro").focus();
        document.execCommand("styleWithCSS", false, false);
        document.execCommand(action);
        return updateFormats();
      case "reset":
        filters = "";
        break;
      case "editCourse":
        return editCourse(id);
      case "detail":
        return showCourse(id);
      case "delCourse":
        if (!confirm("确定删除该课程及关联班级关系、空题型？此操作不可恢复。"))
          return;
        await api("/course/" + id, {}, "DELETE");
        break;
      case "publish":
        return publish();
      case "work":
        work = id;
        return showWork();
      case "back":
        work = 0;
        break;
      case "grade":
        return grade(id);
      case "remind":
        if (!confirm("给所有未交学生发送站内催交提醒？")) return;
        Edu.toast(
          "已发送 " +
            (await api("/homework/" + work + "/remind", {})) +
            " 条提醒",
          true,
        );
        break;
      case "page":
        page = id;
        results();
        return $("#qb-results").scrollIntoView({block:"nearest"});
      case "unpick":
        picks.clear();
        return results();
      case "clearFilter":
        $("#qb-key").value = $("#qb-filter").value = "";
        return resetResults();
      case "manageTypes":
        return manageTypes();
      case "newType":
        return addTypes();
      case "rename":
        return renameType(id);
      case "delType": {
        const selected = checked("typeChoice");
        const names = detail.types.filter(t => selected.includes(t.type_id)).map(t => t.type_name);
        if (!names.length || !confirm("确定删除 " + names.length + " 个空题型？\n" + names.join("、"))) return;
        await api(route() + "/types/remove", selected);
        dialog.close();
        break;
      }
      case "question":
        return question(id);
      case "import":
        return importQuestions();
      case "export": {
        const rows = matching().filter(q => !picks.size || picks.has(q.question_id));
        if (!rows.length) throw Error("没有可导出的题目");
        return download(rows);
      }
      case "difficulty":
      case "remove": {
        const selected = [...picks],
          del = action === "remove";
        if (!selected.length) throw Error("请先勾选题目");
        if (del && !confirm("确定删除所选 " + selected.length + " 道题？")) return;
        await api(route() + "/batch?delete=" + del, {
          ids: selected,
          difficulty: $("#level").value,
        });
        break;
      }
    }
    await load();
  }
  document.addEventListener("click", async (ev) => {
    const b = ev.target.closest("[data-act]");
    if (!b || busy) return;
    busy = true;
    try {
      await act(b.dataset.act, +b.dataset.id);
    } catch (err) {
      error(err);
    } finally {
      busy = false;
    }
  });
  root.onsubmit = (ev) => {
    ev.preventDefault();
    if (busy) return;
    filters = "?" + new URLSearchParams(new FormData(ev.target));
    load().catch(error);
  };
  return load();
}
