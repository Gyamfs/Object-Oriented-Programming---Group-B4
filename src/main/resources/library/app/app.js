let data, page = 'dashboard';
const $ = id => document.getElementById(id);
const esc = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const call = (method, ...args) => JSON.parse(window.library[method](...args));
const refresh = () => { data = JSON.parse(window.library.snapshot()); render(); };
const act = (method, ...args) => {
  const result = call(method, ...args);
  toast(result.message, !result.ok);
  if (result.ok) refresh();
};
function toast(message, error = false) {
  const box = $('toast'); box.textContent = message;
  box.classList.toggle('error', error); box.classList.add('show');
  clearTimeout(toast.timer); toast.timer = setTimeout(() => box.classList.remove('show'), 2700);
}
function initLibraryApp() {
  $('today').textContent = new Intl.DateTimeFormat(undefined, {weekday:'short', month:'short', day:'numeric'}).format(new Date());
  refresh();
}
function go(next) { page = next; render(); }
document.addEventListener('click', event => {
  const nav = event.target.closest('[data-page]');
  if (nav) { go(nav.dataset.page); return; }
  const button = event.target.closest('[data-action]');
  if (!button) return;
  const value = id => $(id).value;
  const actions = {
    'show-books': () => go('books'),
    'add-book': () => act('addBook', value('book-type'), value('book-id'), value('book-title'), value('book-author'), value('book-detail')),
    'remove-book': () => act('removeBook', button.dataset.id),
    'search-books': () => showSearch(value('book-search')),
    'clear-search': () => { $('book-search').value = ''; showSearch(''); },
    'add-member': () => act('addMember', value('member-id'), value('member-name'), value('member-limit')),
    'borrow': () => act('borrowBook', value('borrow-member'), value('borrow-book')),
    'return': () => act('returnLoan', button.dataset.index),
    'add-seat': () => act('addSeat', value('seat-id'), value('seat-location'), value('seat-type')),
    'hold-book': () => act('reserveBook', value('hold-member'), value('hold-book')),
    'reserve-seat': () => act('reserveSeat', value('seat-member'), value('seat-choice'), value('seat-start'), value('seat-end')),
    'cancel-reservation': () => act('cancelReservation', button.dataset.id)
  };
  actions[button.dataset.action]?.();
});
document.addEventListener('keydown', event => {
  if (event.key === 'Enter' && event.target.id === 'book-search') showSearch(event.target.value);
});

const titles = {
  dashboard:['Overview','Good day. Here’s your library.'],
  books:['Catalogue','Books, ready to be discovered.'],
  members:['Members','The people who make this library yours.'],
  loans:['Circulation','Check-outs and returns, in one place.'],
  reservations:['Reservations','Make room for the next good idea.']
};
function render() {
  const [crumb, title] = titles[page];
  $('crumb').textContent = crumb.toUpperCase(); $('page-title').textContent = title;
  document.querySelectorAll('.nav-item').forEach(item => item.classList.toggle('active', item.dataset.page === page));
  $('content').innerHTML = ({dashboard, books, members, loans, reservations}[page])();
}
const cover = i => `<span class="book-cover ${['','gold','rose','blue'][i%4]}">Aa</span>`;
const empty = message => `<div class="empty">${message}</div>`;
const panel = (title, body, cls='') => `<div class="panel ${cls}"><div class="panel-head"><h2>${title}</h2></div>${body}</div>`;
const field = (label, id, placeholder, type='text', value='') => `<div class="field"><label>${label}</label><input class="input" id="${id}" type="${type}" placeholder="${placeholder}" value="${value}"></div>`;
const choice = (label, id, placeholder, items) => `<div class="field"><label>${label}</label><select id="${id}"><option value="">${placeholder}</option>${items.map(x=>`<option value="${esc(x.id)}">${esc(x.label)}</option>`).join('')}</select></div>`;
const button = (text, action, cls='btn-primary', attrs='') => `<button class="btn ${cls}" data-action="${action}" ${attrs}>${text}</button>`;
const welcome = (eyebrow, text, action='') => `<div class="welcome-row"><div><div class="eyebrow">${eyebrow}</div><p>${text}</p></div>${action}</div>`;
const bookType = b => b.type === 'ReserveItem' ? 'Course reserve' : b.type;
const loanDays = b => b.type === 'Textbook' ? 14 : b.type === 'Journal' ? 7 : 1;
const table = (heads, rows) => rows.length
  ? `<div class="table-wrap"><table class="data-table"><thead><tr>${heads.map(h=>`<th>${h}</th>`).join('')}</tr></thead><tbody>${rows.join('')}</tbody></table></div>`
  : empty('Nothing to show yet.');

