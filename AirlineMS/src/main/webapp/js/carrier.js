// Elements
const addCarrierBtn = document.getElementById('addCarrierBtn');
const addBulkCarriersBtn = document.getElementById('addBulkCarriersBtn');
const addCarrierModal = document.getElementById('addCarrierModal');
const addBulkCarriersModal = document.getElementById('addBulkCarriersModal');
const deleteModal = document.getElementById('deleteModal');
const closeButtons = document.querySelectorAll('.modal .close');
const cancelAddCarrier = document.getElementById('cancelAddCarrier');
const cancelBulkCarriers = document.getElementById('cancelBulkCarriers');
const cancelDelete = document.getElementById('cancelDelete');

const addCarrierForm = document.getElementById('addCarrierForm');
const addBulkCarriersForm = document.getElementById('addBulkCarriersForm');
const modalTitle = document.getElementById('modalTitle');
const saveBtn = document.getElementById('saveBtn');

function openModal(m) { if (m) m.style.display = 'block'; }
function closeModal(m) { if (m) m.style.display = 'none'; }

// Open/close modals
if (addCarrierBtn) addCarrierBtn.addEventListener('click', () => {
  addCarrierForm.reset();
  document.getElementById('carrierId').value = '';
  modalTitle.innerHTML = '<i class="fa-solid fa-plus"></i> Add New Carrier';
  saveBtn.textContent = 'Save Carrier';
  openModal(addCarrierModal);
});
if (addBulkCarriersBtn) addBulkCarriersBtn.addEventListener('click', () => {
  addBulkCarriersForm.reset();
  openModal(addBulkCarriersModal);
});
closeButtons.forEach(btn => btn.addEventListener('click', () => {
  closeModal(addCarrierModal); closeModal(addBulkCarriersModal); closeModal(deleteModal);
}));
if (cancelAddCarrier) cancelAddCarrier.addEventListener('click', () => closeModal(addCarrierModal));
if (cancelBulkCarriers) cancelBulkCarriers.addEventListener('click', () => closeModal(addBulkCarriersModal));
if (cancelDelete) cancelDelete.addEventListener('click', () => closeModal(deleteModal));

window.addEventListener('click', (e) => {
  if (e.target === addCarrierModal) closeModal(addCarrierModal);
  if (e.target === addBulkCarriersModal) closeModal(addBulkCarriersModal);
  if (e.target === deleteModal) closeModal(deleteModal);
});

// Validate % fields 0..100
function validatePercents(form) {
  const ids = ['discount30Days','discount60Days','discount90Days','bulkDiscount','refund2Days','refund10Days','refund20Days','silverDiscount','goldDiscount','platinumDiscount'];
  for (const id of ids) {
    const v = parseInt(document.getElementById(id).value, 10);
    if (isNaN(v) || v < 0 || v > 100) return false;
  }
  return true;
}

if (addCarrierForm) addCarrierForm.addEventListener('submit', (e) => {
  const name = document.getElementById('carrierName').value.trim();
  if (!name) { e.preventDefault(); alert('Carrier name is required'); return; }
  if (!validatePercents(addCarrierForm)) { e.preventDefault(); alert('Percent values must be 0–100'); }
});

if (addBulkCarriersForm) addBulkCarriersForm.addEventListener('submit', (e) => {
  const f = document.getElementById('bulkCarriersFile').files[0];
  if (!f) { e.preventDefault(); alert('Please select a file'); return; }
  const ok = /\.(csv|xlsx|xls)$/i.test(f.name);
  if (!ok) { e.preventDefault(); alert('Only CSV or Excel (.xlsx/.xls) files'); }
});

// EDIT: populate from row dataset
window.editCarrier = function(btn) {
  const tr = btn.closest('tr');
  if (!tr) return;
  document.getElementById('carrierId').value = tr.dataset.id || '';
  document.getElementById('carrierName').value = tr.dataset.name || '';
  document.getElementById('discount30Days').value = tr.dataset.disc30 || 0;
  document.getElementById('discount60Days').value = tr.dataset.disc60 || 0;
  document.getElementById('discount90Days').value = tr.dataset.disc90 || 0;
  document.getElementById('bulkDiscount').value = tr.dataset.bulk || 0;
  document.getElementById('refund2Days').value = tr.dataset.ref2 || 0;
  document.getElementById('refund10Days').value = tr.dataset.ref10 || 0;
  document.getElementById('refund20Days').value = tr.dataset.ref20 || 0;
  document.getElementById('silverDiscount').value = tr.dataset.silver || 0;
  document.getElementById('goldDiscount').value = tr.dataset.gold || 0;
  document.getElementById('platinumDiscount').value = tr.dataset.platinum || 0;

  modalTitle.innerHTML = '<i class="fa-solid fa-pen-to-square"></i> Edit Carrier';
  saveBtn.textContent = 'Update Carrier';
  openModal(addCarrierModal);
};

// DELETE: confirm modal
window.askDelete = function(btn) {
  const tr = btn.closest('tr');
  const id = tr?.dataset?.id;
  if (!id) return;
  document.getElementById('deleteCarrierId').value = id;
  const name = tr.dataset.name || '';
  document.getElementById('deleteText').textContent =
    `Are you sure you want to delete carrier ID ${id}${name ? ' ('+name+')' : ''}?`;
  openModal(deleteModal);
};
