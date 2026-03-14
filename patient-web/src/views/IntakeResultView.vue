<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { fetchPatientIntakeResult } from '../api/intake'

const route = useRoute()
const loading = ref(true)
const errorMessage = ref('')
const result = ref(null)

async function loadResult() {
  loading.value = true
  errorMessage.value = ''
  result.value = null

  try {
    result.value = await fetchPatientIntakeResult(route.params.token)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '结果加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(loadResult)

watch(
  () => route.params.token,
  async () => {
    await loadResult()
  },
)
</script>

<template>
  <div class="page-shell">
    <div class="top-bar">
      <RouterLink class="link-button" to="/">返回提交页</RouterLink>
      <button class="ghost-button compact-button" type="button" @click="loadResult">刷新结果</button>
    </div>

    <section v-if="loading" class="result-card">
      <p class="muted-text">正在加载问诊结果...</p>
    </section>

    <section v-else-if="errorMessage" class="result-card">
      <p class="form-error">{{ errorMessage }}</p>
    </section>

    <section v-else-if="result" class="result-card">
      <div class="section-head">
        <div>
          <p class="section-eyebrow">Result Page</p>
          <h2>辨证结果</h2>
        </div>
        <span class="result-chip">{{ result.analysisStatus }}</span>
      </div>

      <div class="result-grid">
        <article class="detail-card">
          <span class="detail-label">患者ID</span>
          <strong>{{ result.patientId }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">问诊ID</span>
          <strong>{{ result.consultationId }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">患者</span>
          <strong>{{ result.patientName }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">记录状态</span>
          <strong>{{ result.consultationStatus }}</strong>
        </article>
      </div>

      <div class="result-panel">
        <h3>系统说明</h3>
        <p>{{ result.analysisMessage }}</p>
      </div>

      <div v-if="result.analysisStatus === 'SUCCESS'" class="result-grid result-grid-secondary">
        <article class="detail-card">
          <span class="detail-label">AI 证型</span>
          <strong>{{ result.syndrome || '--' }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">治则</span>
          <strong>{{ result.treatmentPrinciple || '--' }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">推荐方</span>
          <strong>{{ result.recommendedFormulaName || '--' }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">置信度</span>
          <strong>{{ result.confidence || '--' }}</strong>
        </article>
      </div>

      <div class="result-panel">
        <h3>主诉</h3>
        <p>{{ result.chiefComplaint }}</p>
      </div>

      <div v-if="result.analysisStatus === 'SUCCESS'" class="result-panel">
        <h3>推荐方说明</h3>
        <p>{{ result.formulaSummary || '暂无说明' }}</p>
      </div>

      <div v-if="result.analysisStatus === 'SUCCESS'" class="result-panel">
        <h3>建议药材</h3>
        <div v-if="result.herbs?.length" class="herb-list">
          <article v-for="item in result.herbs" :key="`${item.name}-${item.dosageG}`" class="herb-item">
            <strong>{{ item.name }} {{ item.dosageG }}g</strong>
            <p>{{ item.effect || '未提供功效说明' }}</p>
            <span>{{ item.caution || '无特别提示' }}</span>
          </article>
        </div>
        <p v-else>暂无建议药材。</p>
      </div>

      <div v-if="result.analysisStatus === 'SUCCESS'" class="result-panel">
        <h3>煎服建议</h3>
        <p>{{ result.decoctionMethod || '暂无煎服说明' }}</p>
        <p class="secondary-text">{{ result.medicationAdvice || '暂无服药建议' }}</p>
      </div>

      <div class="result-panel">
        <h3>处方草稿与审核状态</h3>
        <template v-if="result.prescription">
          <div class="result-grid result-grid-secondary">
            <article class="detail-card">
              <span class="detail-label">处方号</span>
              <strong>{{ result.prescription.prescriptionNo }}</strong>
            </article>
            <article class="detail-card">
              <span class="detail-label">状态</span>
              <strong>{{ result.prescription.status }}</strong>
            </article>
            <article class="detail-card">
              <span class="detail-label">药味数</span>
              <strong>{{ result.prescription.totalHerbCount || '--' }}</strong>
            </article>
            <article class="detail-card">
              <span class="detail-label">风险等级</span>
              <strong>{{ result.prescription.riskLevel || '--' }}</strong>
            </article>
          </div>
          <p class="secondary-text">
            {{ result.prescription.auditSummary || '当前处方已生成，正在等待人工进一步处理。' }}
          </p>
        </template>
        <p v-else>后台暂未生成处方草稿，请稍后刷新结果页查看。</p>
      </div>

      <div v-if="result.cautions?.length" class="result-panel">
        <h3>风险提示</h3>
        <ul class="warning-list">
          <li v-for="item in result.cautions" :key="item">{{ item }}</li>
        </ul>
      </div>

      <div v-if="result.disclaimer" class="result-panel">
        <h3>免责声明</h3>
        <p>{{ result.disclaimer }}</p>
      </div>

      <div class="result-footer" :class="{ urgent: result.emergencyFlag === 1 }">
        <strong>{{ result.emergencyFlag === 1 ? '已标记为急症' : '未标记急症' }}</strong>
        <span>提交时间：{{ result.submittedAt }}</span>
      </div>
    </section>
  </div>
</template>
