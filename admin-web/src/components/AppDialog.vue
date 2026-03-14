<script setup>
defineProps({
  visible: {
    type: Boolean,
    default: false,
  },
  title: {
    type: String,
    default: '',
  },
  width: {
    type: String,
    default: '720px',
  },
})

const emit = defineEmits(['close'])
</script>

<template>
  <teleport to="body">
    <div v-if="visible" class="dialog-mask" @click.self="emit('close')">
      <section class="dialog-panel" :style="{ maxWidth: width }">
        <header class="dialog-head">
          <h3>{{ title }}</h3>
          <button class="ghost-button compact-button" type="button" @click="emit('close')">关闭</button>
        </header>
        <div class="dialog-body">
          <slot />
        </div>
      </section>
    </div>
  </teleport>
</template>
