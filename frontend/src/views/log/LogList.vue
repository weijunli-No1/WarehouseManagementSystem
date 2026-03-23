<template>
  <div class="page-card">
    <div class="page-header">
      <span class="page-title">操作日志</span>
    </div>

    <div class="toolbar">
      <el-select v-model="filters.module" placeholder="全部模块" clearable style="width:130px" @change="fetchData">
        <el-option v-for="m in modules" :key="m" :label="m" :value="m" />
      </el-select>
      <el-input v-model="filters.keyword" placeholder="搜索账号/操作" clearable style="width:220px"
        @keyup.enter="fetchData" @clear="fetchData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" :icon="Search" @click="fetchData">搜索</el-button>
    </div>

    <div class="table-wrap">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="操作人" prop="username" width="110" />
        <el-table-column label="模块" prop="module" width="110" />
        <el-table-column label="操作" prop="action" min-width="180" show-overflow-tooltip />
        <el-table-column label="详情" prop="detail" min-width="200" show-overflow-tooltip />
        <el-table-column label="IP地址" prop="ip" width="130" />
        <el-table-column label="操作时间" prop="createTime" width="160" />
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page.current" v-model:page-size="page.size"
        :total="page.total" layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]" @change="fetchData" background small />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getLogs } from '@/api/index'

const list = ref([])
const loading = ref(false)
const filters = ref({ module: '', keyword: '' })
const page = ref({ current: 1, size: 10, total: 0 })
const modules = ['入库管理', '出库管理', '库存管理', '货物管理', '盘点管理', '补货管理', '用户管理']

onMounted(fetchData)
async function fetchData() {
  loading.value = true
  try {
    const res = await getLogs({ current: page.value.current, size: page.value.size, ...filters.value })
    list.value = res.records; page.value.total = res.total
  } finally { loading.value = false }
}
</script>