function dashboard() {
  const metrics = [
    ['Catalogue titles', data.books.length, 'Books in your collection', '▤'],
    ['Members', data.members.length, 'Readers in your community', '♙'],
    ['Currently borrowed', data.loans.length, 'Books away from shelves', '↗'],
    ['Reservations', data.reservations.length, 'Active holds and seat bookings', '◷']
  ].map(([name, n, note, icon]) => `<div class="metric-card"><div class="metric-top">${name}<span class="metric-icon">${icon}</span></div><div class="metric-value">${n}</div><div class="metric-note">${note}</div></div>`).join('');
  const recent = data.loans.slice(-5).reverse().map(l=>`<tr><td class="primary-cell">${esc(l.text)}</td><td>—</td><td><span class="badge out">On loan</span></td></tr>`);
  const shelf = data.books.slice(0,5).map((b,i)=>`<div class="book-row">${cover(i)}<div class="book-row-copy"><b>${esc(b.title)}</b><small>${esc(b.author)}</small></div><span class="badge ${b.available?'available':'out'}">${b.available?'Available':'On loan'}</span></div>`).join('');
  return `${welcome('YOUR LIBRARY AT A GLANCE','Here’s what’s happening across your shelves today.',button('＋ Add a book','show-books'))}<div class="metrics">${metrics}</div><div class="dashboard-grid">${panel('Recently checked out',table(['Book &amp; reader','Due date','Status'],recent)||empty('No check-outs yet.'))}${panel('At the shelves',shelf||empty('Your catalogue is ready for its first title.'))}</div>`;
}

function books() {
  const form = `<div class="form-grid">${field('Book ID','book-id','e.g. B006')}${field('Title','book-title','Book title')}${field('Author','book-author','Author name')}<div class="field"><label>Book type</label><select id="book-type"><option>Textbook</option><option>Journal</option><option>Course reserve</option></select></div>${field('Volume or course code','book-detail','Only for journals / reserves')}${button('Add book','add-book')}</div>`;
  const search = `<div class="toolbar"><div class="search-box"><span class="search-mark">⌕</span><input class="input" id="book-search" placeholder="Search by title or author"></div>${button('Search','search-books','btn-light')}${button('Show all','clear-search','btn-light')}</div><div id="books-table">${bookRows(data.books)}</div>`;
  return `${welcome('COLLECTION MANAGEMENT','Add titles and find the right book quickly.')} ${panel('Add to the catalogue',form,'form-panel')}${panel(`All books <span class="subtle">(${data.books.length})</span>`,search,'table-panel')}`;
}
function bookRows(rows) {
  return table(['Title','Book ID','Type','Loan period','Availability',''],rows.map((b,i)=>`<tr><td><div class="book-cell">${cover(i)}<span><span class="primary-cell">${esc(b.title)}</span><br><span class="subtle">${esc(b.author)}</span></span></div></td><td>${esc(b.id)}</td><td>${bookType(b)}</td><td>${loanDays(b)} days</td><td><span class="badge ${b.available?'available':'out'}">${b.available?'Available':'On loan'}</span></td><td>${b.available?button('Remove','remove-book','btn-danger btn-small',`data-id="${esc(b.id)}"`):''}</td></tr>`));
}
function showSearch(query) { $('books-table').innerHTML = bookRows(JSON.parse(window.library.searchBooks(query))); }

