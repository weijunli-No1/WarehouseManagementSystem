<template>
  <div class="page-card">
    <div class="page-header">
      <span class="page-title">货物管理</span>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增货物</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="filters.categoryId" placeholder="全部分类" clearable style="width:140px" @change="fetchData">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="filters.keyword" placeholder="搜索货物名称/SKU" clearable style="width:220px"
        @keyup.enter="fetchData" @clear="fetchData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Search" @click="fetchData">搜索</el-button>
      <el-button text @click="$router.push('/goods/categories')">管理分类</el-button>
    </div>

    <div class="table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="货物名称" prop="name" min-width="140" />
        <el-table-column label="SKU编码" prop="sku" width="130" show-overflow-tooltip />
        <el-table-column label="分类" prop="categoryName" width="110" />
        <el-table-column label="规格" prop="specs" width="110" show-overflow-tooltip />
        <el-table-column label="单位" prop="unit" width="70" />
        <el-table-column label="库存" prop="quantity" width="80">
          <template #default="{ row }">
            <span :class="{ 'alert-low': row.quantity <= row.warningMin, 'alert-high': row.quantity >= row.warningMax }">
              {{ row.quantity ?? '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="库位" prop="location" width="100" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" text type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page.current" v-model:page-size="page.size"
        :total="page.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
        @change="fetchData" background small />
    </div>

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editRow ? '编辑货物' : '新增货物'" width="min(560px, 95vw)" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12">
            <el-form-item label="货物名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="SKU编码" prop="sku">
              <el-input v-model="form.sku" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" placeholder="请选择" style="width:100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="个/箱/台" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="规格型号">
              <el-input v-model="form.specs" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="库位">
              <el-input v-model="form.location" placeholder="如: A-01-01" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="低库存值">
              <el-input-number v-model="form.warningMin" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="高库存值">
              <el-input-number v-model="form.warningMax" :min="0" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>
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
import { getGoods, createGoods, updateGoods, deleteGoods, getCategories } from '@/api/index'

const list = ref([])
const categories = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editRow = ref(null)
const formRef = ref()
const filters = ref({ categoryId: null, keyword: '' })
const page = ref({ current: 1, size: 10, total: 0 })
const form = ref({})
const rules = { name: [{ required: true, message: '请输入货物名称' }] }

onMounted(() => {
  fetchData()
  getCategories().then(d => categories.value = d)
})

async function fetchData() {
  loading.value = true
  try {
    const res = await getGoods({ current: page.value.current, size: page.value.size, ...filters.value })
    list.value = res.records
    page.value.total = res.total
  } finally { loading.value = false }
}

function openDialog(row = null) {
  editRow.value = row
  form.value = row ? { ...row } : { warningMin: 10, warningMax: 1000, status: 1 }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (editRow.value) await updateGoods(editRow.value.id, form.value)
    else await createGoods(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } finally { saving.value = false }
}

async function handleDelete(id) {
  await deleteGoods(id)
  ElMessage.success('删除成功')
  fetchData()
}
</script>
