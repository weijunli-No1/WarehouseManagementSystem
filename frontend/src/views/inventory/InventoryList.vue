<template>
  <div class="page-card">
    <div class="page-header">
      <span class="page-title">库存管理</span>
      <el-radio-group v-model="filters.alert" @change="fetchData" size="small">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="low"><span style="color:#F56C6C">低库存</span></el-radio-button>
        <el-radio-button value="high"><span style="color:#E6A23C">超高库存</span></el-radio-button>
      </el-radio-group>
    </div>

    <div class="toolbar">
      <el-input v-model="filters.keyword" placeholder="搜索货物名称/SKU" clearable style="width:220px"
        @keyup.enter="fetchData" @clear="fetchData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Search" @click="fetchData">搜索</el-button>
    </div>

    <div class="table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="货物名称" prop="goodsName" min-width="140" />
        <el-table-column label="SKU" prop="goodsSku" width="130" show-overflow-tooltip />
        <el-table-column label="分类" prop="categoryName" width="110" />
        <el-table-column label="库位" prop="location" width="110" />
        <el-table-column label="当前库存" prop="quantity" width="110">
          <template #default="{ row }">
            <div style="display:flex;align-items:center;gap:6px">
              <span :class="alertClass(row)">{{ row.quantity }}</span>
              <el-tag v-if="row.quantity <= row.warningMin" type="danger" size="small">偏低</el-tag>
              <el-tag v-else-if="row.quantity >= row.warningMax" type="warning" size="small">偏高</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="预警范围" width="130">
          <template #default="{ row }">{{ row.warningMin }} ~ {{ row.warningMax }}</template>
        </el-table-column>
        <el-table-column label="单位" prop="goodsUnit" width="70" />
        <el-table-column label="更新时间" prop="updateTime" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openWarning(row)">预警设置</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page.current" v-model:page-size="page.size"
        :total="page.total" layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]" @change="fetchData" background small />
    </div>

    <!-- 预警设置弹窗 -->
    <el-dialog v-model="warningVisible" title="预警值设置" width="340px" align-center>
      <el-form label-width="80px">
        <el-form-item label="低库存值">
          <el-input-number v-model="warningForm.warningMin" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="高库存值">
          <el-input-number v-model="warningForm.warningMax" :min="0" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="warningVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveWarning">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getInventory, updateWarning } from '@/api/index'

const list = ref([])
const loading = ref(false)
const saving = ref(false)
const warningVisible = ref(false)
const warningForm = ref({})
const currentGoodsId = ref(null)
const filters = ref({ keyword: '', alert: '' })
const page = ref({ current: 1, size: 10, total: 0 })

onMounted(fetchData)
async function fetchData() {
  loading.value = true
  try {
    const res = await getInventory({ current: page.value.current, size: page.value.size, ...filters.value })
    list.value = res.records || []
    page.value.total = res.total
  } finally { loading.value = false }
}
function alertClass(row) {
  if (row.quantity <= row.warningMin) return 'alert-low'
  if (row.quantity >= row.warningMax) return 'alert-high'
  return ''
}
function openWarning(row) {
  currentGoodsId.value = row.goodsId
  warningForm.value = { warningMin: row.warningMin, warningMax: row.warningMax }
  warningVisible.value = true
}
async function saveWarning() {
  saving.value = true
  try {
    await updateWarning(currentGoodsId.value, warningForm.value)
    ElMessage.success('更新成功')
    warningVisible.value = false
    fetchData()
  } finally { saving.value = false }
}
</script>
