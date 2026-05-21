<template>
  <div v-if="error" class="error-boundary">
    <div class="error-content">
      <h2>出错了</h2>
      <p>{{ error.message }}</p>
      <button @click="retry">重试</button>
    </div>
  </div>
  <slot v-else />
</template>

<script setup>
import { ref, onErrorCaptured } from 'vue'

const error = ref(null)

onErrorCaptured((err) => {
  error.value = err
  return false
})

function retry() {
  error.value = null
}
</script>

<style scoped>
.error-boundary {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 20px;
}

.error-content {
  text-align: center;
  color: #ffffff;
}

.error-content h2 {
  margin-bottom: 10px;
}

.error-content p {
  margin-bottom: 20px;
  color: #a0a0a0;
}

.error-content button {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 4px;
  color: white;
  cursor: pointer;
}
</style>
