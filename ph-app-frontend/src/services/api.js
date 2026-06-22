const BASE_URL = '/api';

// ── Apartamentos ──────────────────────────────────────────

export async function getApartamentos() {
  const res = await fetch(`${BASE_URL}/apartamentos`);
  return res.json();
}

export async function getApartamento(id) {
  const res = await fetch(`${BASE_URL}/apartamentos/${id}`);
  return res.json();
}

export async function createApartamento(data) {
  const res = await fetch(`${BASE_URL}/apartamentos`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function updateApartamento(id, data) {
  const res = await fetch(`${BASE_URL}/apartamentos/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function deleteApartamento(id) {
  await fetch(`${BASE_URL}/apartamentos/${id}`, { method: 'DELETE' });
}

export async function getApartamentosOcupados() {
  const res = await fetch(`${BASE_URL}/apartamentos/estado/ocupados`);
  return res.json();
}

export async function getApartamentosDisponibles() {
  const res = await fetch(`${BASE_URL}/apartamentos/estado/disponibles`);
  return res.json();
}

// ── Residentes ────────────────────────────────────────────

export async function getResidentes() {
  const res = await fetch(`${BASE_URL}/residentes`);
  return res.json();
}

export async function getResidente(id) {
  const res = await fetch(`${BASE_URL}/residentes/${id}`);
  return res.json();
}

export async function createResidente(data) {
  const res = await fetch(`${BASE_URL}/residentes`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function updateResidente(id, data) {
  const res = await fetch(`${BASE_URL}/residentes/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function deleteResidente(id) {
  await fetch(`${BASE_URL}/residentes/${id}`, { method: 'DELETE' });
}

// ── PQRS ───────────────────────────────────────────────────

export async function getPQRS() {
  const res = await fetch(`${BASE_URL}/pqrs`);
  return res.json();
}

export async function getPQRSPorEstado(estado) {
  const res = await fetch(`${BASE_URL}/pqrs/estado/${estado}`);
  return res.json();
}

export async function getPQRSPorTipo(tipo) {
  const res = await fetch(`${BASE_URL}/pqrs/tipo/${tipo}`);
  return res.json();
}

export async function createPQRS(data) {
  const res = await fetch(`${BASE_URL}/pqrs`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function updatePQRS(id, data) {
  const res = await fetch(`${BASE_URL}/pqrs/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function deletePQRS(id) {
  await fetch(`${BASE_URL}/pqrs/${id}`, { method: 'DELETE' });
}

// ── Servicios Públicos ─────────────────────────────────────

export async function getServiciosPublicos() {
  const res = await fetch(`${BASE_URL}/servicios-publicos`);
  return res.json();
}

export async function createServicioPublico(data) {
  const res = await fetch(`${BASE_URL}/servicios-publicos`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function updateServicioPublico(id, data) {
  const res = await fetch(`${BASE_URL}/servicios-publicos/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function deleteServicioPublico(id) {
  await fetch(`${BASE_URL}/servicios-publicos/${id}`, { method: 'DELETE' });
}

// ── Facturas ───────────────────────────────────────────────

export async function getFacturas() {
  const res = await fetch(`${BASE_URL}/facturas`);
  return res.json();
}

export async function createFactura(data) {
  const res = await fetch(`${BASE_URL}/facturas`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function updateFactura(id, data) {
  const res = await fetch(`${BASE_URL}/facturas/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function deleteFactura(id) {
  await fetch(`${BASE_URL}/facturas/${id}`, { method: 'DELETE' });
}

// ── Pagos por Email (Auditoría) ────────────────────────

export async function getPagosEmail() {
  const res = await fetch(`${BASE_URL}/pagos/email-log`);
  return res.json();
}

export async function getPagosEmailStats() {
  const res = await fetch(`${BASE_URL}/pagos/email-log/stats`);
  return res.json();
}

// ── Cuotas ─────────────────────────────────────────────

export async function getCuotas() {
  const res = await fetch(`${BASE_URL}/cuotas`);
  return res.json();
}

export async function createCuota(data) {
  const res = await fetch(`${BASE_URL}/cuotas`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function updateCuota(id, data) {
  const res = await fetch(`${BASE_URL}/cuotas/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  return res.json();
}

export async function deleteCuota(id) {
  await fetch(`${BASE_URL}/cuotas/${id}`, { method: 'DELETE' });
}

