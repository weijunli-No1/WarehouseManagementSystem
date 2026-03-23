<template>
  <div class="page-card">
    <div class="page-header">
      <span class="page-title">用户管理</span>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增用户</el-button>
    </div>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索账号/姓名" clearable style="width:220px"
        @keyup.enter="fetchData" @clear="fetchData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Search" @click="fetchData">搜索</el-button>
    </div>

    <div class="table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="账号" prop="username" width="120" />
        <el-table-column label="姓名" prop="realName" width="100" />
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="roleTagType(row.role)" size="small">{{ roleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="手机号" prop="phone" width="130" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
              @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="160" />
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该用户？" @confirm="handleDelete(row.id)">
              <template #reference><el-button size="small" text type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page.current" v-model:page-size="page.size"
        :total="page.total" layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]" @change="fetchData" background small />
    </div>

    <el-dialog v-model="dialogVisible" :title="editRow ? '编辑用户' : '新增用户'" width="min(460px, 95vw)" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="账号" prop="username"><el-input v-model="form.username" :disabled="!!editRow" /></el-form-item>
        <el-form-item :label="editRow ? '新密码' : '密码'" :prop="editRow ? '' : 'password'">
          <el-input v-model="form.password" type="password" show-password :placeholder="editRow ? '不填则不修改' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" style="width:100%">
            <el-option label="超级管理员" value="ADMIN" />
            <el-option label="仓库员工" value="STAFF" />
            <el-option label="财务人员" value="FINANCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getUsers, createUser, updateUser, deleteUser } from '@/api/index'

const list = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editRow = ref(null)
const formRef = ref()
const keyword = ref('')
const page = ref({ current: 1, size: 10, total: 0 })
const form = ref({})
const rules = {
  username: [{ required: true, message: '请输入账号' }],
  password: [{ required: true, message: '请输入密码' }],
  realName: [{ required: true, message: '请输入姓名' }],
  role: [{ required: true, message: '请选择角色' }]
}
const roleLabel = (r) => ({ ADMIN: '超级管理员', STAFF: '仓库员工', FINANCE: '财务人员' }[r] || r)
const roleTagType = (r) => ({ ADMIN: 'danger', STAFF: '', FINANCE: 'warning' }[r] || '')

onMounted(fetchData)
async function fetchData() {
  loading.value = true
  try {
    const res = await getUsers({ current: page.value.current, size: page.value.size, keyword: keyword.value })
    list.value = res.records; page.value.total = res.total
  } finally { loading.value = false }
}
function openDialog(row = null) {
  editRow.value = row
  form.value = row ? { ...row, password: '' } : { role: 'STAFF', status: 1 }
  dialogVisible.value = true
}
async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editRow.value) await updateUser(editRow.value.id, form.value)
    else await createUser(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false; fetchData()
  } finally { saving.value = false }
}
async function handleDelete(id) {
  await deleteUser(id); ElMessage.success('删除成功'); fetchData()
}
async function handleStatusChange(row) {
  await updateUser(row.id, { status: row.status })
  ElMessage.success('状态已更新')
}
</script>
