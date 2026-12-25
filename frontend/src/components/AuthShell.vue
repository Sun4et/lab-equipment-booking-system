<template>
  <div class="auth-page">
    <div class="auth-glow glow-one"></div>
    <div class="auth-glow glow-two"></div>
    <div class="auth-grid">
      <section class="intro">
        <div class="brand">
          <div class="brand-mark">
            <el-icon :size="22"><Monitor /></el-icon>
          </div>
          <div>
            <strong>实验室设备预约与管理系统</strong>
            <span>LAB EQUIPMENT BOOKING</span>
          </div>
        </div>

        <div class="intro-main">
          <div class="eyebrow">SMART LAB WORKSPACE</div>
          <h1>让每一台实验设备，<br />都被高效使用。</h1>
          <p class="lead">
            面向学生、教师与实验室管理员的在线预约平台，覆盖设备查询、预约审批、使用归还与数据统计全流程。
          </p>
          <div class="feature-list">
            <div class="feature-item">
              <div class="feature-icon"><el-icon><Search /></el-icon></div>
              <div>
                <strong>在线查询与预约</strong>
                <span>按分类、实验室快速查找设备，实时查看时段余量</span>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon"><el-icon><Stamp /></el-icon></div>
              <div>
                <strong>分级审批流转</strong>
                <span>学生预约由教师或管理员审批，流程清晰可追溯</span>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon"><el-icon><DataAnalysis /></el-icon></div>
              <div>
                <strong>数据可视化看板</strong>
                <span>预约趋势、设备分布与待办数据一目了然</span>
              </div>
            </div>
          </div>
        </div>

        <div class="intro-foot">
          <span>Spring Boot + MyBatis + JWT</span>
          <span class="dot"></span>
          <span>Vue 3 + Element Plus</span>
        </div>
      </section>

      <section class="panel">
        <div class="panel-inner">
          <slot />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.auth-page {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 32px;
  overflow: hidden;
  background:
    linear-gradient(rgba(17, 24, 39, 0.025) 1px, transparent 1px),
    linear-gradient(90deg, rgba(17, 24, 39, 0.025) 1px, transparent 1px),
    #f6f7f9;
  background-size: 42px 42px;
}

.auth-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  pointer-events: none;
}

.glow-one {
  width: 520px;
  height: 520px;
  top: -220px;
  left: -120px;
  background: radial-gradient(circle, rgba(37, 99, 235, 0.1), transparent 68%);
}

.glow-two {
  width: 560px;
  height: 560px;
  right: -200px;
  bottom: -260px;
  background: radial-gradient(circle, rgba(15, 23, 42, 0.08), transparent 68%);
}

.auth-grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(380px, 0.85fr);
  width: min(1100px, 100%);
  background: #ffffff;
  border: 1px solid #e9edf2;
  border-radius: 26px;
  overflow: hidden;
  box-shadow: 0 30px 80px rgba(15, 23, 42, 0.1);
}

.intro {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 40px;
  padding: 44px 48px;
  background:
    radial-gradient(circle at 92% 8%, rgba(37, 99, 235, 0.08), transparent 32%),
    linear-gradient(160deg, #fbfcfe 0%, #f4f6fa 100%);
  border-right: 1px solid #eef1f5;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: #111827;
  color: #ffffff;
  box-shadow: 0 8px 20px rgba(17, 24, 39, 0.18);
}

.brand strong {
  display: block;
  font-size: 15px;
  font-weight: 650;
}

.brand span {
  display: block;
  margin-top: 3px;
  font-size: 9px;
  font-weight: 600;
  letter-spacing: 0.18em;
  color: var(--app-text-light);
}

.eyebrow {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.22em;
  color: var(--el-color-primary);
}

.intro-main h1 {
  margin-top: 16px;
  font-size: clamp(28px, 3.2vw, 40px);
  line-height: 1.28;
  letter-spacing: -0.035em;
  font-weight: 700;
  color: #111827;
}

.lead {
  margin-top: 18px;
  max-width: 430px;
  color: #6b7280;
  line-height: 1.85;
  font-size: 13px;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
  margin-top: 34px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 13px;
}

.feature-icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  border: 1px solid #e6eaf0;
  border-radius: 10px;
  background: #ffffff;
  color: #1f2937;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04);
}

.feature-item strong {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.feature-item span {
  display: block;
  font-size: 12px;
  line-height: 1.65;
  color: #8b95a5;
}

.intro-foot {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 11px;
  color: #9ca3af;
  letter-spacing: 0.02em;
}

.intro-foot .dot {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: #cbd5e1;
}

.panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 52px;
  background: #ffffff;
}

.panel-inner {
  width: 100%;
  max-width: 360px;
}

@media (max-width: 900px) {
  .auth-page {
    padding: 18px;
  }

  .auth-grid {
    grid-template-columns: 1fr;
    border-radius: 20px;
  }

  .intro {
    display: none;
  }

  .panel {
    padding: 36px 26px;
  }
}
</style>
