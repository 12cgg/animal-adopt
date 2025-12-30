// API for evaluations
import axios from 'axios'

export default {
  async listBySeller(sellerId) {
    const res = await axios.get(`/api/sellers/${sellerId}/evaluations`)
    return res.data
  },
  async post(sellerId, payload) {
    const res = await axios.post(`/api/sellers/${sellerId}/evaluations`, payload)
    return res.data
  },
  async like(evaluationId) {
    const res = await axios.post(`/api/sellers/evaluations/${evaluationId}/like`)
    return res.data
  },
  // Upload media files (multipart/form-data) - returns array of URLs
  async uploadMedia(files) {
    const form = new FormData()
    if (files && files.length) {
      files.forEach(f => form.append('files', f))
    }
    const res = await axios.post('/api/sellers/evaluations/upload', form, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    return res.data
  },
  async getReplies(evaluationId) {
    const res = await axios.get(`/api/sellers/evaluations/${evaluationId}/replies`)
    return res.data
  },
  async postReply(evaluationId, payload) {
    const res = await axios.post(`/api/sellers/evaluations/${evaluationId}/replies`, payload)
    return res.data
  }
}