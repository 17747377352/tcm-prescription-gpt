<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '../components/AppDialog.vue'
import { createHerb, fetchHerbs, updateHerb } from '../api/business'
import { hasPermission } from '../store/auth'

const loading = ref(true)
const saving = ref(false)
const errorMessage = ref('')
const herbs = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const editingId = ref(null)

const filters = reactive({
  name: '',
  categoryName: '',
  status: 'ACTIVE',
})

const form = reactive(createDefaultForm())

async function loadHerbs() {
  loading.value = true
  errorMessage.value = ''

  try {
    herbs.value = await fetchHerbs(filters)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '药材列表加载失败'
  } finally {
    loading.value = false
  }
}

function openCreateDialog() {
  Object.assign(form, createDefaultForm())
  editingId.value = null
  dialogTitle.value = '新增药材'
  dialogVisible.value = true
}

function openEditDialog(herb) {
  Object.assign(form, {
    herbCode: herb.herbCode || '',
    name: herb.name || '',
    aliasName: herb.aliasName || '',
    pinyin: herb.pinyin || '',
    latinName: herb.latinName || '',
    categoryName: herb.categoryName || '',
    source: herb.source || '',
    processingSpec: herb.processingSpec || '',
    natureProperty: herb.natureProperty || '',
    flavor: herb.flavor || '',
    meridian: herb.meridian || '',
    efficacy: herb.efficacy || '',
    indications: herb.indications || '',
    usageGuidance: herb.usageGuidance || '',
    toxicityLevel: herb.toxicityLevel ?? 0,
    dosageMinG: herb.dosageMinG ?? '',
    dosageMaxG: herb.dosageMaxG ?? '',
    pregnancyContraindication: herb.pregnancyContraindication ?? 0,
    contraindicationNotes: herb.contraindicationNotes || '',
    status: herb.status || 'ACTIVE',
  })
  editingId.value = herb.id
  dialogTitle.value = `编辑药材 #${herb.id}`
  dialogVisible.value = true
}

