import { defineStore } from 'pinia'
import { ref } from 'vue'

let seq = 0

export const useToastStore = defineStore('toast', () => {
  const items = ref([])

  function push(type, text, duration = 2500) {
    const id = ++seq
    items.value.push({ id, type, text })
    setTimeout(() => dismiss(id), duration)
  }

  function dismiss(id) {
    items.value = items.value.filter((t) => t.id !== id)
  }

  const success = (text) => push('success', text)
  const error = (text) => push('error', text)
  const info = (text) => push('info', text)

  return { items, push, dismiss, success, error, info }
})
