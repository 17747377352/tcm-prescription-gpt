<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppDialog from '../components/AppDialog.vue'
import {
  fetchHerbs,
  fetchPrescriptionDetail,
  fetchPrescriptions,
  reviewPrescription,
  updatePrescriptionDraft,
} from '../api/business'
import { authState, hasPermission } from '../store/auth'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const detailLoading = ref(false)
const reviewSaving = ref(false)
const draftSaving = ref(false)
const errorMessage = ref('')
const flowMessage = ref('')
const prescriptions = ref([])
const detailDialogVisible = ref(false)
const detail = ref(null)
const herbOptions = ref([])
const editingDraft = ref(false)

const filters = reactive({
  patientId: '',
  sourceType: '',
  status: '',
})

const reviewForm = reactive({
  reviewType: 'PHARMACIST',
  safetyScore: 90,
  rationalityScore: 90,
  effectivenessScore: 88,
  personalizationScore: 86,
  conclusion: '',
  riskAlerts: '',
  evidenceRefs: '',
})

const draftForm = reactive(createDraftForm())

async function loadPrescriptions() {
  loading.value = true
  errorMessage.value = ''

  const params = {
    patientId: filters.patientId || undefined,
    sourceType: filters.sourceType || undefined,
    status: filters.status || undefined,
  }

  try {
    prescriptions.value = await fetchPrescriptions(params)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '处方记录加载失败'
  } finally {
    loading.value = false
  }
}

async function ensureHerbOptions() {
  if (herbOptions.value.length) {
    return
  }
  herbOptions.value = await fetchHerbs({ status: 'ACTIVE' })
}

async function openDetailDialog(id) {
  detailDialogVisible.value = true
  detailLoading.value = true
  editingDraft.value = false
  errorMessage.value = ''

  try {
    detail.value = await fetchPrescriptionDetail(id)
    hydrateDraftForm(detail.value)
    reviewForm.conclusion = detail.value.auditSummary || ''
    reviewForm.riskAlerts = ''
    reviewForm.evidenceRefs = ''
    if (detail.value.status === 'DRAFT') {
      await ensureHerbOptions()
    }
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '处方详情加载失败'
  } finally {
    detailLoading.value = false
  }
}

function startEditDraft() {
  if (!detail.value) {
    return
  }
  hydrateDraftForm(detail.value)
  editingDraft.value = true
}

function cancelEditDraft() {
  if (!detail.value) {
    editingDraft.value = false
    return
  }
  hydrateDraftForm(detail.value)
  editingDraft.value = false
}

function addDraftItem() {
  draftForm.items.push({
    herbId: '',
    dosageG: 6,
    roleType: '',
    decoctionSequence: draftForm.items.length + 1,
    notes: '',
  })
}

function removeDraftItem(index) {
  draftForm.items.splice(index, 1)
  normalizeItemSequence()
}

function normalizeItemSequence() {
  draftForm.items.forEach((item, index) => {
    item.decoctionSequence = index + 1
  })
}

async function saveDraft() {
  if (!detail.value) {
    return
  }

  draftSaving.value = true
  errorMessage.value = ''

  const payload = {
    syndrome: draftForm.syndrome,
    treatmentPrinciple: draftForm.treatmentPrinciple,
    riskLevel: draftForm.riskLevel,
    auditSummary: draftForm.auditSummary,
    decoctionMethod: draftForm.decoctionMethod,
    medicationAdvice: draftForm.medicationAdvice,
    items: draftForm.items.map((item, index) => ({
      herbId: Number(item.herbId),
      dosageG: Number(item.dosageG),
      roleType: item.roleType || null,
      decoctionSequence: item.decoctionSequence || index + 1,
      notes: item.notes || null,
    })),
  }

  try {
    await updatePrescriptionDraft(detail.value.id, payload)
    detail.value = await fetchPrescriptionDetail(detail.value.id)
    hydrateDraftForm(detail.value)
    editingDraft.value = false
    flowMessage.value = '处方草稿已更新'
    await loadPrescriptions()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '处方草稿更新失败'
  } finally {
    draftSaving.value = false
  }
}

