<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppDialog from '../components/AppDialog.vue'
import {
  createConsultation,
  fetchConsultationDetail,
  fetchConsultations,
  generatePrescriptionDraftFromConsultation,
  updateConsultation,
} from '../api/business'
import { hasPermission } from '../store/auth'

const router = useRouter()

const loading = ref(true)
const saving = ref(false)
const generatingDraft = ref(false)
const errorMessage = ref('')
const flowMessage = ref('')
const consultations = ref([])

const editDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const editingId = ref(null)
const detail = ref(null)
const detailLoading = ref(false)

const filters = reactive({
  patientId: '',
  emergencyFlag: '',
  status: '',
})

const form = reactive(createDefaultForm())

async function loadConsultations() {
  loading.value = true
  errorMessage.value = ''

  const params = {
    patientId: filters.patientId || undefined,
    emergencyFlag: filters.emergencyFlag === '' ? undefined : Number(filters.emergencyFlag),
    status: filters.status || undefined,
  }

  try {
    consultations.value = await fetchConsultations(params)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '问诊记录加载失败'
  } finally {
    loading.value = false
  }
}

function openCreateDialog() {
  Object.assign(form, createDefaultForm())
  editingId.value = null
  editDialogVisible.value = true
}

async function openEditDialog(item) {
  try {
    const response = await fetchConsultationDetail(item.id)
    Object.assign(form, {
      patientId: response.patientId ?? '',
      chiefComplaint: response.chiefComplaint || '',
      symptomTags: response.symptomTags || '',
      tongueImageUrl: response.tongueImageUrl || '',
      pulseType: response.pulseType || '',
      aiSyndrome: response.aiSyndrome || '',
      aiTreatmentPrinciple: response.aiTreatmentPrinciple || '',
      aiConfidence: response.aiConfidence ?? '',
      emergencyFlag: response.emergencyFlag ?? 0,
      status: response.status || 'DRAFT',
    })
    editingId.value = item.id
    editDialogVisible.value = true
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '问诊详情加载失败'
  }
}

async function openDetailDialog(item) {
  detailLoading.value = true
  detailDialogVisible.value = true
  detail.value = null
  flowMessage.value = ''
  errorMessage.value = ''

  try {
    detail.value = await fetchConsultationDetail(item.id)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '问诊详情加载失败'
  } finally {
    detailLoading.value = false
  }
}

async function submitForm() {
  saving.value = true
  errorMessage.value = ''

  const payload = {
    ...form,
    patientId: Number(form.patientId),
    emergencyFlag: Number(form.emergencyFlag),
    aiConfidence: form.aiConfidence === '' ? null : Number(form.aiConfidence),
  }

  try {
    if (editingId.value) {
      await updateConsultation(editingId.value, payload)
    } else {
      await createConsultation(payload)
    }
    editDialogVisible.value = false
    await loadConsultations()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '问诊记录保存失败'
  } finally {
    saving.value = false
  }
}

async function generateDraft() {
  if (!detail.value) {
    return
  }

  generatingDraft.value = true
  errorMessage.value = ''
  flowMessage.value = ''

  try {
    const result = await generatePrescriptionDraftFromConsultation(detail.value.id)
    flowMessage.value = result.message || '处方草稿已生成'
    detailDialogVisible.value = false
    await router.push({
      name: 'prescriptions',
      query: { openId: String(result.prescriptionId) },
    })
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '处方草稿生成失败'
  } finally {
    generatingDraft.value = false
  }
}

onMounted(loadConsultations)

function createDefaultForm() {
  return {
    patientId: '',
    chiefComplaint: '',
    symptomTags: '',
    tongueImageUrl: '',
    pulseType: '',
    aiSyndrome: '',
    aiTreatmentPrinciple: '',
    aiConfidence: '',
    emergencyFlag: 0,
    status: 'DRAFT',
  }
}
</script>

