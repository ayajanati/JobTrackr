const byId = (id) => document.getElementById(id);
const labels = {
  APPLIED: 'En attente',
  OA: 'Test en ligne',
  INTERVIEW: 'Entretien',
  OFFER: 'Offre',
  REJECTED: 'Refus',
};
const form = byId('applicationForm');
const editor = byId('editor');
const confirmation = byId('confirm');
let records = [];
let selectedId = null;
let busy = false;

for (const [value, label] of Object.entries(labels)) {
  byId('status').add(new Option(label, value));
  byId('filter').add(new Option(label, value));
}

async function request(path = '', method = 'GET', data) {
  const response = await fetch('/api/applications' + path, {
    method,
    headers: data ? { 'Content-Type': 'application/json' } : {},
    body: data ? JSON.stringify(data) : undefined,
  });
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || 'Erreur du serveur (' + response.status + ').');
  }
  return response.status === 204 ? null : response.json();
}

function filteredApplications() {
  const query = byId('search').value.trim().toLowerCase();
  const filter = byId('filter').value;
  return records.filter(
    (item) =>
      (!filter || item.status === filter) &&
      (item.companyName + ' ' + item.roleTitle).toLowerCase().includes(query),
  );
}

function updateCounters() {
  byId('total').textContent = records.length;
  for (const [id, status] of Object.entries({
    pending: 'APPLIED',
    interviews: 'INTERVIEW',
    offers: 'OFFER',
  })) {
    byId(id).textContent = records.filter((item) => item.status === status).length;
  }
}

function render() {
  updateCounters();
  const visible = filteredApplications();
  byId('rows').replaceChildren();
  byId('empty').hidden = visible.length > 0;
  byId('emptyTitle').textContent = records.length ? 'Aucun résultat' : 'Votre première candidature';
  byId('hint').textContent = records.length
    ? 'Modifiez la recherche ou le statut.'
    : 'Cliquez sur « Nouvelle candidature » pour commencer votre suivi.';
  visible.forEach(renderRow);
}

function renderRow(item) {
  const row = byId('rows').insertRow();
  row.dataset.id = item.id;
  row.insertCell().textContent = item.companyName;
  row.insertCell().textContent = item.roleTitle;
  row.insertCell().textContent = item.appliedDate?.split('-').reverse().join('/') || '—';
  const badge = document.createElement('span');
  badge.className = item.status;
  badge.textContent = labels[item.status] || 'Non renseigné';
  row.insertCell().append(badge);
  const actions = row.insertCell();
  actions.append(
    actionButton('Modifier', 'edit', () => edit(item)),
    actionButton('Supprimer', 'delete', () => askDelete(item)),
  );
}

function actionButton(label, className, onClick) {
  const button = document.createElement('button');
  button.textContent = label;
  button.className = className;
  button.onclick = onClick;
  return button;
}

async function load() {
  byId('addBtn').disabled = byId('search').disabled = byId('filter').disabled = true;
  byId('retry').hidden = true;
  try {
    records = await request();
    render();
    byId('addBtn').disabled = byId('search').disabled = byId('filter').disabled = false;
  } catch {
    byId('emptyTitle').textContent = 'Chargement impossible';
    byId('hint').textContent = 'Vérifiez la connexion au serveur.';
    byId('retry').hidden = false;
  }
}

function edit(item = {}) {
  selectedId = item.id ?? null;
  byId('heading').textContent = selectedId ? 'Modifier la candidature' : 'Nouvelle candidature';
  form.reset();
  for (const field of form.querySelectorAll('[name]')) {
    field.value = item[field.name] ?? (field.name === 'status' ? 'APPLIED' : '');
  }
  editor.querySelector('.error').textContent = '';
  editor.showModal();
}

function askDelete(item) {
  selectedId = item.id;
  byId('target').textContent = item.companyName + ' · ' + item.roleTitle;
  confirmation.querySelector('.error').textContent = '';
  confirmation.showModal();
}

async function submit(dialog, operation, message) {
  if (busy) return;
  busy = true;
  const controls = dialog.querySelectorAll('button,input,select,textarea');
  controls.forEach((control) => (control.disabled = true));
  try {
    await operation();
    dialog.close();
    byId('notice').textContent = message;
    render();
  } catch (error) {
    dialog.querySelector('.error').textContent =
      error instanceof TypeError ? 'Connexion impossible. Vérifiez le serveur.' : error.message;
  } finally {
    busy = false;
    controls.forEach((control) => (control.disabled = false));
  }
}

form.onsubmit = (event) => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  if (!data.appliedDate) data.appliedDate = null;
  submit(
    editor,
    async () => {
      const saved = selectedId
        ? await request('/' + selectedId, 'PUT', data)
        : await request('', 'POST', data);
      if (selectedId) records = records.map((item) => (item.id === selectedId ? saved : item));
      else records.unshift(saved);
      byId('search').value = byId('filter').value = '';
    },
    selectedId ? 'Candidature modifiée.' : 'Candidature ajoutée.',
  );
};

byId('deleteBtn').onclick = () =>
  submit(
    confirmation,
    async () => {
      await request('/' + selectedId, 'DELETE');
      records = records.filter((item) => item.id !== selectedId);
    },
    'Candidature supprimée.',
  );

for (const dialog of [editor, confirmation]) {
  dialog.querySelector('.secondary').onclick = () => dialog.close();
  dialog.oncancel = (event) => {
    if (busy) event.preventDefault();
  };
}
byId('search').oninput = render;
byId('filter').onchange = render;
byId('addBtn').onclick = () => edit();
byId('retry').onclick = load;
load();
