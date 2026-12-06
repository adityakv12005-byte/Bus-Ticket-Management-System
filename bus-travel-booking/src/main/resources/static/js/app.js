const API = '/api/v1/bus-bookings';
const $ = id => document.getElementById(id);
let bookings = [];

function showAlert(message, type='success') {
  const box = $('alertBox'); box.className = `alert alert-${type}`; box.textContent = message;
  window.scrollTo({top:0,behavior:'smooth'});
  setTimeout(() => box.classList.add('d-none'), 5000);
}
async function request(url, options={}) {
  const response = await fetch(url, {headers:{'Content-Type':'application/json',...(options.headers||{})},...options});
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try { const data = await response.json(); message = data.message || message; } catch {}
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}
function dateMin() { $('travelDate').min = new Date().toISOString().slice(0,10); }
function renderRows(items) {
  $('totalCount').textContent = items.length;
  const body = $('bookingRows');
  if (!items.length) { body.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No bookings found.</td></tr>'; return; }
  body.innerHTML = items.map(b => `<tr>
    <td><span class="badge text-bg-light">#${b.bookingId}</span></td>
    <td><div class="fw-semibold">${escapeHtml(b.passengerName)}</div><div class="subtext">${escapeHtml(b.busNumber)}</div></td>
    <td><div class="route-text">${escapeHtml(b.source)} <span class="text-primary">→</span> ${escapeHtml(b.destination)}</div></td>
    <td>${escapeHtml(b.travelDate)}</td><td><span class="badge text-bg-primary">${b.seatNumber}</span></td><td>₹${Number(b.ticketFare).toFixed(2)}</td>
    <td class="text-nowrap"><button class="btn btn-sm btn-outline-primary action-btn me-1" onclick="editBooking(${b.bookingId})">Edit</button><button class="btn btn-sm btn-outline-danger action-btn" onclick="deleteBooking(${b.bookingId})">Cancel</button></td>
  </tr>`).join('');
}
function escapeHtml(value) { return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])); }
async function loadBookings() { try { bookings = await request(API); renderRows(bookings); } catch(e) { showAlert(e.message,'danger'); $('bookingRows').innerHTML='<tr><td colspan="7" class="text-center text-danger">Could not load bookings. Start the backend and check MySQL.</td></tr>'; } }
function resetForm() { $('bookingForm').reset(); $('bookingId').value=''; $('formTitle').textContent='Add ticket'; $('saveBtn').textContent='Save booking'; dateMin(); }
$('bookingForm').addEventListener('submit', async event => {
  event.preventDefault();
  const id = $('bookingId').value;
  const data = {passengerName:$('passengerName').value.trim(),busNumber:$('busNumber').value.trim(),source:$('source').value.trim(),destination:$('destination').value.trim(),travelDate:$('travelDate').value,seatNumber:Number($('seatNumber').value),ticketFare:Number($('ticketFare').value)};
  if(data.source.toLowerCase()===data.destination.toLowerCase()){showAlert('Source and destination must be different.','warning');return;}
  try { await request(id ? `${API}/${id}` : API,{method:id?'PUT':'POST',body:JSON.stringify(data)}); showAlert(id?'Booking updated.':'Booking created successfully.'); resetForm(); await loadBookings(); }
  catch(e){showAlert(e.message,'danger');}
});
window.editBooking = id => { const b=bookings.find(x=>x.bookingId===id); if(!b)return; Object.keys({passengerName:1,busNumber:1,source:1,destination:1,travelDate:1,seatNumber:1,ticketFare:1}).forEach(key=>$(key).value=b[key]); $('bookingId').value=b.bookingId; $('formTitle').textContent='Edit ticket #'+id; $('saveBtn').textContent='Update booking'; window.scrollTo({top:0,behavior:'smooth'}); };
window.deleteBooking = async id => { if(!confirm(`Cancel booking #${id}?`))return; try{await request(`${API}/${id}`,{method:'DELETE'});showAlert('Booking cancelled.');await loadBookings();}catch(e){showAlert(e.message,'danger');} };
function renderReportFields(){const type=$('reportType').value;const host=$('reportFields');host.innerHTML=''; if(type==='route')host.innerHTML='<div class="row g-2"><div class="col"><label class="form-label" for="filterSource">Source</label><input class="form-control" id="filterSource" placeholder="From"></div><div class="col"><label class="form-label" for="filterDest">Destination</label><input class="form-control" id="filterDest" placeholder="To"></div></div>'; else if(type==='date')host.innerHTML='<label class="form-label" for="filterDate">Travel date</label><input type="date" class="form-control" id="filterDate">'; else if(type==='passenger')host.innerHTML='<label class="form-label" for="filterPassenger">Passenger name</label><input class="form-control" id="filterPassenger" placeholder="Passenger">';}
$('reportType').addEventListener('change',renderReportFields);
$('searchBtn').addEventListener('click',async()=>{const type=$('reportType').value;try{let url=API;if(type==='route'){const source=$('filterSource').value.trim(),dest=$('filterDest').value.trim();if(!source||!dest)throw new Error('Enter both source and destination.');url+=`/reports/route?${new URLSearchParams({source,dest})}`;}else if(type==='date'){const travelDate=$('filterDate').value;if(!travelDate)throw new Error('Select a travel date.');url+=`/reports/date?${new URLSearchParams({travelDate})}`;}else if(type==='passenger'){const passengerName=$('filterPassenger').value.trim();if(!passengerName)throw new Error('Enter a passenger name.');url+=`/reports/passenger?${new URLSearchParams({passengerName})}`;}const result=await request(url);renderRows(result);showAlert(`${result.length} booking(s) found.`,'info');}catch(e){showAlert(e.message,'warning');}});
$('clearSearchBtn').addEventListener('click',()=>{ $('reportType').value='all';renderReportFields();loadBookings(); });
$('resetBtn').addEventListener('click',resetForm);$('refreshBtn').addEventListener('click',loadBookings);
dateMin();renderReportFields();loadBookings();
