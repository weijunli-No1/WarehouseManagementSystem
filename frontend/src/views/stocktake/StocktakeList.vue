<template>
  <div>
    <!-- 任务列表 -->
    <div class="page-card" style="margin-bottom:16px">
      <div class="page-header">
        <span class="page-title">盘点管理</span>
        <el-button type="primary" :icon="Plus" :loading="creating" @click="handleCreate">新建盘点任务</el-button>
      </div>

      <div class="table-wrap">
        <el-table :data="list" v-loading="loading" stripe>
          <el-table-column label="任务编号" prop="taskNo" width="200" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <span :class="'status-badge status-' + (row.status === 'IN_PROGRESS' ? 'pending' : 'finished')">
                {{ statusLabel(row.status) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="发起人" prop="operatorName" width="100" />
          <el-table-column label="创建时间" prop="createTime" width="160" />
          <el-table-column label="完成时间" prop="finishTime" width="160" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button size="small" text type="primary" @click="openDetail(row)">
                {{ row.status === 'IN_PROGRESS' ? '录入盘点' : '查看详情' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="page.current" v-model:page-size="page.size"
          :total="page.total" layout="total, prev, pager, next" @change="fetchData" background small />
      </div>
    </div>

    <!-- 盘点明细弹窗 -->
    <el-dialog v-model="detailVisible" :title="currentTask?.status === 'IN_PROGRESS' ? '录入盘点数量' : '盘点明细'"
      width="min(700px, 95vw)" align-center>
      <div class="table-wrap">
        <el-table :data="details" max-height="420">
          <el-table-column label="货物名称" prop="goodsName" min-width="130" />
          <el-table-column label="SKU" prop="goodsSku" width="120" />
          <el-table-column label="单位" prop="goodsUnit" width="70" />
          <el-table-column label="系统数量" prop="systemQty" width="90" />
          <el-table-column label="实际数量" width="130">
            <template #default="{ row }">
              <el-input-number v-if="currentTask?.status === 'IN_PROGRESS'"
                v-model="row.actualQty" :min="0" size="small" style="width:110px" />
              <span v-else>{{ row.actualQty }}</span>
            </template>
          </el-table-column>
          <el-table-column label="差异" width="80">
            <template #default="{ row }">
              <span v-if="row.diffQty !== null"
                :style="{ color: row.diffQty < 0 ? '#F56C6C' : row.diffQty > 0 ? '#67C23A' : '' }">
                {{ row.diffQty > 0 ? '+' : '' }}{{ row.diffQty }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer v-if="currentTask?.status === 'IN_PROGRESS'">
        <el-button @click="detailVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交盘点结果</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStocktakes, createStocktake, getStocktakeDetails, submitStocktake } from '@/api/index'

const list = ref([])
const details = ref([])
const loading = ref(false)
const creating = ref(false)
const submitting = ref(false)
const detailVisible = ref(false)
const currentTask = ref(null)
const page = ref({ current: 1, size: 10, total: 0 })
const statusLabel = (s) => ({ PENDING: '待开始', IN_PROGRESS: '盘点中', FINISHED: '已完成' }[s] || s)

onMounted(fetchData)
async function fetchData() {
  loading.value = true
  try {
    const res = await getStocktakes({ current: page.value.current, size: page.value.size })
    list.value = res.records; page.value.total = res.total
  } finally { loading.value = false }
}
async function handleCreate() {
  await ElMessageBox.confirm('将对当前所有库存创建盘点快照，确定继续？', '新建盘点', { type: 'info' })
  creating.value = true
  try {
    await createStocktake()
    ElMessage.success('盘点任务已创建')
    fetchData()
  } finally { creating.value = false }
}
async function openDetail(task) {
  currentTask.value = task
  details.value = await getStocktakeDetails(task.id)
  if (task.status === 'IN_PROGRESS') {
    details.value.forEach(d => { if (d.actualQty === null) d.actualQty = d.systemQty })
  }
  detailVisible.value = true
}
async function handleSubmit() {
  submitting.value = true
  try {
    await submitStocktake(currentTask.value.id, details.value)
    ElMessage.success('盘点完成，库存已更新')
    detailVisible.value = false; fetchData()
  } finally { submitting.value = false }
}
</script>
