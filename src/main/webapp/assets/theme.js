const page = document.documentElement;
try {
  page.dataset.theme = localStorage.getItem('vitap-theme') || 'light';
} catch {
  page.dataset.theme = 'light';
}

document.addEventListener('DOMContentLoaded', () => {
  const toggle = document.querySelector('.theme');
  function update() {
    const isDark = page.dataset.theme === 'dark';
    toggle.setAttribute('aria-label', isDark ? 'Use light mode' : 'Use dark mode');
    toggle.querySelector('use').setAttribute('href', 'assets/icons.svg#' + (isDark ? 'sun' : 'moon'));
  }
  toggle.addEventListener('click', () => {
    page.dataset.theme = page.dataset.theme === 'dark' ? 'light' : 'dark';
    try { localStorage.setItem('vitap-theme', page.dataset.theme); } catch { /* Private browsing */ }
    update();
  });
  update();
});