async function submitForm() {
  saving.value = true
  errorMessage.value = ''

  const payload = {
    ...form,
    dosageMinG: form.dosageMinG === '' ? null : Number(form.dosageMinG),
    dosageMaxG: form.dosageMaxG === '' ? null : Number(form.dosageMaxG),
    toxicityLevel: Number(form.toxicityLevel),
    pregnancyContraindication: Number(form.pregnancyContraindication),
  }

  try {
    if (editingId.value) {
      await updateHerb(editingId.value, payload)
    } else {
      await createHerb(payload)
    }
    dialogVisible.value = false
    await loadHerbs()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '药材保存失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadHerbs)

function createDefaultForm() {
  return {
    herbCode: '',
    name: '',
    aliasName: '',
    pinyin: '',
    latinName: '',
    categoryName: '',
    source: '',
    processingSpec: '',
    natureProperty: '',
    flavor: '',
    meridian: '',
    efficacy: '',
    indications: '',
    usageGuidance: '',
    toxicityLevel: 0,
    dosageMinG: '',
    dosageMaxG: '',
    pregnancyContraindication: 0,
    contraindicationNotes: '',
    status: 'ACTIVE',
  }
}
</script>

<template>
  <section class="surface-card">
    <div class="section-head">
      <div>
        <p class="section-eyebrow">Herb Library</p>
        <h3>药材管理</h3>
      </div>
      <div class="action-row">
        <button v-if="hasPermission('herb:edit')" class="primary-button" type="button" @click="openCreateDialog">
          新增药材
        </button>
        <button class="ghost-button" type="button" @click="loadHerbs">刷新</button>
      </div>
    </div>

    <div class="filter-grid">
      <label class="field">
        <span>药材名称</span>
        <input v-model.trim="filters.name" type="text" placeholder="如 甘草 / 黄芪" />
      </label>
      <label class="field">
        <span>功效分类</span>
        <input v-model.trim="filters.categoryName" type="text" placeholder="如 补益 / 温里" />
      </label>
      <label class="field">
        <span>状态</span>
        <select v-model="filters.status" class="select-field">
          <option value="">全部</option>
          <option value="ACTIVE">ACTIVE</option>
          <option value="DISABLED">DISABLED</option>
        </select>
      </label>
      <button class="primary-button filter-button" type="button" @click="loadHerbs">查询</button>
    </div>

    <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>
    <p v-else-if="loading" class="muted-text">正在加载药材列表...</p>

    <div v-else class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>名称</th>
            <th>分类</th>
            <th>性味归经</th>
            <th>剂量范围(g)</th>
            <th>毒性</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="herb in herbs" :key="herb.id">
            <td>
              <strong>{{ herb.name }}</strong>
              <div class="table-subtext">{{ herb.herbCode }}</div>
            </td>
            <td>{{ herb.categoryName || '--' }}</td>
            <td>{{ [herb.natureProperty, herb.flavor, herb.meridian].filter(Boolean).join(' / ') || '--' }}</td>
            <td>{{ herb.dosageMinG || '--' }} ~ {{ herb.dosageMaxG || '--' }}</td>
            <td>{{ herb.toxicityLevel }}</td>
            <td><span class="status-badge">{{ herb.status }}</span></td>
            <td>
              <button
                v-if="hasPermission('herb:edit')"
                class="ghost-button compact-button"
                type="button"
                @click="openEditDialog(herb)"
              >
                编辑
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>

  <AppDialog :visible="dialogVisible" :title="dialogTitle" width="920px" @close="dialogVisible = false">
    <form class="editor-grid" @submit.prevent="submitForm">
      <label class="field">
        <span>药材编码</span>
        <input v-model.trim="form.herbCode" type="text" />
      </label>
      <label class="field">
        <span>药材名称</span>
        <input v-model.trim="form.name" type="text" />
      </label>
      <label class="field">
        <span>别名</span>
        <input v-model.trim="form.aliasName" type="text" />
      </label>
      <label class="field">
        <span>拼音</span>
        <input v-model.trim="form.pinyin" type="text" />
      </label>
      <label class="field">
        <span>分类</span>
        <input v-model.trim="form.categoryName" type="text" />
      </label>
      <label class="field">
        <span>来源</span>
        <input v-model.trim="form.source" type="text" />
      </label>
      <label class="field">
        <span>炮制规格</span>
        <input v-model.trim="form.processingSpec" type="text" />
      </label>
      <label class="field">
        <span>拉丁名</span>
        <input v-model.trim="form.latinName" type="text" />
      </label>
      <label class="field">
        <span>四气</span>
        <input v-model.trim="form.natureProperty" type="text" />
      </label>
      <label class="field">
        <span>五味</span>
        <input v-model.trim="form.flavor" type="text" />
      </label>
      <label class="field">
        <span>归经</span>
        <input v-model.trim="form.meridian" type="text" />
      </label>
      <label class="field">
        <span>毒性等级</span>
        <select v-model="form.toxicityLevel" class="select-field">
          <option :value="0">0</option>
          <option :value="1">1</option>
          <option :value="2">2</option>
          <option :value="3">3</option>
        </select>
      </label>
      <label class="field">
        <span>最小剂量(g)</span>
        <input v-model="form.dosageMinG" type="number" step="0.1" />
      </label>
      <label class="field">
        <span>最大剂量(g)</span>
        <input v-model="form.dosageMaxG" type="number" step="0.1" />
      </label>
      <label class="field">
        <span>妊娠禁忌</span>
        <select v-model="form.pregnancyContraindication" class="select-field">
          <option :value="0">否</option>
          <option :value="1">是</option>
        </select>
      </label>
      <label class="field">
        <span>状态</span>
        <select v-model="form.status" class="select-field">
          <option value="ACTIVE">ACTIVE</option>
          <option value="DISABLED">DISABLED</option>
        </select>
      </label>
      <label class="field field-span-2">
        <span>功效</span>
        <textarea v-model.trim="form.efficacy" class="textarea-field" rows="3" />
      </label>
      <label class="field field-span-2">
        <span>主治</span>
        <textarea v-model.trim="form.indications" class="textarea-field" rows="3" />
      </label>
      <label class="field field-span-2">
        <span>用法说明</span>
        <textarea v-model.trim="form.usageGuidance" class="textarea-field" rows="3" />
      </label>
      <label class="field field-span-2">
        <span>禁忌说明</span>
        <textarea v-model.trim="form.contraindicationNotes" class="textarea-field" rows="3" />
      </label>

      <div class="dialog-actions field-span-2">
        <button class="ghost-button" type="button" @click="dialogVisible = false">取消</button>
        <button class="primary-button" :disabled="saving" type="submit">
          {{ saving ? '保存中...' : '保存药材' }}
        </button>
      </div>
    </form>
  </AppDialog>
</template>
