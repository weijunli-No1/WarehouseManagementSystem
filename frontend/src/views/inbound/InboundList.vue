<template>
  <div class="page-card">
    <div class="page-header">
      <span class="page-title">入库管理</span>
      <el-button type="primary" :icon="Plus" @click="openDialog()">申请入库</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="filters.status" placeholder="全部状态" clearable style="width:130px" @change="fetchData">
        <el-option label="待审批" value="PENDING" />
        <el-option label="已通过" value="APPROVED" />
        <el-option label="已拒绝" value="REJECTED" />
      </el-select>
      <el-input v-model="filters.keyword" placeholder="搜索单号" clearable style="width:200px"
        @keyup.enter="fetchData" @clear="fetchData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Search" @click="fetchData">搜索</el-button>
    </div>

    <div class="table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="入库单号" prop="orderNo" width="200" />
        <el-table-column label="货物名称" prop="goodsName" min-width="130" />
        <el-table-column label="SKU" prop="goodsSku" width="120" show-overflow-tooltip />
        <el-table-column label="入库数量" prop="quantity" width="90" />
        <el-table-column label="供应商" prop="supplier" width="130" show-overflow-tooltip />
        <el-table-column label="申请人" prop="operatorName" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <span :class="'status-badge status-' + row.status.toLowerCase()">{{ statusLabel(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" prop="createTime" width="160" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING' && isAdmin">
              <el-button size="small" type="success" text @click="handleApprove(row.id, true)">通过</el-button>
              <el-button size="small" type="danger" text @click="handleApprove(row.id, false)">拒绝</el-button>
            </template>
            <el-popconfirm v-if="row.status !== 'APPROVED'" title="确定删除？" @confirm="handleDelete(row.id)">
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

    <el-dialog v-model="dialogVisible" title="申请入库" width="min(500px, 95vw)" align-center>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="货物" prop="goodsId">
          <el-select v-model="form.goodsId" placeholder="请选择货物" filterable style="width:100%">
            <el-option v-for="g in goodsList" :key="g.id" :label="`${g.name}（${g.sku || '无SKU'}）`" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入库数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="form.supplier" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getInbound, createInbound, approveInbound, deleteInbound, getAllGoods } from '@/api/index'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const isAdmin = userStore.isAdmin
const list = ref([])
const goodsList = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const filters = ref({ status: '', keyword: '' })
const page = ref({ current: 1, size: 10, total: 0 })
const form = ref({ quantity: 1 })
const rules = {
  goodsId: [{ required: true, message: '请选择货物' }],
  quantity: [{ required: true, message: '请输入数量' }]
}
const statusLabel = (s) => ({ PENDING: '待审批', APPROVED: '已通过', REJECTED: '已拒绝' }[s] || s)

onMounted(() => { fetchData(); getAllGoods().then(d => goodsList.value = d) })
async function fetchData() {
  loading.value = true
  try {
    const res = await getInbound({ current: page.value.current, size: page.value.size, ...filters.value })
    list.value = res.records; page.value.total = res.total
  } finally { loading.value = false }
}
function openDialog() { form.value = { quantity: 1 }; dialogVisible.value = true }
async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await createInbound(form.value)
    ElMessage.success('申请已提交')
    dialogVisible.value = false; fetchData()
  } finally { saving.value = false }
}
async function handleApprove(id, approved) {
  const action = approved ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确定${action}该入库申请？`, '审批确认', { type: 'warning' })
  await approveInbound(id, { approved })
  ElMessage.success(`已${action}`)
  fetchData()
}
async function handleDelete(id) {
  await deleteInbound(id); ElMessage.success('删除成功'); fetchData()
}
</script>
