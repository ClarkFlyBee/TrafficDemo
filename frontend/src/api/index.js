import axios from 'axios'

const api = axios.create({
    baseURL: 'http://localhost:8080',
})

export const getTrafficHeat = (start, end) =>
  api.get('/api/traffic-counts/download', { params: { start, end } })
    .then(res => res.data)          // 后端直接返回 Array

export const getPredict = (roadId) => api.get('/predict', {params: {roadId}})

// 统一入口：支持 base64 字符串或 url
export async function sendChat(prompt, imageBase64) {
    // 若 imageBase64 为空，直接发 prompt
    if (!imageBase64) {
        const { data } = await api.get('/api/vision/describe', {
        params: { prompt }
        })
        return data
    }

    // 否则用 POST + form-data 上传 base64 图片
    const form = new FormData()
    // 把 base64 转成 blob（文件）
    const byteCharacters = atob(imageBase64.split(',')[1])
    const byteNumbers = Array.from(byteCharacters, c => c.charCodeAt(0))
    const byteArray = new Uint8Array(byteNumbers)
    const blob = new Blob([byteArray], { type: 'image/png' })

    form.append('image', blob, 'image.png')
    form.append('prompt', prompt)

    const { data } = await api.post('/api/vision/describe', form, {
        headers: { 'Content-Type': 'multipart/form-data' }
    })
    return data
}