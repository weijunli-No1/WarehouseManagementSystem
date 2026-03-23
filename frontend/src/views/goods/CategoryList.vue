<template>
  <div class="page-card">
    <div class="page-header">
      <span class="page-title">货物分类管理</span>
      <div style="display:flex;gap:8px">
        <el-button @click="$router.back()">返回</el-button>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增分类</el-button>
      </div>
    </div>

    <div class="table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="分类名称" prop="name" />
        <el-table-column label="图标" prop="icon" />
        <el-table-column label="排序" prop="sort" width="80" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button size="small" text type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editRow ? '编辑分类' : '新增分类'" width="380px" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="70px">
        <el-form-item label="分类名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="monitor" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" style="width:100%" /></el-form-item>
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
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/api/index'

const list = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editRow = ref(null)
const formRef = ref()
const form = ref({})
const rules = { name: [{ required: true, message: '请输入分类名称' }] }

onMounted(fetchData)
async function fetchData() {
  loading.value = true
  try { list.value = await getCategories() } finally { loading.value = false }
}
function openDialog(row = null) {
  editRow.value = row
  form.value = row ? { ...row } : { sort: 0 }
  dialogVisible.value = true
}
async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editRow.value) await updateCategory(editRow.value.id, form.value)
    else await createCategory(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } finally { saving.value = false }
}
async function handleDelete(id) {
  await deleteCategory(id)
  ElMessage.success('删除成功')
  fetchData()
}
</script>
