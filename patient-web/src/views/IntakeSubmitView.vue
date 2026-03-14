<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { submitPatientIntake } from '../api/intake'

const router = useRouter()
const submitting = ref(false)
const errorMessage = ref('')

const form = reactive({
  patientName: '',
  gender: 1,
  age: '',
  phone: '',
  constitutionType: '',
  pregnancyStatus: 0,
  allergyHistory: '',
  currentMedications: '',
  remark: '',
  chiefComplaint: '',
  symptomTags: '',
  tongueImageUrl: '',
  pulseType: '',
  emergencyFlag: 0,
})

const summaryTags = computed(() => {
  return [
    form.constitutionType && `体质：${form.constitutionType}`,
    form.pulseType && `脉象：${form.pulseType}`,
    form.symptomTags && `症状标签：${form.symptomTags}`,
  ].filter(Boolean)
})

async function handleSubmit() {
  submitting.value = true
  errorMessage.value = ''

  const payload = {
    ...form,
    age: Number(form.age),
    gender: Number(form.gender),
    pregnancyStatus: Number(form.pregnancyStatus),
    emergencyFlag: Number(form.emergencyFlag),
  }

  try {
    const result = await submitPatientIntake(payload)
    await router.push({ name: 'intake-result', params: { token: result.resultToken } })
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '提交失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page-shell">
    <div class="top-bar">
      <span class="brand-mark">TCM Intake</span>
      <span class="top-note">提交后会跳转到独立结果页</span>
    </div>

    <section class="hero-card">
      <div class="hero-copy">
        <p class="eyebrow">Patient Intake</p>
        <h1>中药智能问诊提交</h1>
        <p class="lead">
          当前版本已打通患者建档、问诊入库和 AI 辨证流程。提交成功后会进入独立结果页。
        </p>

        <div class="hero-tags">
          <span>患者建档</span>
          <span>问诊入库</span>
          <span>Kimi 辨证</span>
        </div>
      </div>

      <div class="hero-side">
        <div class="stat-card">
          <span>流程</span>
          <strong>提交 -> 结果页</strong>
        </div>
        <div class="stat-card">
          <span>结果查看</span>
          <strong>独立路由</strong>
        </div>
      </div>
    </section>

    <section class="form-card">
      <div class="section-head">
        <div>
          <p class="section-eyebrow">Step 1</p>
          <h2>填写患者信息与症状</h2>
        </div>
      </div>

      <form class="intake-grid" @submit.prevent="handleSubmit">
        <label class="field">
          <span>姓名</span>
          <input v-model.trim="form.patientName" type="text" placeholder="请输入姓名" />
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
          <input v-model="form.age" type="number" min="0" placeholder="请输入年龄" />
        </label>

        <label class="field">
          <span>手机号</span>
          <input v-model.trim="form.phone" type="text" placeholder="选填" />
        </label>

        <label class="field">
          <span>体质类型</span>
          <input v-model.trim="form.constitutionType" type="text" placeholder="如 气虚质 / 阳虚质" />
        </label>

        <label class="field">
          <span>妊娠状态</span>
          <select v-model="form.pregnancyStatus" class="select-field">
            <option :value="0">否</option>
            <option :value="1">是</option>
            <option :value="2">未知</option>
          </select>
        </label>

        <label class="field field-span-2">
          <span>过敏史</span>
          <textarea v-model.trim="form.allergyHistory" class="textarea-field" rows="3" />
        </label>

        <label class="field field-span-2">
          <span>当前用药</span>
          <textarea v-model.trim="form.currentMedications" class="textarea-field" rows="3" />
        </label>

        <label class="field field-span-2">
          <span>主诉</span>
          <textarea
            v-model.trim="form.chiefComplaint"
            class="textarea-field"
            rows="4"
            placeholder="请描述主要症状，例如：失眠多梦、心悸健忘、食欲差"
          ></textarea>
        </label>

        <label class="field field-span-2">
          <span>症状标签</span>
          <input v-model.trim="form.symptomTags" type="text" placeholder="多个关键词可用逗号分隔" />
        </label>

        <label class="field">
          <span>舌象图片地址</span>
          <input v-model.trim="form.tongueImageUrl" type="text" placeholder="当前为图片地址预留" />
        </label>

        <label class="field">
          <span>脉象类型</span>
          <input v-model.trim="form.pulseType" type="text" placeholder="如 弦脉 / 细脉 / 滑脉" />
        </label>

        <label class="field">
          <span>急症标记</span>
          <select v-model="form.emergencyFlag" class="select-field">
            <option :value="0">否</option>
            <option :value="1">是</option>
          </select>
        </label>

        <label class="field field-span-2">
          <span>备注</span>
          <textarea v-model.trim="form.remark" class="textarea-field" rows="3" />
        </label>

        <div class="preview-card field-span-2">
          <p class="section-eyebrow">Preview</p>
          <h3>提交摘要</h3>
          <p class="preview-text">{{ form.chiefComplaint || '请先填写主诉' }}</p>
          <div class="preview-tags">
            <span v-for="tag in summaryTags" :key="tag">{{ tag }}</span>
            <span v-if="!summaryTags.length">补充体质、脉象或症状标签后会显示在这里</span>
          </div>
        </div>

        <p v-if="errorMessage" class="form-error field-span-2">{{ errorMessage }}</p>

        <div class="submit-row field-span-2">
          <button class="primary-button" :disabled="submitting" type="submit">
            {{ submitting ? '提交中...' : '提交问诊' }}
          </button>
        </div>
      </form>
    </section>
  </div>
</template>