async function submitReview() {
  if (!detail.value) {
    return
  }

  reviewSaving.value = true
  errorMessage.value = ''

  const payload = {
    ...reviewForm,
    reviewerId: authState.user?.userId,
  }

  try {
    await reviewPrescription(detail.value.id, payload)
    detail.value = await fetchPrescriptionDetail(detail.value.id)
    flowMessage.value = '处方审核已提交'
    await loadPrescriptions()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '处方审核失败'
  } finally {
    reviewSaving.value = false
  }
}

async function openFromRouteQuery() {
  const openId = route.query.openId
  if (typeof openId !== 'string' || !openId) {
    return
  }
  await openDetailDialog(openId)
  flowMessage.value = '已打开新生成的处方草稿'
  router.replace({ name: 'prescriptions' })
}

onMounted(async () => {
  await loadPrescriptions()
  await openFromRouteQuery()
})

watch(
  () => route.query.openId,
  async (value) => {
    if (typeof value === 'string' && value) {
      await openDetailDialog(value)
      flowMessage.value = '已打开新生成的处方草稿'
      router.replace({ name: 'prescriptions' })
    }
  },
)

function createDraftForm() {
  return {
    syndrome: '',
    treatmentPrinciple: '',
    riskLevel: '',
    auditSummary: '',
    decoctionMethod: '',
    medicationAdvice: '',
    items: [],
  }
}

function hydrateDraftForm(prescription) {
  draftForm.syndrome = prescription?.syndrome || ''
  draftForm.treatmentPrinciple = prescription?.treatmentPrinciple || ''
  draftForm.riskLevel = prescription?.riskLevel || ''
  draftForm.auditSummary = prescription?.auditSummary || ''
  draftForm.decoctionMethod = prescription?.decoctionMethod || ''
  draftForm.medicationAdvice = prescription?.medicationAdvice || ''
  draftForm.items = (prescription?.items || []).map((item, index) => ({
    herbId: item.herbId,
    dosageG: item.dosageG,
    roleType: item.roleType || '',
    decoctionSequence: item.decoctionSequence || index + 1,
    notes: item.notes || '',
  }))
}
</script>

