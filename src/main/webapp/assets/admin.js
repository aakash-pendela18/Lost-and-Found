const login = document.querySelector('#login');
const submit = document.querySelector('#submit');
const password = document.querySelector('#password');
const reveal = document.querySelector('#reveal');
const statusText = document.querySelector('#status');
const retry = document.querySelector('#retry');
const logout = document.querySelector('#logout');
let csrf;

function message(text = '', reload = false) {
  statusText.hidden = !text;
  statusText.textContent = text;
  retry.hidden = !reload;
}
function displaySession(data) {
  csrf = data.csrf;
  document.querySelector('#account').textContent = data.email;
  document.querySelector('#signed-in').hidden = !data.email;
  document.querySelector('#signed-out').hidden = Boolean(data.email);
  submit.disabled = !csrf;
  message();
}
async function loadSession() {
  try {
    const response = await fetch('api/admin', { cache: 'no-store' });
    if (!response.ok) throw new Error();
    displaySession(await response.json());
  } catch {
    message('Cannot reach the login service. Check that Tomcat is running.', true);
  }
}
function showPassword(visible) {
  password.type = visible ? 'text' : 'password';
  reveal.setAttribute('aria-label', visible ? 'Hide password' : 'Show password');
  reveal.querySelector('use').setAttribute('href', 'assets/icons.svg#' + (visible ? 'hide' : 'eye'));
}
async function post(data) {
  message();
  submit.disabled = logout.disabled = true;
  try {
    const response = await fetch('api/admin', {
      method: 'POST', headers: { 'X-CSRF-Token': csrf }, body: data
    });
    if (response.status === 204) {
      displaySession({});
      await loadSession();
    } else if (response.ok) {
      displaySession(await response.json());
    } else if (response.status === 403) {
      displaySession({});
      await loadSession();
      message('Your session expired. Please sign in again.', !csrf);
    } else if (response.status === 429) {
      message('Too many attempts. Try again in one minute.');
    } else if ([400, 401].includes(response.status)) {
      message('Incorrect university email or password.');
      password.focus();
    } else {
      message('Sign-in is unavailable. Check the MySQL connection.');
    }
  } catch {
    message('Connection interrupted. Please try again.', true);
  } finally {
    password.value = '';
    showPassword(false);
    submit.disabled = !csrf;
    logout.disabled = false;
  }
}
login.addEventListener('submit', event => {
  event.preventDefault();
  if (csrf) post(new URLSearchParams(new FormData(login)));
});
logout.addEventListener('click', () => post(new URLSearchParams({action: 'logout'})));
reveal.addEventListener('click', () => showPassword(password.type === 'password'));
retry.addEventListener('click', loadSession);
window.addEventListener('pageshow', loadSession);
