async function start() {
  const status = document.querySelector('#status');
  const params = new URLSearchParams(location.search);
  if (params.has('error')) status.textContent = 'Sign-in failed. Check your credentials.';
  if (params.has('logout')) status.textContent = 'Signed out.';
  const response = await fetch('/api/csrf', {cache: 'no-store'});
  if (!response.ok) throw Error('Session initialization failed.');
  const csrf = await response.json();
  document.querySelectorAll('form').forEach(form => {
    const token = document.createElement('input');
    token.type = 'hidden'; token.name = csrf.parameterName; token.value = csrf.token;
    form.append(token);
    if (form.id) form.addEventListener('submit', async event => {
      event.preventDefault();
      const button = form.querySelector('button');
      button.disabled = true;
      try {
        const result = await fetch(form.action, {method: 'POST', body: new URLSearchParams(new FormData(form)), redirect: 'manual'});
        if (result.type === 'opaqueredirect') { location.assign('/'); return; }
        const payload = await result.json();
        status.textContent = payload.message || 'Request failed.';
        if (result.ok && form.id === 'signup') form.reset();
      } catch { status.textContent = 'Request failed. Refresh and try again.'; }
      finally { button.disabled = false; }
    });
  });
  const profile = document.querySelector('#profile');
  if (profile) {
    const result = await fetch('/api/profile', {cache: 'no-store', redirect: 'manual'});
    if (result.type === 'opaqueredirect') { location.assign('/'); return; }
    if (!result.ok) throw Error('Could not load profile.');
    const data = await result.json();
    document.querySelector('#username').textContent = data.username;
    for (const field of ['firstName', 'lastName', 'email', 'phone']) profile.elements[field].value = data[field];
  }
  document.querySelectorAll('button').forEach(button => button.disabled = false);
}
start().catch(error => { document.querySelector('#status').textContent = error.message; });
