// ...existing code...
// API wrapper for pets and adoption requests
import axios from 'axios'

const base = '/api'

export async function getPets(params = {}) {
  // params: { typeId, minAge, maxAge, gender, name, breed, adoptedStatus }
  const res = await axios.get(base + '/pets', { params })
  return res.data
}

export async function getPet(id) {
  const res = await axios.get(base + `/pets/${id}`)
  return res.data
}

export async function getPetTypes() {
  const res = await axios.get(base + '/pet-types')
  return res.data
}

export async function adoptPet(payload = {}) {
  // Backend AdoptionRequestController expects multipart/form-data with @RequestPart("data") AdoptionRequest
  // We'll send a FormData with 'data' as JSON blob. payload should be a plain object.
  const form = new FormData()
  const blob = new Blob([JSON.stringify(payload)], { type: 'application/json' })
  form.append('data', blob)
  // if there are files in payload.files (array of File), append them
  if (payload.files && Array.isArray(payload.files)) {
    payload.files.forEach(f => form.append('files', f))
  }
  const res = await axios.post(base + '/adoption-requests', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  return res.data
}

export default {
  getPets,
  getPet,
  getPetTypes,
  adoptPet
}