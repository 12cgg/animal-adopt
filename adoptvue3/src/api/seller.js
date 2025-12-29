import axios from 'axios'

// simple seller API
export async function list(q) {
  const url = q ? `/api/sellers?q=${encodeURIComponent(q)}` : `/api/sellers`
  const res = await axios.get(url)
  return res.data
}

export default { list }

