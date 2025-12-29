import axios from 'axios'

const base = '/api/adoption-requests'

export async function submitAdoption(payload = {}, onUploadProgress) {
  // payload: { petId, userId, address, occupation, experience, files: File[] }
  const form = new FormData()
  const dataCopy = { ...payload }
  delete dataCopy.files
  // Append JSON as plain string to ensure Spring @RequestPart("data") maps to String
  form.append('data', JSON.stringify(dataCopy))
  if (payload.files && Array.isArray(payload.files)) {
    payload.files.forEach(f => form.append('files', f))
  }
  // Do NOT set Content-Type here; let browser/axios populate the correct multipart boundary
  const config = {}
  if (onUploadProgress && typeof onUploadProgress === 'function') {
    config.onUploadProgress = onUploadProgress
  }
  const res = await axios.post(base, form, config)
  return res.data
}

export async function getById(id) {
  const res = await axios.get(`${base}/${id}`)
  return res.data
}

export async function listByUser(userId) {
  const res = await axios.get(`${base}/user/${userId}`)
  return res.data
}

export async function cancelApplication(id) {
  // call PUT /{id}/status?status=CANCELLED
  const res = await axios.put(`${base}/${id}/status`, null, { params: { status: 'CANCELLED' } })
  return res.data
}

export default {
  submitAdoption,
  getById,
  getByUser: listByUser,
  listByUser,
  cancel: cancelApplication,
  cancelApplication
}
