<script setup>
import { reactive, ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  checkManualFormula,
  fetchPatientIntakeResult,
  fetchPublicHerbs,
  submitManualFormula,
} from '../api/intake'

const route = useRoute()

const loading = ref(true)
const errorMessage = ref('')
const result = ref(null)

const herbKeyword = ref('')
const herbLoading = ref(false)
const herbResults = ref([])
const composeChecking = ref(false)
const composeSubmitting = ref(false)
const composeMessage = ref('')
const composeCheck = ref(null)

const composeForm = reactive({
  items: [],
})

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

async function searchHerbs() {
  herbLoading.value = true
  try {
    herbResults.value = await fetchPublicHerbs({
      name: herbKeyword.value || undefined,
      status: 'ACTIVE',
    })
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '药材检索失败'
  } finally {
    herbLoading.value = false
  }
}

function addHerb(herb) {
  const exists = composeForm.items.some((item) => item.herbId === herb.id)
  if (exists) {
    composeMessage.value = `${herb.name} 已在自配清单中`
    return
  }
  composeForm.items.push({
    herbId: herb.id,
    herbName: herb.name,
    dosageG: herb.dosageMinG || 6,
    notes: '',
  })
  composeMessage.value = `${herb.name} 已加入自配清单`
}

function removeHerb(index) {
  composeForm.items.splice(index, 1)
}

async function checkComposeRisk() {
  if (!composeForm.items.length) {
    composeMessage.value = '请先添加至少一味药材'
    return
  }
  composeChecking.value = true
  composeMessage.value = ''
  try {
    composeCheck.value = await checkManualFormula(
      composeForm.items.map((item) => ({
        herbId: item.herbId,
        dosageG: Number(item.dosageG),
        notes: item.notes || null,
      })),
    )
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '组合检查失败'
  } finally {
    composeChecking.value = false
  }
}

async function submitCompose() {
  if (!result.value?.resultToken) {
    composeMessage.value = '当前结果令牌不存在，无法提交'
    return
  }
  if (!composeForm.items.length) {
    composeMessage.value = '请先添加至少一味药材'
    return
  }
  composeSubmitting.value = true
  composeMessage.value = ''
  try {
    const response = await submitManualFormula(result.value.resultToken, {
      items: composeForm.items.map((item) => ({
        herbId: item.herbId,
        dosageG: Number(item.dosageG),
        notes: item.notes || null,
      })),
    })
    composeMessage.value = `已提交自配审核：${response.reviewConclusion || '请查看下方最新状态'}`
    await loadResult()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '自配方案提交失败'
  } finally {
    composeSubmitting.value = false
  }
}

onMounted(async () => {
  await loadResult()
  await searchHerbs()
})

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

    <template v-else-if="result">
      <section class="result-card">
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
          <h3>AI 推荐处方草稿状态</h3>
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
          <p v-else>后台暂未生成 AI 推荐处方草稿，请稍后刷新结果页查看。</p>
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

      <section class="result-card">
        <div class="section-head">
          <div>
            <p class="section-eyebrow">Manual Mix</p>
            <h2>自行搭配中药材</h2>
          </div>
        </div>

        <div class="compose-grid">
          <div class="compose-panel">
            <div class="section-head compact-head">
              <h3>药材检索</h3>
              <button class="ghost-button compact-button" type="button" @click="searchHerbs">
                {{ herbLoading ? '检索中...' : '检索' }}
              </button>
            </div>
            <div class="field">
              <span>关键词</span>
              <input v-model.trim="herbKeyword" type="text" placeholder="输入药材名称" />
            </div>
            <div class="table-wrap compose-table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>药材</th>
                    <th>分类</th>
                    <th>剂量范围</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="herb in herbResults" :key="herb.id">
                    <td>{{ herb.name }}</td>
                    <td>{{ herb.categoryName || '--' }}</td>
                    <td>{{ herb.dosageMinG || '--' }} ~ {{ herb.dosageMaxG || '--' }}</td>
                    <td>
                      <button class="ghost-button compact-button" type="button" @click="addHerb(herb)">
                        添加
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <div class="compose-panel">
            <div class="section-head compact-head">
              <h3>自配清单</h3>
              <div class="action-row">
                <button class="ghost-button compact-button" type="button" @click="checkComposeRisk">
                  {{ composeChecking ? '检查中...' : '风险检查' }}
                </button>
                <button class="primary-button compact-action" type="button" @click="submitCompose">
                  {{ composeSubmitting ? '提交中...' : '提交审核' }}
                </button>
              </div>
            </div>

            <p v-if="composeMessage" class="success-banner">{{ composeMessage }}</p>

            <div v-if="composeForm.items.length" class="draft-item-list">
              <article v-for="(item, index) in composeForm.items" :key="`${item.herbId}-${index}`" class="draft-item-card">
                <strong>{{ item.herbName }}</strong>
                <div class="compose-form-row">
                  <label class="field">
                    <span>剂量(g)</span>
                    <input v-model="item.dosageG" type="number" step="0.1" min="0.1" />
                  </label>
                  <label class="field field-grow">
                    <span>备注</span>
                    <input v-model.trim="item.notes" type="text" placeholder="可选" />
                  </label>
                </div>
                <div class="dialog-actions">
                  <button class="ghost-button compact-button" type="button" @click="removeHerb(index)">删除</button>
                </div>
              </article>
            </div>
            <p v-else class="muted-text">先从左侧检索并添加药材。</p>

            <div v-if="composeCheck" class="result-panel">
              <h3>风险检查结果</h3>
              <p>综合风险等级：<strong>{{ composeCheck.riskLevel }}</strong></p>
              <ul v-if="composeCheck.warnings?.length" class="warning-list">
                <li v-for="(warning, index) in composeCheck.warnings" :key="`${warning.type}-${index}`">
                  [{{ warning.level }}] {{ warning.message }}
                </li>
              </ul>
              <p v-else>当前未检出明显风险。</p>
            </div>

            <div class="result-panel">
              <h3>我的自配方案状态</h3>
              <template v-if="result.manualPrescription">
                <div class="result-grid result-grid-secondary">
                  <article class="detail-card">
                    <span class="detail-label">处方号</span>
                    <strong>{{ result.manualPrescription.prescriptionNo }}</strong>
                  </article>
                  <article class="detail-card">
                    <span class="detail-label">状态</span>
                    <strong>{{ result.manualPrescription.status }}</strong>
                  </article>
                  <article class="detail-card">
                    <span class="detail-label">药味数</span>
                    <strong>{{ result.manualPrescription.totalHerbCount || '--' }}</strong>
                  </article>
                  <article class="detail-card">
                    <span class="detail-label">风险等级</span>
                    <strong>{{ result.manualPrescription.riskLevel || '--' }}</strong>
                  </article>
                </div>
                <p class="secondary-text">
                  {{ result.manualPrescription.latestReviewConclusion || result.manualPrescription.auditSummary || '已提交，等待进一步处理。' }}
                </p>
                <p v-if="result.manualPrescription.latestRiskAlerts" class="secondary-text">
                  风险提示：{{ result.manualPrescription.latestRiskAlerts }}
                </p>
              </template>
              <p v-else>你还没有提交自配方案。</p>
            </div>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>
