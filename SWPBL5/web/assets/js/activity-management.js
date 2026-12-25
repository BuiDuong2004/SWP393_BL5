/* Progressive enhancement only. No network calls or authorization changes. */
(() => {
  'use strict';
  const norm = s => s.toLocaleLowerCase('vi').normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd').trim();
  document.querySelectorAll('[data-board]').forEach(board => {
    const rows = Array.from(board.querySelectorAll('[data-activity]'));
    const query = board.querySelector('[data-query]'), type = board.querySelector('[data-type]'), state = board.querySelector('[data-state]');
    const table = board.querySelector('[data-table]'), calendar = board.querySelector('[data-calendar]'), grid = board.querySelector('[data-calendar-grid]');
    const pager = board.querySelector('[data-pager]'), pageLabel = board.querySelector('[data-page]'), prev = board.querySelector('[data-prev]'), next = board.querySelector('[data-next]');
    let page = 1, view = 'table'; const size = 10;
    function drawCalendar(filtered) {
      grid.replaceChildren(); const [year, month] = board.dataset.month.split('-').map(Number);
      if (!Number.isInteger(year) || month < 1 || month > 12) return;
      const first = new Date(year,month-1,1), last = new Date(year,month,0).getDate(), offset = (first.getDay()+6)%7;
      const days = ['Thứ 2','Thứ 3','Thứ 4','Thứ 5','Thứ 6','Thứ 7','Chủ nhật'];
      days.forEach(day => { const label = document.createElement('div'); label.className='am-day-heading'; label.textContent=day; grid.append(label); });
      const grouped = new Map(); filtered.forEach(row => { const d = row.dataset.date; if(!grouped.has(d)) grouped.set(d,[]); grouped.get(d).push(row); });
      const current = new Date(); const today = `${current.getFullYear()}-${String(current.getMonth()+1).padStart(2,'0')}-${String(current.getDate()).padStart(2,'0')}`;
      for(let i=0;i<Math.ceil((offset+last)/7)*7;i++) {
        const day=i-offset+1, cell=document.createElement('div'); cell.className='am-day';
        if(day<1||day>last){cell.classList.add('blank');grid.append(cell);continue;}
        const key=`${year}-${String(month).padStart(2,'0')}-${String(day).padStart(2,'0')}`;
        if(key===today)cell.classList.add('today');const label=document.createElement('strong');label.textContent=day;cell.append(label);
        (grouped.get(key)||[]).forEach(row=>{const a=document.createElement('a');a.className='am-event '+row.dataset.state;a.href=row.querySelector('[data-detail]').href;a.textContent=row.dataset.start+' · '+row.querySelector('[data-name]').textContent;cell.append(a);});grid.append(cell);
      }
    }
    function refresh() {
      const term=norm(query.value);const filtered=rows.filter(r=>norm(r.querySelector('[data-name]').textContent).includes(term)&&(!type.value||r.dataset.type===type.value)&&(!state.value||r.dataset.state===state.value));
      const set=new Set(filtered);const pages=Math.max(1,Math.ceil(filtered.length/size));page=Math.min(page,pages);rows.forEach(r=>{r.hidden=true;r.classList.toggle('am-filtered',!set.has(r));});filtered.slice((page-1)*size,page*size).forEach(r=>r.hidden=false);
      board.querySelector('[data-count]').textContent=filtered.length+' kết quả';board.querySelector('[data-empty]').hidden=filtered.length!==0;pager.hidden=pages<=1;pageLabel.textContent=`Trang ${page} / ${pages}`;prev.disabled=page===1;next.disabled=page===pages;
      table.hidden=view!=='table';calendar.hidden=view!=='calendar';if(view==='calendar')drawCalendar(filtered);
      board.querySelectorAll('[data-view]').forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.view===view)));
    }
    [query,type,state].forEach(el=>el.addEventListener(el===query?'input':'change',()=>{page=1;refresh();}));
    prev.addEventListener('click',()=>{page--;refresh();});next.addEventListener('click',()=>{page++;refresh();});
    board.querySelectorAll('[data-view]').forEach(b=>b.addEventListener('click',()=>{view=b.dataset.view;refresh();}));board.querySelector('[data-print]').addEventListener('click',()=>window.print());refresh();
  });
  document.querySelectorAll('[data-tabs]').forEach(nav=>{
    const main=nav.closest('main'), links=Array.from(nav.querySelectorAll('[data-tab]')), panels=Array.from(main.querySelectorAll('[data-panel]'));
    function show(explicit){const selected=explicit||links.find(a=>a.hash===location.hash)||(location.hash==='#am-add-activity'?links.find(a=>a.dataset.tab==='schedule'):null)||links.find(a=>a.dataset.tab===nav.dataset.default)||links[0];links.forEach(a=>{a.classList.toggle('active',a===selected);if(a===selected)a.setAttribute('aria-current','true');else a.removeAttribute('aria-current');});panels.forEach(p=>p.hidden=p.dataset.panel!==selected.dataset.tab);}
    links.forEach(a=>a.addEventListener('click',event=>{event.preventDefault();try{history.replaceState(null,'',a.hash);}catch(e){/* Tab state remains usable without history. */}show(a);}));function openRequestedForm(){if(location.hash==='#am-add-activity'){const d=document.getElementById('am-add-activity');if(d){d.open=true;d.scrollIntoView({block:'start'});}}}window.addEventListener('hashchange',()=>{show();openRequestedForm();});show();openRequestedForm();
  });
  document.querySelectorAll('[data-open]').forEach(b=>b.addEventListener('click',()=>{const d=document.getElementById(b.dataset.open);if(d){d.open=true;d.scrollIntoView({block:'start',behavior:'smooth'});}}));
})();
