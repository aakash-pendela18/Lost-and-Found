const results = document.querySelector('#results');
const place = document.querySelector('#place');
const more = document.querySelector('#more');
const hint = document.querySelector('#hint');
const detail = document.querySelector('#detail');
const filters = document.querySelectorAll('[data-filter]');

let items = [];
let filter = 'All';
let expanded = false;
let ready = false;

function card(item) {
  const node = document.querySelector('#item-card').content.firstElementChild.cloneNode(true);
  const image = node.querySelector('.photo');
  image.classList.add(item.image);
  image.querySelector('use').setAttribute('href', 'assets/items.svg#lf-' + item.image);
  const tag = image.querySelector('.tag');
  tag.textContent = item.kind;
  tag.classList.add(item.kind.toLowerCase());
  node.querySelector('b').textContent = item.title;
  const date = new Date(item.date + 'T12:00:00').toLocaleDateString('en-GB', {day:'numeric', month:'short'});
  node.querySelector('.meta span').textContent = item.location + ' · ' + date;
  node.addEventListener('click', () => showDetail(item));
  return node;
}

function showDetail(item) {
  if (!item) return;
  const content = card(item);
  const title = document.createElement('h2');
  title.id = 'detail-title';
  title.textContent = item.title;
  const description = document.createElement('p');
  description.textContent = item.description;
  const note = document.createElement('p');
  note.className = 'sub';
  note.textContent = 'Sample report · VIT-AP University';
  document.querySelector('#detail-body').replaceChildren(content.querySelector('.photo'),
    title, content.querySelector('.meta'), description, note);
  detail.showModal();
}

function render() {
  filters.forEach(btn => btn.setAttribute('aria-pressed', String(btn.dataset.filter === filter)));
  if (!ready) return;
  const matches = items.filter(item => (filter === 'All' || item.kind === filter)
      && (!place.value || item.location === place.value));
  results.replaceChildren(...matches.slice(0, expanded ? matches.length : 3).map(card));
  if (!matches.length) {
    results.textContent = 'No matching reports here. Try another location or report type.';
  }
  more.hidden = matches.length <= 3;
  more.firstChild.textContent = expanded ? 'Show fewer reports ' : 'Show all reports ';
  more.setAttribute('aria-expanded', String(expanded));
}

function choose(kind, guidance) {
  filter = kind;
  expanded = false;
  hint.hidden = !guidance;
  hint.textContent = guidance || '';
  render();
}

filters.forEach(btn => btn.addEventListener('click', () => choose(btn.dataset.filter)));
place.addEventListener('change', () => choose(filter));
more.addEventListener('click', () => { expanded = !expanded; render(); });
document.querySelectorAll('[data-show]').forEach(link => link.addEventListener('click', () => {
  place.value = '';
  const kind = link.dataset.show;
  choose(kind, kind === 'Found' ? 'Check these found items for your missing belonging.'
    : 'See if someone has already reported the item you found.');
}));
document.querySelectorAll('[data-item]').forEach(btn => {
  btn.disabled = true;
  btn.addEventListener('click', () => showDetail(items.find(item => item.id === Number(btn.dataset.item))));
});
document.querySelector('.close').addEventListener('click', () => detail.close());
detail.addEventListener('click', event => { if (event.target === detail) detail.close(); });

async function loadBoard() {
  try {
    const response = await fetch('api/items');
    if (!response.ok) throw new Error();
    items = await response.json();
    const locations = [...new Set(items.map(item => item.location))].sort();
    place.length = 1;
    for (const location of locations) place.add(new Option(location, location));
    document.querySelectorAll('[data-item]').forEach(btn => { btn.disabled = false; });
    ready = true;
    render();
  } catch {
    const retry = document.createElement('button');
    retry.className = 'back';
    retry.textContent = 'Reload board';
    retry.onclick = loadBoard;
    results.replaceChildren('The campus board is unavailable. Check the Tomcat and MySQL setup. ', retry);
  }
}
loadBoard();
