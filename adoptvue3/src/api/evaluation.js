// API for evaluations
export default {
  async listBySeller(sellerId) {
    const res = await fetch(`/api/sellers/${sellerId}/evaluations`)
    return res.json()
  },
  async post(sellerId, payload) {
    const res = await fetch(`/api/sellers/${sellerId}/evaluations`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    })
    return res.json()
  },
  async like(evaluationId) {
    const res = await fetch(`/api/sellers/evaluations/${evaluationId}/like`, { method: 'POST' })
    return res.json()
  },
  // Upload media files (multipart/form-data) - returns array of URLs
  async uploadMedia(files) {
    const form = new FormData()
    if (files && files.length) {
      files.forEach(f => form.append('files', f))
    }
    const res = await fetch('/api/sellers/evaluations/upload', {
      method: 'POST',
      body: form
    })
    return res.json()
  },
  async getReplies(evaluationId) {
    const res = await fetch(`/api/sellers/evaluations/${evaluationId}/replies`)
    return res.json()
  },
  async postReply(evaluationId, payload) {
    const res = await fetch(`/api/sellers/evaluations/${evaluationId}/replies`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    })
    return res.json()
  }
}
