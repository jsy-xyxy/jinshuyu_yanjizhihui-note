// Author: jinshuyu_
/* ============================================================
   研记智汇 —— 公共请求与交互封装
   - 统一调用后端 /api 接口，数据全部来自服务端，无写死假数据
   - 未登录（401）自动跳转登录页
   - 统一 toast 成功/失败反馈、确认弹窗、全局 loading
   ============================================================ */

const Api = {
  /** 通用请求：method/url/body，返回 Promise<data>；失败抛 Error(msg) */
  async request(method, url, body) {
    const opt = { method: method, headers: {}, credentials: 'same-origin' };
    if (body !== undefined) {
      opt.headers['Content-Type'] = 'application/json;charset=UTF-8';
      opt.body = JSON.stringify(body);
    }
    let resp;
    try {
      resp = await fetch(url, opt);
    } catch (e) {
      throw new Error('无法连接服务器，请检查后端是否已启动');
    }
    if (resp.status === 401) {
      location.href = '/login.html';
      throw new Error('未登录');
    }
    let json;
    try {
      json = await resp.json();
    } catch (e) {
      throw new Error('服务器返回格式异常');
    }
    if (json.code === 401) {
      location.href = '/login.html';
      throw new Error('未登录');
    }
    if (json.code !== 200) {
      throw new Error(json.msg || '操作失败');
    }
    return json.data;
  },

  get(url)    { return this.request('GET', url); },
  post(url, b) { return this.request('POST', url, b === undefined ? {} : b); },

  /* ---------- 业务接口快捷方法 ---------- */
  login(username, password) { return this.post('/api/auth/login', { username, password }); },
  logout()                  { return this.post('/api/auth/logout'); },

  subjectList()    { return this.get('/api/business/subject/list'); },
  subjectNoteCounts() { return this.get('/api/business/subject/noteCounts'); },
  subjectAdd(o)    { return this.post('/api/business/subject/add', o); },
  subjectUpdate(o) { return this.post('/api/business/subject/update', o); },
  subjectDelete(id, force){ return this.post('/api/business/subject/delete?id=' + id + (force ? '&force=true' : '')); },

  tagList()        { return this.get('/api/business/tag/list'); },
  tagAdd(o)        { return this.post('/api/business/tag/add', o); },
  tagUpdate(o)     { return this.post('/api/business/tag/update', o); },
  tagDelete(id)    { return this.post('/api/business/tag/delete?id=' + id); },

  noteList(params) {
    const q = new URLSearchParams();
    if (params.subjectId) q.set('subjectId', params.subjectId);
    if (params.tagId) q.set('tagId', params.tagId);
    if (params.keyword) q.set('keyword', params.keyword);
    if (params.starred) q.set('starred', params.starred);
    if (params.mastery) q.set('mastery', params.mastery);
    return this.get('/api/business/note/list?' + q.toString());
  },
  noteDetail(id)   { return this.get('/api/business/note/detail?id=' + id); },
  noteAdd(o)       { return this.post('/api/business/note/add', o); },
  /** 外部知识点批量导入：notes 为笔记数组，skipDuplicate 为是否跳过原文重复项 */
  noteImport(notes, skipDuplicate) {
    return this.post('/api/business/note/import?skipDuplicate=' + (skipDuplicate === false ? 'false' : 'true'), notes);
  },
  noteUpdate(o)    { return this.post('/api/business/note/update', o); },
  noteUpdateAll(o) { return this.post('/api/business/note/updateAll', o); },
  noteDelete(id)   { return this.post('/api/business/note/delete?id=' + id); },
  noteSearch(keyword, excludeId) {
    const q = new URLSearchParams();
    if (keyword) q.set('keyword', keyword);
    q.set('excludeId', excludeId);
    return this.get('/api/business/note/searchForConfuse?' + q.toString());
  },

  aiAnalyze(id)    { return this.post('/api/business/note/ai/analyze?id=' + id); },
  aiMistakeTip(id) { return this.post('/api/business/note/ai/mistakeTip?id=' + id); },
  aiConfuseHint(id){ return this.post('/api/business/note/ai/confuseHint?id=' + id); },
  aiQuiz(id)       { return this.post('/api/business/note/ai/quiz?id=' + id); },
  aiOutline(id)    { return this.post('/api/business/note/ai/outline?id=' + id); },

  /* 回收站：软删除的恢复与彻底删除 */
  noteTrash()      { return this.get('/api/business/note/trash'); },
  noteRestore(id)  { return this.post('/api/business/note/restore?id=' + id); },
  notePurge(id)    { return this.post('/api/business/note/purge?id=' + id); },

  /* 用户批注：自己的理解/口诀/记忆技巧 */
  noteAnnotation(id, annotation) { return this.post('/api/business/note/annotation', { id, annotation }); },

  /* 复习闭环：由 AI 优先级驱动的排期 */
  dueNotes()       { return this.get('/api/business/note/review/due'); },
  /** 拍照/粘贴 OCR：image 为 dataURL，返回识别文本 */
  noteOcr(image)   { return this.post('/api/business/note/ocr', { image }); },
  /** 星标切换 */
  noteStar(id, starred) { return this.post('/api/business/note/star?id=' + id + '&starred=' + starred); },
  /** 学习统计总览 */
  statsOverview()  { return this.get('/api/business/note/stats/overview'); },
  noteMarkReviewed(id, mastery) {
    const q = new URLSearchParams();
    q.set('id', id);
    if (mastery) q.set('mastery', mastery);
    return this.post('/api/business/note/review/mark?' + q.toString());
  },
  noteReviewPlan(id, steps) {
    const q = new URLSearchParams();
    q.set('id', id);
    if (steps) q.set('steps', steps);
    return this.get('/api/business/note/review/plan?' + q.toString());
  },

  relationList(noteId) { return this.get('/api/business/relation/list?noteId=' + noteId); },
  relationBind(a, b)   { return this.post('/api/business/relation/bind?noteIdA=' + a + '&noteIdB=' + b); },
  relationUnbind(a, b) { return this.post('/api/business/relation/unbind?noteIdA=' + a + '&noteIdB=' + b); },

  /* 系统：配置状态 / 连通性 / 备份恢复 */
  systemConfig()    { return this.get('/api/business/system/config'); },
  systemAiTest()    { return this.post('/api/business/system/ai-test'); },
  systemBackup()    { return this.get('/api/business/system/backup'); },
  systemRestore(p)  { return this.post('/api/business/system/restore', p); },
  systemDiagnosis(s){ return this.post('/api/business/system/diagnosis', s); }
};

