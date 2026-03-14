<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '../components/AppDialog.vue'
import { createPatient, fetchPatients, updatePatient } from '../api/business'
import { hasPermission } from '../store/auth'

const loading = ref(true)
const saving = ref(false)
const errorMessage = ref('')
const patients = ref([])
const dialogVisible = ref(false)
const editingId = ref(null)

const filters = reactive({
  name: '',
  phone: '',
  status: 'ACTIVE',
})

const form = reactive(createDefaultForm())

async function loadPatients() {
  loading.value = true
  errorMessage.value = ''

  try {
    patients.value = await fetchPatients(filters)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '患者列表加载失败'
  } finally {
    loading.value = false
  }
}

function openCreateDialog() {
  Object.assign(form, createDefaultForm())
  editingId.value = null
  dialogVisible.value = true
}

function openEditDialog(patient) {
  Object.assign(form, {
    name: patient.name || '',
    gender: patient.gender ?? 1,
    age: patient.age ?? '',
    phone: patient.phone || '',
    constitutionType: patient.constitutionType || '',
    pregnancyStatus: patient.pregnancyStatus ?? 0,
    allergyHistory: patient.allergyHistory || '',
    currentMedications: patient.currentMedications || '',
    remark: patient.remark || '',
    status: patient.status || 'ACTIVE',
  })
  editingId.value = patient.id
  dialogVisible.value = true
}

async function submitForm() {
  saving.value = true
  errorMessage.value = ''

  const payload = {
    ...form,
    age: Number(form.age),
    gender: Number(form.gender),
    pregnancyStatus: Number(form.pregnancyStatus),
  }

  try {
    if (editingId.value) {
      await updatePatient(editingId.value, payload)
    } else {
      await createPatient(payload)
    }
    dialogVisible.value = false
    await loadPatients()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '患者保存失败'
  } finally {
    saving.value = false
  }
}

onMounted(loadPatients)

function createDefaultForm() {
  return {
    name: '',
    gender: 1,
    age: '',
    phone: '',
    constitutionType: '',
    pregnancyStatus: 0,
    allergyHistory: '',
    currentMedications: '',
    remark: '',
    status: 'ACTIVE',
  }
}
</script>

<template>
  <section class="surface-card">
    <div class="section-head">
      <div>
        <p class="section-eyebrow">Patients</p>
        <h3>患者档案</h3>
      </div>
      <div class="action-row">
        <button v-if="hasPermission('patient:edit')" class="primary-button" type="button" @click="openCreateDialog">
          新增患者
        </button>
        <button class="ghost-button" type="button" @click="loadPatients">刷新</button>
      </div>
    </div>

    <div class="filter-grid">
      <label class="field">
        <span>患者姓名</span>
        <input v-model.trim="filters.name" type="text" placeholder="输入患者姓名" />
      </label>
      <label class="field">
        <span>手机号</span>
        <input v-model.trim="filters.phone" type="text" placeholder="输入手机号" />
      </label>
      <label class="field">
        <span>状态</span>
        <select v-model="filters.status" class="select-field">
          <option value="">全部</option>
          <option value="ACTIVE">ACTIVE</option>
          <option value="DISABLED">DISABLED</option>
        </select>
      </label>
      <button class="primary-button filter-button" type="button" @click="loadPatients">查询</button>
    </div>

    <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>
    <p v-else-if="loading" class="muted-text">正在加载患者档案...</p>

    <div v-else class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>姓名</th>
            <th>年龄/性别</th>
            <th>手机号</th>
            <th>体质</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="patient in patients" :key="patient.id">
            <td>{{ patient.id }}</td>
            <td>{{ patient.name }}</td>
            <td>{{ patient.age }} / {{ patient.gender }}</td>
            <td>{{ patient.phone || '--' }}</td>
            <td>{{ patient.constitutionType || '--' }}</td>
            <td><span class="status-badge">{{ patient.status }}</span></td>
            <td>
              <button
                v-if="hasPermission('patient:edit')"
                class="ghost-button compact-button"
                type="button"
                @click="openEditDialog(patient)"
              >
                编辑
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>

  <AppDialog :visible="dialogVisible" :title="editingId ? `编辑患者 #${editingId}` : '新增患者'" width="860px" @close="dialogVisible = false">
    <form class="editor-grid" @submit.prevent="submitForm">
      <label class="field">
        <span>姓名</span>
        <input v-model.trim="form.name" type="text" />
      </label>
      <label class="field">
        <span>性别</span>
        <select v-model="form.gender" class="select-field">
          <option :value="1">男</option>
          <option :value="2">女</option>
          <option :value="0">未知</option>
        </select>
      </label>
      <label class="field">
        <span>年龄</span>
        <input v-model="form.age" type="number" min="0" />
      </label>
      <label class="field">
        <span>手机号</span>
        <input v-model.trim="form.phone" type="text" />
      </label>
      <label class="field">
        <span>体质类型</span>
        <input v-model.trim="form.constitutionType" type="text" />
      </label>
      <label class="field">
        <span>妊娠状态</span>
        <select v-model="form.pregnancyStatus" class="select-field">
          <option :value="0">否</option>
          <option :value="1">是</option>
          <option :value="2">未知</option>
        </select>
      </label>
      <label class="field">
        <span>状态</span>
        <select v-model="form.status" class="select-field">
          <option value="ACTIVE">ACTIVE</option>
          <option value="DISABLED">DISABLED</option>
        </select>
      </label>
      <div class="field"></div>
      <label class="field field-span-2">
        <span>过敏史</span>
        <textarea v-model.trim="form.allergyHistory" class="textarea-field" rows="3" />
      </label>
      <label class="field field-span-2">
        <span>当前用药</span>
        <textarea v-model.trim="form.currentMedications" class="textarea-field" rows="3" />
      </label>
      <label class="field field-span-2">
        <span>备注</span>
        <textarea v-model.trim="form.remark" class="textarea-field" rows="3" />
      </label>
      <div class="dialog-actions field-span-2">
        <button class="ghost-button" type="button" @click="dialogVisible = false">取消</button>
        <button class="primary-button" :disabled="saving" type="submit">
          {{ saving ? '保存中...' : '保存患者' }}
        </button>
      </div>
    </form>
  </AppDialog>
</template>