function members() {
  const form = `<div class="form-grid three">${field('Member ID','member-id','e.g. M003')}${field('Full name','member-name','Member name')}${field('Borrow limit','member-limit','3','number','3')}${button('Register member','add-member')}</div>`;
  const rows = data.members.map(m=>`<tr><td class="primary-cell">${esc(m.name)}</td><td>${esc(m.id)}</td><td>${data.loans.filter(l=>l.memberId===m.id).length}</td><td>${esc(m.limit)}</td></tr>`);
  return `${welcome('MEMBER DIRECTORY','Register readers and view their borrowing limits.')} ${panel('Register a member',form,'form-panel')}${panel(`Members <span class="subtle">(${data.members.length})</span>`,table(['Name','Member ID','Active loans','Borrow limit'],rows),'table-panel')}`;
}

function loans() {
  const form = `<div class="form-grid three">${choice('Member','borrow-member','Select a member',data.members.map(m=>({id:m.id,label:`${m.name} · ${m.id}`})))}${choice('Available book','borrow-book','Select a book',data.books.filter(b=>b.available).map(b=>({id:b.id,label:`${b.title} · ${b.id}`})))}${button('Check out','borrow')}</div>`;
  const rows = data.loans.map(l=>`<tr><td class="primary-cell">${esc(l.text)}</td><td>${esc(l.bookId)}</td><td>${button('Record return','return','btn-light btn-small',`data-index="${l.index}"`)}</td></tr>`);
  return `${welcome('LOAN DESK','Check books out and record their return.')} ${panel('Check out a book',form,'form-panel')}${panel(`Active loans <span class="subtle">(${data.loans.length})</span>`,table(['Member &amp; book','Book ID',''],rows),'table-panel')}`;
}

function reservations() {
  const people = data.members.map(m=>({id:m.id,label:m.name}));
  const holds = `<div class="field"><label>Member</label><select id="hold-member"><option value="">Select a member</option>${people.map(m=>`<option value="${esc(m.id)}">${esc(m.label)}</option>`).join('')}</select></div>${choice('Book on loan','hold-book','Select a checked-out book',data.books.filter(b=>!b.available).map(b=>({id:b.id,label:`${b.title} · ${b.id}`})))}${button('Place hold','hold-book')}`;
  const seat = `<div class="form-grid three">${field('Seat ID','seat-id','S01')}${field('Location','seat-location','Quiet floor')}${field('Seat type','seat-type','Single desk')}${button('Add seat','add-seat','btn-light')}</div><hr>${choice('Member','seat-member','Select a member',people)}${choice('Seat','seat-choice','Select a seat',data.seats.map(s=>({id:s.id,label:s.text})))}${field('Starts','seat-start','','datetime-local')}${field('Ends','seat-end','','datetime-local')}${button('Reserve seat','reserve-seat')}`;
  const rows = data.reservations.map(r=>`<tr><td class="primary-cell">${esc(r.text)}</td><td><span class="tag">${r.type==='BOOK'?'BOOK HOLD':'SEAT'}</span></td><td>${button('Cancel','cancel-reservation','btn-danger btn-small',`data-id="${esc(r.id)}"`)}</td></tr>`);
  return `${welcome('HOLDS &amp; STUDY SPACE','Place a book hold or reserve a study seat.')}<div class="reservation-grid">${panel('Place a book hold',holds,'form-panel')}${panel('Study seat',seat,'form-panel')}</div>${panel(`Active reservations <span class="subtle">(${data.reservations.length})</span>`,table(['Reservation','Kind',''],rows),'table-panel')}`;
}
window.initLibraryApp = initLibraryApp;