/* ============================================================
   本地偏好设置（不写数据库，仅浏览器本地保存）
   - 每日目标 / 复习提醒开关：属于个人使用习惯，不入业务表
   ============================================================ */
const Prefs = {
  KEY: 'yanji_prefs',
  all() {
    try { return Object.assign({ dailyGoal: 5, remindEnabled: false, remindLastDay: '' },
      JSON.parse(localStorage.getItem(this.KEY) || '{}')); }
    catch (e) { return { dailyGoal: 5, remindEnabled: false, remindLastDay: '' }; }
  },
  set(patch) {
    const cur = this.all();
    Object.assign(cur, patch);
    localStorage.setItem(this.KEY, JSON.stringify(cur));
    return cur;
  },
  get(k) { return this.all()[k]; }
};

/* ============================================================
   到期复习桌面提醒
   - 需用户授权；未授权或浏览器不支持时静默降级，不影响任何功能
   - 每天最多提醒一次，避免打扰
   ============================================================ */
const Reminder = {
  async requestPermission() {
    if (!('Notification' in window)) return { ok: false, msg: '当前浏览器不支持桌面通知' };
    if (Notification.permission === 'granted') return { ok: true, msg: '通知权限已开启' };
    if (Notification.permission === 'denied') return { ok: false, msg: '通知被浏览器拦截，请在地址栏站点设置里允许' };
    const p = await Notification.requestPermission();
    return p === 'granted' ? { ok: true, msg: '通知权限已开启' } : { ok: false, msg: '未获得通知权限' };
  },
  async check() {
    if (!Prefs.get('remindEnabled')) return;
    if (!('Notification' in window) || Notification.permission !== 'granted') return;
    const today = new Date().toISOString().slice(0, 10);
    if (Prefs.get('remindLastDay') === today) return;
    try {
      const due = await Api.dueNotes();
      if (!due || !due.length) return;
      new Notification('研记智汇 · 今日待复习', {
        body: '有 ' + due.length + ' 条笔记到期，点开工作台开始背诵。'
      });
      Prefs.set({ remindLastDay: today });
    } catch (e) { /* 提醒失败不影响主流程 */ }
  }
};

/* ============================================================
   交互反馈组件
   ============================================================ */
