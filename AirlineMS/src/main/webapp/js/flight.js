// Elements
const addFlightBtn          = document.getElementById('addFlightBtn');
const addBulkFlightsBtn     = document.getElementById('addBulkFlightsBtn');
const addFlightModal        = document.getElementById('addFlightModal');
const addBulkFlightsModal   = document.getElementById('addBulkFlightsModal');
const deleteModal           = document.getElementById('deleteModal');
const closeButtons          = document.querySelectorAll('.modal .close');
const cancelAddFlight       = document.getElementById('cancelAddFlight');
const cancelBulkFlights     = document.getElementById('cancelBulkFlights');
const cancelDelete          = document.getElementById('cancelDelete');

const addFlightForm         = document.getElementById('addFlightForm');
const addBulkFlightsForm    = document.getElementById('addBulkFlightsForm');
const modalTitle            = document.getElementById('modalTitle');
const saveBtn               = document.getElementById('saveBtn');
const errorBox              = document.getElementById('error');

function openModal(m){ if (m) m.style.display = 'block'; }
function closeModal(m){ if (m) m.style.display = 'none'; }

function selectOptionIfExists(selectId, value){
  const sel = document.getElementById(selectId);
  if (!sel) return;
  const val = String(value ?? '');
  const opt = Array.from(sel.options).find(o => String(o.value) === val);
  sel.value = opt ? opt.value : '';
}

function clearError(){
  if (!errorBox) return;
  errorBox.textContent = '';
  errorBox.style.display = 'none';
}
function showError(msg){
  if (!errorBox) { alert(msg); return; }
  errorBox.textContent = msg;
  errorBox.style.display = 'block';
}

// Open/close modals
if (addFlightBtn) {
  addFlightBtn.addEventListener('click', () => {
    addFlightForm.reset();
    document.getElementById('flightId').value = '';
    selectOptionIfExists('carrierId', ''); // clear dropdown
    modalTitle.innerHTML = '<i class="fa-solid fa-plus"></i> Add New Flight';
    saveBtn.textContent = 'Save Flight';
    clearError();
    openModal(addFlightModal);
  });
}
if (addBulkFlightsBtn) {
  addBulkFlightsBtn.addEventListener('click', () => {
    addBulkFlightsForm?.reset();
    openModal(addBulkFlightsModal);
  });
}
closeButtons.forEach(btn => btn.addEventListener('click', () => {
  closeModal(addFlightModal); closeModal(addBulkFlightsModal); closeModal(deleteModal);
}));
if (cancelAddFlight)    cancelAddFlight.addEventListener('click', () => { clearError(); closeModal(addFlightModal); });
if (cancelBulkFlights)  cancelBulkFlights.addEventListener('click', () => closeModal(addBulkFlightsModal));
if (cancelDelete)       cancelDelete.addEventListener('click', () => closeModal(deleteModal));

window.addEventListener('click', (e) => {
  if (e.target === addFlightModal)      closeModal(addFlightModal);
  if (e.target === addBulkFlightsModal) closeModal(addBulkFlightsModal);
  if (e.target === deleteModal)         closeModal(deleteModal);
});

// ---- Validation helpers ----
function toInt(val, def=0){
  const n = parseInt(val, 10);
  return Number.isFinite(n) ? n : def;
}
function toFloat(val, def=0){
  const n = parseFloat(val);
  return Number.isFinite(n) ? n : def;
}

// Form validations (+ constraints)
if (addFlightForm) addFlightForm.addEventListener('submit', (e) => {
  clearError();

  const name           = (document.getElementById('flightName').value || '').trim();
  const carrierId      = (document.getElementById('carrierId').value || '').trim();
  const origin         = (document.getElementById('origin').value || '').trim();
  const destination    = (document.getElementById('destination').value || '').trim();
  const price          = toFloat(document.getElementById('price').value);
  const economySeats   = toInt(document.getElementById('economySeats').value);
  const businessSeats  = toInt(document.getElementById('businessSeats').value);
  const executiveSeats = toInt(document.getElementById('executiveSeats').value);

  if (!name)        { e.preventDefault(); return showError('Flight name is required'); }
  if (!carrierId)   { e.preventDefault(); return showError('Carrier is required'); }
  if (!origin)      { e.preventDefault(); return showError('Origin is required'); }
  if (!destination) { e.preventDefault(); return showError('Destination is required'); }

  // New constraint: Origin and Destination must differ (case-insensitive, trim)
  if (origin.toLowerCase() === destination.toLowerCase()) {
    e.preventDefault(); return showError('Origin and Destination must be different.');
  }

  // No negative values
  if (!(price > 0))                         { e.preventDefault(); return showError('Price must be greater than 0.'); }
  if (economySeats < 0)                     { e.preventDefault(); return showError('Economy seats cannot be negative.'); }
  if (businessSeats < 0)                    { e.preventDefault(); return showError('Business seats cannot be negative.'); }
  if (executiveSeats < 0)                   { e.preventDefault(); return showError('Executive seats cannot be negative.'); }
});

if (addBulkFlightsForm) addBulkFlightsForm.addEventListener('submit', (e) => {
  const f = document.getElementById('bulkFlightsFile').files[0];
  if (!f) { e.preventDefault(); return alert('Please select a file'); }
  const ok = /\.(csv|xlsx|xls)$/i.test(f.name);
  if (!ok) { e.preventDefault(); alert('Only CSV or Excel (.xlsx/.xls) files are allowed'); }
});

// ---- EDIT: populate from row dataset ----
window.editFlight = function(btn){
  const tr = btn.closest('tr');
  if (!tr) return;

  document.getElementById('flightId').value       = tr.dataset.id || '';
  document.getElementById('flightName').value     = tr.dataset.name || '';
  selectOptionIfExists('carrierId', tr.dataset.carrier || '');
  document.getElementById('origin').value         = tr.dataset.origin || '';
  document.getElementById('destination').value    = tr.dataset.destination || '';
  document.getElementById('price').value          = tr.dataset.price || 0;
  document.getElementById('economySeats').value   = tr.dataset.economy || 0;
  document.getElementById('businessSeats').value  = tr.dataset.business || 0;
  document.getElementById('executiveSeats').value = tr.dataset.executive || 0;

  modalTitle.innerHTML = '<i class="fa-solid fa-pen-to-square"></i> Edit Flight';
  saveBtn.textContent  = 'Update Flight';
  clearError();
  openModal(addFlightModal);
};

// ---- DELETE: confirm modal ----
window.askDelete = function(btn){
  const tr = btn.closest('tr');
  const id = tr?.dataset?.id;
  if (!id) return;
  document.getElementById('deleteFlightId').value = id;
  const name = tr.dataset.name || '';
  document.getElementById('deleteText').textContent =
    `Are you sure you want to delete flight ID ${id}${name ? ' ('+name+')' : ''}?`;
  openModal(deleteModal);
};
