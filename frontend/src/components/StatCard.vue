<template>
  <div class="stat-card app-card" :class="[`accent-${accent}`, { clickable }]">
    <div class="stat-icon">
      <el-icon><component :is="icon" /></el-icon>
    </div>
    <div class="stat-info">
      <span class="stat-label">{{ label }}</span>
      <strong class="stat-value">{{ value }}</strong>
      <span v-if="hint" class="stat-hint">{{ hint }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  label: { type: String, default: '' },
  value: { type: [String, Number], default: 0 },
  icon: { type: String, default: 'DataLine' },
  accent: { type: String, default: 'blue' },
  hint: { type: String, default: '' },
  clickable: { type: Boolean, default: false }
})
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: flex-start;
  gap: 13px;
  padding: 18px 18px;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:hover {
  transform: translateY(-2px);
  border-color: #dbe4f0;
  box-shadow: 0 10px 26px rgba(15, 23, 42, 0.06);
}

.stat-icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: 11px;
  font-size: 19px;
}

.accent-blue .stat-icon {
  color: #2563eb;
  background: #eff6ff;
}

.accent-green .stat-icon {
  color: #059669;
  background: #ecfdf5;
}

.accent-amber .stat-icon {
  color: #d97706;
  background: #fffbeb;
}

.accent-purple .stat-icon {
  color: #7c3aed;
  background: #f5f3ff;
}

.accent-slate .stat-icon {
  color: #475569;
  background: #f1f5f9;
}

.stat-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
  white-space: nowrap;
}

.stat-value {
  margin-top: 4px;
  font-size: 25px;
  line-height: 1.15;
  font-weight: 680;
  letter-spacing: -0.02em;
  color: #111827;
}

.stat-hint {
  margin-top: 5px;
  font-size: 11px;
  color: #9ca3af;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