const UI = {
  _ensureToastWrap() {
    let wrap = document.querySelector('.toast-wrap');
    if (!wrap) {
      wrap = document.createElement('div');
      wrap.className = 'toast-wrap';
      document.body.appendChild(wrap);
    }
    return wrap;
  },

  /** 成功/失败提示，type: 'success' | 'error'；错误提示停留更久便于阅读 */
  toast(msg, type) {
    type = type || 'success';
    const el = document.createElement('div');
    el.className = 'toast' + (type === 'error' ? ' error' : '');
    el.textContent = msg;
    this._ensureToastWrap().appendChild(el);
    setTimeout(() => { el.remove(); }, type === 'error' ? 6000 : 3200);
  },

  /** 信息弹窗：仅一个「知道了」按钮，用于必须被看到的提醒 */
  alert(title, message) {
    return new Promise(resolve => {
      const mask = document.createElement('div');
      mask.className = 'modal-mask show';
      mask.innerHTML =
        '<div class="modal">' +
        '<h3>' + escapeHtml(title) + '</h3>' +
        '<p>' + escapeHtml(message) + '</p>' +
        '<div class="actions">' +
          '<button class="btn btn-primary" data-ok>知道了</button>' +
        '</div></div>';
      document.body.appendChild(mask);
      const done = () => { mask.remove(); resolve(); };
      mask.querySelector('[data-ok]').onclick = done;
      mask.onclick = e => { if (e.target === mask) done(); };
    });
  },

  loading(show, text) {
    let mask = document.querySelector('.loading-mask');
    if (!mask) {
      mask = document.createElement('div');
      mask.className = 'loading-mask';
      mask.innerHTML = '<div class="loading-box"><span class="spinner"></span><span class="txt">处理中…</span></div>';
      document.body.appendChild(mask);
    }
    mask.querySelector('.txt').textContent = text || '处理中…';
    mask.classList.toggle('show', !!show);
  },

  /** 确认弹窗：返回 Promise<boolean> */
  confirm(title, message) {
    return new Promise(resolve => {
      let mask = document.createElement('div');
      mask.className = 'modal-mask';
      mask.innerHTML =
        '<div class="modal">' +
        '<h3>' + escapeHtml(title) + '</h3>' +
        '<p>' + escapeHtml(message) + '</p>' +
        '<div class="actions">' +
          '<button class="btn btn-secondary" data-no>取消</button>' +
          '<button class="btn btn-danger" data-yes>确认</button>' +
        '</div></div>';
      document.body.appendChild(mask);
      mask.classList.add('show');
      const done = v => { mask.remove(); resolve(v); };
      mask.querySelector('[data-no]').onclick = () => done(false);
      mask.querySelector('[data-yes]').onclick = () => done(true);
      mask.onclick = e => { if (e.target === mask) done(false); };
    });
  },

  /** 渲染顶部导航。active: note | subject | tag */
  renderTopbar(active, realName) {
    const name = realName || sessionStorage.getItem('realName') || '管理员';
    const icon = d => '<svg class="ic" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' + d + '</svg>';
    const items = [
      ['/index.html', 'note', '笔记工作台', '<path d="M4 5h16v14H4z"/><path d="M8 9h8M8 13h5"/>'],
      ['/import.html', 'import', '导入知识点', '<path d="M12 3v11M8 10l4 4 4-4"/><path d="M4 18v2h16v-2"/>'],
      ['/recite.html', 'recite', '背诵模式', '<path d="M5 4h11a3 3 0 0 1 3 3v13H8a3 3 0 0 1-3-3z"/><path d="M8 9h8M8 13h6"/>'],
      ['/stats.html', 'stats', '学习统计', '<path d="M4 20V10M10 20V4M16 20v-7M3 20h18"/>'],
      ['/subject-tag.html', 'subject-tag', '科目与标签', '<path d="M3 12V4h8l10 10-8 8z"/><circle cx="8" cy="8" r="1.4"/>'],
      ['/weak.html', 'weak', '薄弱错题', '<path d="M12 3l9 16H3z"/><path d="M12 9v5M12 17h.01"/>'],
      ['/trash.html', 'trash', '回收站', '<path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/>'],
      ['/backup.html', 'backup', '备份恢复', '<path d="M12 3v12M7 10l5 5 5-5M4 20h16"/>'],
      ['/settings.html', 'settings', '系统设置', '<path d="M4 7h10M18 7h2M4 17h2M10 17h10"/><circle cx="16" cy="7" r="2"/><circle cx="8" cy="17" r="2"/>']
    ];
    const side = document.createElement('aside');
    side.className = 'sidebar';
    side.innerHTML =
      '<div class="brand">研记智汇<small>考研考点智能摘抄整理系统</small></div>' +
      '<nav>' + items.map(it =>
        '<a href="' + it[0] + '" data-k="' + it[1] + '">' + icon(it[3]) + it[2] + '</a>'
      ).join('') + '</nav>' +
      '<div class="user"><span>' + escapeHtml(name) + '</span>' +
      '<button id="logoutBtn">退出登录</button></div>';
    document.body.classList.add('has-sidebar');
    document.body.insertBefore(side, document.body.firstChild);
    if (active) {
      const a = side.querySelector('a[data-k="' + active + '"]');
      if (a) a.classList.add('active');
    }
    side.querySelector('#logoutBtn').onclick = async () => {
      try { await Api.logout(); } catch (e) { /* 退出即使失败也清空本地状态 */ }
      sessionStorage.clear();
      location.href = '/login.html';
    };
  }
};

/** HTML 转义，防止原文中的尖括号破坏页面 */
function escapeHtml(s) {
  if (s === null || s === undefined) return '';
  return String(s).replace(/[&<>"']/g, c => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]));
}
