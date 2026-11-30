<script setup>
const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '' },
  width: { type: String, default: '480px' },
  confirmText: { type: String, default: '确定' },
  cancelText: { type: String, default: '取消' },
  loading: { type: Boolean, default: false },
  hideFooter: { type: Boolean, default: false },
  danger: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'confirm', 'close'])

function close() {
  if (props.loading) return
  emit('update:modelValue', false)
  emit('close')
}

function confirm() {
  emit('confirm')
}
</script>

<template>
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="modelValue" class="modal-mask" @click.self="close">
        <div class="modal-panel" :style="{ width }">
          <div class="modal-head">
            <h3>{{ title }}</h3>
            <button class="modal-x" type="button" aria-label="关闭" @click="close">×</button>
          </div>

          <div class="modal-body">
            <slot />
          </div>

          <div v-if="!hideFooter" class="modal-foot">
            <button class="btn btn-ghost" type="button" :disabled="loading" @click="close">
              {{ cancelText }}
            </button>
            <button :class="danger ? 'btn btn-danger' : 'btn btn-primary'" type="button" :disabled="loading" @click="confirm">
              {{ loading ? '提交中…' : confirmText }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.modal-mask {
  position: fixed;
  inset: 0;
  z-index: 2000;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding: 80px 16px;
  background: rgba(17, 24, 39, 0.45);
}

.modal-panel {
  width: 480px;
  max-width: 100%;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.modal-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 22px;
  border-bottom: 1px solid #f0f0f0;
}

.modal-head h3 {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
}

.modal-x {
  border: none;
  background: transparent;
  font-size: 22px;
  line-height: 1;
  color: #9ca3af;
  cursor: pointer;
}

.modal-x:hover {
  color: #374151;
}

.modal-body {
  padding: 20px 22px;
  max-height: 60vh;
  overflow-y: auto;
}

.modal-foot {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 16px 22px;
  border-top: 1px solid #f0f0f0;
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.2s;
}

.modal-enter-active .modal-panel,
.modal-leave-active .modal-panel {
  transition: transform 0.2s;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .modal-panel,
.modal-leave-to .modal-panel {
  transform: translateY(-12px);
}
</style>