<template>
  <section class="surface-card">
    <div class="section-head">
      <div>
        <p class="section-eyebrow">Consultations</p>
        <h3>问诊记录</h3>
      </div>
      <div class="action-row">
        <button
          v-if="hasPermission('consultation:edit')"
          class="primary-button"
          type="button"
          @click="openCreateDialog"
        >
          新增问诊
        </button>
        <button class="ghost-button" type="button" @click="loadConsultations">刷新</button>
      </div>
    </div>

    <div class="filter-grid">
      <label class="field">
        <span>患者ID</span>
        <input v-model.trim="filters.patientId" type="text" placeholder="输入患者ID" />
      </label>
      <label class="field">
        <span>急症标记</span>
        <select v-model="filters.emergencyFlag" class="select-field">
          <option value="">全部</option>
          <option value="0">否</option>
          <option value="1">是</option>
        </select>
      </label>
      <label class="field">
        <span>状态</span>
        <select v-model="filters.status" class="select-field">
          <option value="">全部</option>
          <option value="DRAFT">DRAFT</option>
          <option value="ANALYZED">ANALYZED</option>
          <option value="ARCHIVED">ARCHIVED</option>
        </select>
      </label>
      <button class="primary-button filter-button" type="button" @click="loadConsultations">查询</button>
    </div>

    <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>
    <p v-if="flowMessage" class="success-banner">{{ flowMessage }}</p>
    <p v-else-if="loading" class="muted-text">正在加载问诊记录...</p>

    <div v-if="!loading" class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>患者</th>
            <th>主诉</th>
            <th>AI 证型</th>
            <th>置信度</th>
            <th>急症</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in consultations" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.patientName || `#${item.patientId}` }}</td>
            <td>{{ item.chiefComplaint }}</td>
            <td>{{ item.aiSyndrome || '--' }}</td>
            <td>{{ item.aiConfidence || '--' }}</td>
            <td>
              <span class="status-badge" :class="{ danger: item.emergencyFlag === 1 }">
                {{ item.emergencyFlag === 1 ? '是' : '否' }}
              </span>
            </td>
            <td>
              <div class="inline-actions">
                <button class="ghost-button compact-button" type="button" @click="openDetailDialog(item)">详情</button>
                <button
                  v-if="hasPermission('consultation:edit')"
                  class="ghost-button compact-button"
                  type="button"
                  @click="openEditDialog(item)"
                >
                  编辑
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>

  <AppDialog :visible="editDialogVisible" :title="editingId ? `编辑问诊 #${editingId}` : '新增问诊'" width="920px" @close="editDialogVisible = false">
    <form class="editor-grid" @submit.prevent="submitForm">
      <label class="field">
        <span>患者ID</span>
        <input v-model="form.patientId" type="number" min="1" />
      </label>
      <label class="field">
        <span>脉象类型</span>
        <input v-model.trim="form.pulseType" type="text" />
      </label>
      <label class="field">
        <span>AI 证型</span>
        <input v-model.trim="form.aiSyndrome" type="text" />
      </label>
      <label class="field">
        <span>AI 治则</span>
        <input v-model.trim="form.aiTreatmentPrinciple" type="text" />
      </label>
      <label class="field">
        <span>置信度</span>
        <input v-model="form.aiConfidence" type="number" min="0" max="100" step="0.1" />
      </label>
      <label class="field">
        <span>急症标记</span>
        <select v-model="form.emergencyFlag" class="select-field">
          <option :value="0">否</option>
          <option :value="1">是</option>
        </select>
      </label>
      <label class="field">
        <span>状态</span>
        <select v-model="form.status" class="select-field">
          <option value="DRAFT">DRAFT</option>
          <option value="ANALYZED">ANALYZED</option>
          <option value="ARCHIVED">ARCHIVED</option>
        </select>
      </label>
      <div class="field"></div>
      <label class="field field-span-2">
        <span>主诉</span>
        <textarea v-model.trim="form.chiefComplaint" class="textarea-field" rows="3" />
      </label>
      <label class="field field-span-2">
        <span>症状标签</span>
        <textarea v-model.trim="form.symptomTags" class="textarea-field" rows="3" />
      </label>
      <label class="field field-span-2">
        <span>舌象图片地址</span>
        <input v-model.trim="form.tongueImageUrl" type="text" />
      </label>
      <div class="dialog-actions field-span-2">
        <button class="ghost-button" type="button" @click="editDialogVisible = false">取消</button>
        <button class="primary-button" :disabled="saving" type="submit">
          {{ saving ? '保存中...' : '保存问诊' }}
        </button>
      </div>
    </form>
  </AppDialog>

  <AppDialog :visible="detailDialogVisible" :title="detail ? `问诊详情 #${detail.id}` : '问诊详情'" width="960px" @close="detailDialogVisible = false">
    <p v-if="detailLoading" class="muted-text">正在加载问诊详情...</p>

    <template v-else-if="detail">
      <div class="detail-grid">
        <article class="detail-card">
          <span class="detail-label">患者</span>
          <strong>{{ detail.patientName || `#${detail.patientId}` }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">状态</span>
          <strong>{{ detail.status }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">脉象</span>
          <strong>{{ detail.pulseType || '--' }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">急症标记</span>
          <strong>{{ detail.emergencyFlag === 1 ? '是' : '否' }}</strong>
        </article>
      </div>

      <section class="subsection">
        <h4>主诉</h4>
        <p class="muted-text">{{ detail.chiefComplaint || '--' }}</p>
      </section>

      <section class="subsection">
        <h4>症状标签</h4>
        <p class="muted-text">{{ detail.symptomTags || '--' }}</p>
      </section>

      <section v-if="detail.analysis" class="subsection">
        <div class="section-head compact-head">
          <div>
            <h4>AI 辨证结果</h4>
          </div>
          <button
            v-if="hasPermission('prescription:review')"
            class="primary-button compact-action"
            type="button"
            :disabled="generatingDraft"
            @click="generateDraft"
          >
            {{ generatingDraft ? '生成中...' : '生成处方草稿' }}
          </button>
        </div>

        <div class="detail-grid">
          <article class="detail-card">
            <span class="detail-label">提供商</span>
            <strong>{{ detail.analysis.provider }}</strong>
          </article>
          <article class="detail-card">
            <span class="detail-label">模型</span>
            <strong>{{ detail.analysis.modelName }}</strong>
          </article>
          <article class="detail-card">
            <span class="detail-label">证型</span>
            <strong>{{ detail.analysis.syndrome || '--' }}</strong>
          </article>
          <article class="detail-card">
            <span class="detail-label">置信度</span>
            <strong>{{ detail.analysis.confidence || '--' }}</strong>
          </article>
        </div>

        <div class="sub-blocks">
          <article class="review-card">
            <strong>治则</strong>
            <p>{{ detail.analysis.treatmentPrinciple || '--' }}</p>
          </article>
          <article class="review-card">
            <strong>推荐方</strong>
            <p>{{ detail.analysis.recommendedFormulaName || '--' }}</p>
            <span>{{ detail.analysis.formulaSummary || '暂无推荐方说明' }}</span>
          </article>
          <article class="review-card">
            <strong>煎服方法</strong>
            <p>{{ detail.analysis.decoctionMethod || '--' }}</p>
            <span>{{ detail.analysis.medicationAdvice || '暂无服药建议' }}</span>
          </article>
        </div>

        <div class="subsection">
          <h4>推荐药材</h4>
          <div v-if="detail.analysis.herbs?.length" class="analysis-grid">
            <article v-for="item in detail.analysis.herbs" :key="`${item.name}-${item.dosageG}`" class="review-card">
              <strong>{{ item.name }} {{ item.dosageG }}g</strong>
              <p>{{ item.effect || '暂无作用说明' }}</p>
              <span>{{ item.caution || '无特别提示' }}</span>
            </article>
          </div>
          <p v-else class="muted-text">暂无推荐药材。</p>
        </div>

        <div class="subsection">
          <h4>风险提示</h4>
          <ul v-if="detail.analysis.cautions?.length" class="warning-list">
            <li v-for="item in detail.analysis.cautions" :key="item">{{ item }}</li>
          </ul>
          <p v-else class="muted-text">暂无风险提示。</p>
        </div>

        <div v-if="detail.analysis.disclaimer" class="subsection">
          <h4>免责声明</h4>
          <p class="muted-text">{{ detail.analysis.disclaimer }}</p>
        </div>
      </section>

      <section v-else class="subsection">
        <h4>AI 辨证结果</h4>
        <p class="muted-text">当前未保存完整的 AI 分析结果。</p>
      </section>
    </template>
  </AppDialog>
</template>