<template>
  <section class="surface-card">
    <div class="section-head">
      <div>
        <p class="section-eyebrow">Prescriptions</p>
        <h3>处方记录</h3>
      </div>
      <button class="ghost-button" type="button" @click="loadPrescriptions">刷新</button>
    </div>

    <div class="filter-grid">
      <label class="field">
        <span>患者ID</span>
        <input v-model.trim="filters.patientId" type="text" placeholder="输入患者ID" />
      </label>
      <label class="field">
        <span>处方来源</span>
        <select v-model="filters.sourceType" class="select-field">
          <option value="">全部</option>
          <option value="AI_RECOMMEND">AI_RECOMMEND</option>
          <option value="MANUAL">MANUAL</option>
        </select>
      </label>
      <label class="field">
        <span>状态</span>
        <select v-model="filters.status" class="select-field">
          <option value="">全部</option>
          <option value="DRAFT">DRAFT</option>
          <option value="REVIEWED">REVIEWED</option>
        </select>
      </label>
      <button class="primary-button filter-button" type="button" @click="loadPrescriptions">查询</button>
    </div>

    <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>
    <p v-if="flowMessage" class="success-banner">{{ flowMessage }}</p>
    <p v-else-if="loading" class="muted-text">正在加载处方记录...</p>

    <div v-if="!loading" class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>处方号</th>
            <th>患者</th>
            <th>来源</th>
            <th>证型</th>
            <th>药味数</th>
            <th>风险等级</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in prescriptions" :key="item.id">
            <td>
              <strong>{{ item.prescriptionNo }}</strong>
              <div class="table-subtext">{{ item.chiefComplaint || '--' }}</div>
            </td>
            <td>{{ item.patientName || `#${item.patientId}` }}</td>
            <td>{{ item.sourceType }}</td>
            <td>{{ item.syndrome || '--' }}</td>
            <td>{{ item.totalHerbCount }}</td>
            <td>{{ item.riskLevel || '--' }}</td>
            <td><span class="status-badge">{{ item.status }}</span></td>
            <td>
              <div class="inline-actions">
                <button class="ghost-button compact-button" type="button" @click="openDetailDialog(item.id)">详情</button>
                <button
                  v-if="hasPermission('prescription:review')"
                  class="ghost-button compact-button"
                  type="button"
                  @click="openDetailDialog(item.id)"
                >
                  审核
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>

  <AppDialog :visible="detailDialogVisible" :title="detail ? `处方详情 #${detail.id}` : '处方详情'" width="1040px" @close="detailDialogVisible = false">
    <p v-if="detailLoading" class="muted-text">正在加载处方详情...</p>

    <template v-else-if="detail">
      <div class="detail-grid">
        <article class="detail-card">
          <span class="detail-label">处方号</span>
          <strong>{{ detail.prescriptionNo }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">患者</span>
          <strong>{{ detail.patientName || `#${detail.patientId}` }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">状态</span>
          <strong>{{ detail.status }}</strong>
        </article>
        <article class="detail-card">
          <span class="detail-label">证型</span>
          <strong>{{ detail.syndrome || '--' }}</strong>
        </article>
      </div>

      <section v-if="editingDraft && detail.status === 'DRAFT'" class="subsection">
        <div class="section-head compact-head">
          <h4>编辑处方草稿</h4>
          <div class="action-row">
            <button class="ghost-button compact-button" type="button" @click="cancelEditDraft">取消</button>
            <button class="primary-button compact-action" :disabled="draftSaving" type="button" @click="saveDraft">
              {{ draftSaving ? '保存中...' : '保存草稿' }}
            </button>
          </div>
        </div>

        <form class="editor-grid" @submit.prevent="saveDraft">
          <label class="field">
            <span>证型</span>
            <input v-model.trim="draftForm.syndrome" type="text" />
          </label>
          <label class="field">
            <span>治则</span>
            <input v-model.trim="draftForm.treatmentPrinciple" type="text" />
          </label>
          <label class="field">
            <span>风险等级</span>
            <select v-model="draftForm.riskLevel" class="select-field">
              <option value="">--</option>
              <option value="LOW">LOW</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HIGH">HIGH</option>
            </select>
          </label>
          <label class="field">
            <span>审核摘要</span>
            <input v-model.trim="draftForm.auditSummary" type="text" />
          </label>
          <label class="field field-span-2">
            <span>煎煮方法</span>
            <textarea v-model.trim="draftForm.decoctionMethod" class="textarea-field" rows="3" />
          </label>
          <label class="field field-span-2">
            <span>服药建议</span>
            <textarea v-model.trim="draftForm.medicationAdvice" class="textarea-field" rows="3" />
          </label>

          <div class="field field-span-2">
            <div class="section-head compact-head">
              <h4>药味明细</h4>
              <button class="ghost-button compact-button" type="button" @click="addDraftItem">新增药味</button>
            </div>

            <div class="draft-item-list">
              <div v-for="(item, index) in draftForm.items" :key="`draft-${index}`" class="draft-item-card">
                <label class="field">
                  <span>药材</span>
                  <select v-model="item.herbId" class="select-field">
                    <option value="">请选择药材</option>
                    <option v-for="herb in herbOptions" :key="herb.id" :value="herb.id">
                      {{ herb.name }} ({{ herb.herbCode }})
                    </option>
                  </select>
                </label>
                <label class="field">
                  <span>剂量(g)</span>
                  <input v-model="item.dosageG" type="number" step="0.1" min="0.1" />
                </label>
                <label class="field">
                  <span>君臣佐使</span>
                  <input v-model.trim="item.roleType" type="text" placeholder="如 君 / 臣 / 佐 / 使" />
                </label>
                <label class="field">
                  <span>顺序</span>
                  <input v-model="item.decoctionSequence" type="number" min="1" />
                </label>
                <label class="field field-span-2">
                  <span>备注</span>
                  <textarea v-model.trim="item.notes" class="textarea-field" rows="2" />
                </label>
                <div class="dialog-actions field-span-2">
                  <button class="ghost-button compact-button" type="button" @click="removeDraftItem(index)">删除药味</button>
                </div>
              </div>
            </div>
          </div>
        </form>
      </section>

      <template v-else>
        <section class="subsection">
          <div class="section-head compact-head">
            <h4>处方明细</h4>
            <button
              v-if="detail.status === 'DRAFT' && hasPermission('prescription:review')"
              class="ghost-button compact-button"
              type="button"
              @click="startEditDraft"
            >
              编辑草稿
            </button>
          </div>
          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>药材</th>
                  <th>剂量(g)</th>
                  <th>君臣佐使</th>
                  <th>备注</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in detail.items || []" :key="item.id">
                  <td>{{ item.herbNameSnapshot }}</td>
                  <td>{{ item.dosageG }}</td>
                  <td>{{ item.roleType || '--' }}</td>
                  <td>{{ item.notes || '--' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section class="subsection">
          <h4>审核记录</h4>
          <div v-if="!(detail.reviews || []).length" class="muted-text">暂无审核记录</div>
          <div v-else class="review-list">
            <article v-for="review in detail.reviews" :key="review.id" class="review-card">
              <strong>{{ review.reviewType }}</strong>
              <span>安全 {{ review.safetyScore || '--' }} / 合理 {{ review.rationalityScore || '--' }}</span>
              <p>{{ review.conclusion || '--' }}</p>
            </article>
          </div>
        </section>

        <section v-if="detail.status === 'DRAFT' && hasPermission('prescription:review')" class="subsection">
          <h4>提交审核</h4>
          <form class="editor-grid" @submit.prevent="submitReview">
            <label class="field">
              <span>审核类型</span>
              <select v-model="reviewForm.reviewType" class="select-field">
                <option value="PHARMACIST">PHARMACIST</option>
                <option value="AI">AI</option>
              </select>
            </label>
            <label class="field">
              <span>安全性</span>
              <input v-model="reviewForm.safetyScore" type="number" min="0" max="100" />
            </label>
            <label class="field">
              <span>合理性</span>
              <input v-model="reviewForm.rationalityScore" type="number" min="0" max="100" />
            </label>
            <label class="field">
              <span>有效性</span>
              <input v-model="reviewForm.effectivenessScore" type="number" min="0" max="100" />
            </label>
            <label class="field">
              <span>个性化</span>
              <input v-model="reviewForm.personalizationScore" type="number" min="0" max="100" />
            </label>
            <div class="field"></div>
            <label class="field field-span-2">
              <span>审核结论</span>
              <textarea v-model.trim="reviewForm.conclusion" class="textarea-field" rows="3" />
            </label>
            <label class="field field-span-2">
              <span>风险提示</span>
              <textarea v-model.trim="reviewForm.riskAlerts" class="textarea-field" rows="3" />
            </label>
            <label class="field field-span-2">
              <span>证据引用</span>
              <textarea v-model.trim="reviewForm.evidenceRefs" class="textarea-field" rows="3" />
            </label>
            <div class="dialog-actions field-span-2">
              <button class="primary-button" :disabled="reviewSaving" type="submit">
                {{ reviewSaving ? '提交中...' : '提交审核' }}
              </button>
            </div>
          </form>
        </section>
      </template>
    </template>
  </AppDialog>
</template>
