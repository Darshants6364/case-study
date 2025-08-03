// ------- Elements -------
const addScheduleBtn   = document.getElementById('addScheduleBtn');
const addScheduleModal = document.getElementById('addScheduleModal');
const scheduleForm     = document.getElementById('scheduleForm');
const modalTitle       = document.getElementById('modalTitle');
const saveBtn          = document.getElementById('saveBtn');
const closeButtons     = document.querySelectorAll('.modal .close');
const cancelAddSchedule= document.getElementById('cancelAddSchedule');

const cancelModal   = document.getElementById('cancelModal');
const cancelClose   = document.getElementById('cancelClose');
const cancelText    = document.getElementById('cancelText');
const cancelIdInput = document.getElementById('cancelScheduleId');

const errorBox = document.getElementById('error');

function openModal(m){ if (m) m.style.display = 'block'; }
function closeModal(m){ if (m) m.style.display = 'none'; }
function selectOptionIfExists(selectId, value){
  const sel = document.getElementById(selectId);
  if (!sel) return;
  const val = String(value ?? '');
  const opt = Array.from(sel.options).find(o => String(o.value) === val);
  sel.value = opt ? opt.value : '';
}
function toInputDT(str){
  if (!str) return '';
  // Expect ISO-like "YYYY-MM-DDTHH:mm[:ss]"
  const m = /^(\d{4}-\d{2}-\d{2}T\d{2}:\d{2})/.exec(str);
  if (m) return m[1];
  const d = new Date(str);
  if (isNaN(d)) return '';
  const pad = n=>String(n).padStart(2,'0');
  return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

// ------- Add schedule button -------
if (addScheduleBtn){
  addScheduleBtn.addEventListener('click', () => {
    scheduleForm.reset();
    document.getElementById('flightScheduleId').value = '';
    selectOptionIfExists('flightId', '');
    modalTitle.innerHTML = '<i class="fa-solid fa-plus"></i> Add Flight Schedule';
    saveBtn.textContent = 'Save Schedule';
    if (errorBox){ errorBox.style.display = 'none'; errorBox.innerHTML = ''; }
    openModal(addScheduleModal);
  });
}

// ------- Edit from table -------
window.editSchedule = function(btn){
  const tr = btn.closest('tr');
  if (!tr) return;

  document.getElementById('flightScheduleId').value = tr.dataset.scheduleId || '';
  selectOptionIfExists('flightId', tr.dataset.flightId || '');
  document.getElementById('dateOfTravel').value = toInputDT(tr.dataset.dep);
  document.getElementById('arrivalDate').value  = toInputDT(tr.dataset.arr);

  modalTitle.innerHTML = '<i class="fa-solid fa-pen-to-square"></i> Edit Flight Schedule';
  saveBtn.textContent = 'Update Schedule';
  if (errorBox){ errorBox.style.display = 'none'; errorBox.innerHTML = ''; }
  openModal(addScheduleModal);
};

// ------- Cancel modal from table -------
window.askCancel = function(btn){
  const tr = btn.closest('tr');
  if (!tr) return;
  const sid   = tr.dataset.scheduleId;
  const fid   = tr.dataset.flightId;
  const fname = tr.dataset.flightName || '';
  const cname = tr.dataset.carrierName || '';
  cancelIdInput.value = sid;
  cancelText.textContent = `Are you sure you want to cancel Flight ID ${fid} (${fname}) of carrier ${cname}?`;
  openModal(cancelModal);
};

// Close handlers
closeButtons.forEach(b => b.addEventListener('click', () => { closeModal(addScheduleModal); closeModal(cancelModal); }));
if (cancelAddSchedule) cancelAddSchedule.addEventListener('click', () => closeModal(addScheduleModal));
if (cancelClose) cancelClose.addEventListener('click', () => closeModal(cancelModal));
window.addEventListener('click', (e) => {
  if (e.target === addScheduleModal) closeModal(addScheduleModal);
  if (e.target === cancelModal)     closeModal(cancelModal);
});

// ------- Form validation -------
if (scheduleForm){
  scheduleForm.addEventListener('submit', (e) => {
    const flightId = (document.getElementById('flightId').value || '').trim();
    const depStr   = document.getElementById('dateOfTravel').value;
    const arrStr   = document.getElementById('arrivalDate').value;

    let errs = [];
    if (!flightId) errs.push('Please select a flight.');
    if (!depStr)   errs.push('Please choose Date & Time (Departure).');
    if (!arrStr)   errs.push('Please choose Arrival Date & Time.');
    if (depStr && arrStr && new Date(arrStr) < new Date(depStr)) {
      errs.push('Arrival Date & Time cannot be earlier than Departure.');
    }

    if (errs.length){
      e.preventDefault();
      if (errorBox){ errorBox.innerHTML = errs.map(s => `• ${s}`).join('<br>'); errorBox.style.display = 'block'; }
      else { alert(errs.join('\n')); }
      return;
    }
    if (errorBox){ errorBox.style.display = 'none'; }
  });
}
