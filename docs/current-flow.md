# Current Flow

本文档描述当前仓库里已经打通的真实业务流程，基于当前代码实现，而不是规划态文档。

## 1. 角色与端

- `patient-web`
  患者提交资料、查看 AI 辨证结果、查看处方草稿状态
- `admin-web`
  管理员查看问诊、查看 AI 结果、生成处方草稿、编辑草稿、提交审核
- `backend-service`
  负责建档、问诊入库、Kimi 辨证、JWT 管理端鉴权、处方草稿生成与审核

## 2. 当前闭环流程

### Step 1. 患者提交问诊

入口：

- `patient-web/src/views/IntakeSubmitView.vue`

调用接口：

- `POST /api/patient-intake/submit`

提交内容包含：

- 患者基本信息
- 体质、过敏史、当前用药
- 主诉
- 症状标签
- 脉象
- 舌象图片地址预留
- 急症标记

后端处理：

1. 创建 `patient_profile`
2. 创建 `consultation_record`
3. 生成 `result_token`
4. 调用 `Kimi K2.5`
5. 回写问诊表基础 AI 字段
6. 持久化完整 AI 分析结果到 `consultation_analysis_result`
7. 返回 `resultToken`

核心代码：

- `backend-service/src/main/java/com/tcm/backend/modules/intake/service/impl/PatientIntakeServiceImpl.java`

### Step 2. 患者查看独立结果页

入口：

- `patient-web/src/views/IntakeResultView.vue`

路由：

- `/result/:token`

调用接口：

- `GET /api/patient-intake/result/{resultToken}`

当前页面可展示：

- 问诊状态
- AI 证型
- 治则
- 推荐方
- 推荐药材与剂量
- 煎服建议
- 风险提示
- 免责声明
- 是否已生成处方草稿
- 草稿当前状态

核心代码：

- `backend-service/src/main/java/com/tcm/backend/modules/intake/controller/PatientIntakeController.java`
- `backend-service/src/main/java/com/tcm/backend/modules/intake/service/impl/PatientIntakeServiceImpl.java`

### Step 3. 管理端查看问诊和 AI 结果

入口：

- `admin-web/src/views/ConsultationsView.vue`

管理端先登录：

- `POST /api/admin/auth/login`

问诊列表接口：

- `GET /api/consultations`

问诊详情接口：

- `GET /api/consultations/{id}`

当前详情弹窗可查看：

- 主诉
- 症状标签
- AI 证型、治则、置信度
- 推荐方
- 推荐药材列表
- 风险提示
- 免责声明

### Step 4. 管理端一键生成处方草稿

入口：

- 问诊详情弹窗中的“生成处方草稿”按钮

调用接口：

- `POST /api/prescriptions/generate-from-consultation/{consultationId}`

后端处理逻辑：

1. 读取问诊详情和 `consultation_analysis_result`
2. 判断是否已经存在该问诊对应的 `AI_RECOMMEND` 草稿
3. 若存在，直接返回已有草稿
4. 若不存在，则根据 AI 推荐药材生成新草稿
5. 若某个 AI 推荐药材不在药材库中，则自动创建一个 `DRAFT` 状态占位药材

生成结果：

- `prescription`
- `prescription_item`

核心代码：

- `backend-service/src/main/java/com/tcm/backend/modules/prescription/service/impl/PrescriptionServiceImpl.java`
- `backend-service/src/main/java/com/tcm/backend/modules/herb/service/impl/HerbServiceImpl.java`

### Step 5. 管理端编辑处方草稿

入口：

- `admin-web/src/views/PrescriptionsView.vue`

处方列表接口：

- `GET /api/prescriptions`

处方详情接口：

- `GET /api/prescriptions/{id}`

草稿更新接口：

- `PUT /api/prescriptions/{id}/draft`

当前可编辑内容：

- 证型
- 治则
- 风险等级
- 审核摘要
- 煎煮方法
- 服药建议
- 药味明细
  - 药材
  - 剂量
  - 君臣佐使
  - 顺序
  - 备注

限制：

- 只有 `DRAFT` 状态的处方允许编辑
- 保存时会整体替换处方明细

### Step 6. 管理端审核处方

入口：

- 处方详情弹窗中的“提交审核”

调用接口：

- `POST /api/prescriptions/{id}/reviews`

后端处理：

1. 新增 `prescription_review`
2. 更新 `prescription.status = REVIEWED`
3. 更新 `prescription.audit_summary`

患者结果页会在刷新后看到：

- 是否已有处方草稿
- 草稿当前是否已审核
- 审核摘要

## 3. 当前数据库主表

- `patient_profile`
- `consultation_record`
- `consultation_analysis_result`
- `herb`
- `herb_pair_contraindication`
- `prescription`
- `prescription_item`
- `prescription_review`
- `sys_admin_user`
- `sys_role`
- `sys_permission`
- `sys_admin_user_role`
- `sys_role_permission`
- `sys_jwt_blacklist`

## 4. 当前 AI 模型

当前已接入：

- `Kimi K2.5`

配置位置：

- `backend-service/src/main/resources/application.yml`

当前用途：

- 中文症状理解
- 结构化辨证 JSON 输出
- 推荐方和药材建议生成

## 5. 当前真实状态

已经打通：

- 患者提交
- AI 辨证
- 管理端查看 AI 结果
- 一键生成处方草稿
- 人工编辑草稿
- 提交审核
- 患者侧查看草稿与审核状态

尚未完成：

- 处方规则引擎实时校验
- 患者侧直接查看完整处方草稿详情
- 复诊流程
- AI 失败重试与人工转单
- 文件上传式舌象识别

## 6. 运行前注意

如果数据库是旧版本，需要同步最新表结构，至少包含：

- `consultation_record.result_token`
- `consultation_analysis_result`

推荐直接以当前脚本为准：

- `backend-service/sql/tcm_prescription_init.sql`
