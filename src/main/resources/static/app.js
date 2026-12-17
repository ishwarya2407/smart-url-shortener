const form = document.getElementById('shorten-form');
const input = document.getElementById('url-input');
const button = document.getElementById('shorten-button');
const result = document.getElementById('result');
const message = document.getElementById('message');
const links = document.getElementById('links');

function showMessage(text, isError=false) {
  message.textContent = text;
  message.style.color = isError ? '#c0392b' : '#16834b';
}

async function loadLinks() {
  links.innerHTML = '<div class="empty">Loading…</div>';
  try {
    const response = await fetch('/api/urls');
    if (!response.ok) throw new Error('Could not load links');
    const data = await response.json();
    if (!data.length) {
      links.innerHTML = '<div class="empty">No links yet. Create your first short link above.</div>';
      return;
    }
    links.innerHTML = data.map(item => `
      <article class="link-card">
        <div>
          <a class="short" href="${escapeHtml(item.shortUrl)}" target="_blank" rel="noopener">${escapeHtml(item.shortUrl)}</a>
          <div class="original">${escapeHtml(item.originalUrl)}</div>
          <div class="meta">${item.clickCount} clicks · Created ${new Date(item.createdAt).toLocaleString()}</div>
        </div>
        <div class="card-actions">
          <button type="button" onclick="copyLink('${escapeJs(item.shortUrl)}')">Copy</button>
          <button class="analytics" type="button" onclick="showAnalytics('${escapeJs(item.shortCode)}')">Analytics</button>
        </div>
      </article>`).join('');
  } catch (error) {
    links.innerHTML = '<div class="empty">Unable to load links. Check that the server and database are running.</div>';
  }
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  button.disabled = true;
  button.textContent = 'Creating…';
  result.classList.add('hidden');
  showMessage('');
  try {
    const response = await fetch('/api/urls', {
      method: 'POST',
      headers: {'Content-Type':'application/json'},
      body: JSON.stringify({originalUrl: input.value.trim()})
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || 'Could not create short link');
    result.innerHTML = `<strong>YOUR SHORT LINK</strong><a href="${escapeHtml(data.shortUrl)}" target="_blank" rel="noopener">${escapeHtml(data.shortUrl)}</a><br><button type="button" id="copy-result">Copy link</button>`;
    result.classList.remove('hidden');
    document.getElementById('copy-result').addEventListener('click', () => copyLink(data.shortUrl));
    input.value = '';
    showMessage('Your short link is ready.');
    await loadLinks();
  } catch (error) {
    showMessage(error.message, true);
  } finally {
    button.disabled = false;
    button.textContent = 'Shorten URL';
  }
});

async function copyLink(value) {
  try { await navigator.clipboard.writeText(value); showMessage('Link copied.'); }
  catch { showMessage('Copy is unavailable in this browser. Select and copy the link manually.', true); }
}

async function showAnalytics(code) {
  try {
    const response = await fetch(`/api/urls/${encodeURIComponent(code)}/analytics`);
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || 'Analytics unavailable');
    const rows = data.recentClicks.map(click =>
      `<li>${new Date(click.clickedAt).toLocaleString()} · ${escapeHtml(click.userAgent || 'Unknown browser')} · ${escapeHtml(click.ipAddress || 'Unknown IP')}</li>`
    ).join('');
    alert(`Total clicks: ${data.totalClicks}\n\nRecent clicks:\n${data.recentClicks.length ? data.recentClicks.map(c => new Date(c.clickedAt).toLocaleString()).join('\n') : 'No clicks yet'}`);
  } catch (error) { showMessage(error.message, true); }
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, ch => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
}
function escapeJs(value) { return String(value).replace(/\\/g,'\\\\').replace(/'/g,"\\'"); }

document.getElementById('refresh-button').addEventListener('click', loadLinks);
loadLinks();
