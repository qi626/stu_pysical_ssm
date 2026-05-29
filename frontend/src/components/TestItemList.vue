<script setup>
import { ref, onMounted, computed } from 'vue'
import { fetchTestItemsPage, deleteTestItem, toggleTestItemStatus, fetchCategories } from '../api/testItem'
import TestItemForm from './TestItemForm.vue'
import TestItemStandardDialog from './TestItemStandardDialog.vue'

const items = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const category = ref('')
const categories = ref([])

// Form dialog
const showForm = ref(false)
const editingItem = ref(null)

// Standards dialog
const showStandards = ref(false)
const standardsItemCode = ref('')
const standardsItemName = ref('')

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

onMounted(() => {
  loadItems()
  loadCategories()
})

async function loadItems() {
  loading.value = true
  try {
    const res = await fetchTestItemsPage({
      page: page.value,
      pageSize: pageSize.value,
      keyword: keyword.value,
      category: category.value
    })
    items.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await fetchCategories()
    categories.value = res.data || []
  } catch { /* ignore */ }
}

function handleSearch() {
  page.value = 1
  loadItems()
}

function handleReset() {
  keyword.value = ''
  category.value = ''
  page.value = 1
  loadItems()
}

function goToPage(p) {
  if (p < 1 || p > totalPages.value) return
  page.value = p
  loadItems()
}

function handleAdd() {
  editingItem.value = null
  showForm.value = true
}

function handleEdit(item) {
  editingItem.value = { ...item }
  showForm.value = true
}

async function handleDelete(item) {
  if (!window.confirm(`确认删除项目「${item.itemName}」？`)) return
  try {
    await deleteTestItem(item.id)
    await loadItems()
  } catch (err) {
    alert(err.message)
  }
}

async function handleToggle(item) {
  const newStatus = item.status === 1 ? 0 : 1
  try {
    await toggleTestItemStatus(item.id, newStatus)
    item.status = newStatus
  } catch (err) {
    alert(err.message)
  }
}

function handleStandards(item) {
  standardsItemCode.value = item.itemCode
  standardsItemName.value = item.itemName
  showStandards.value = true
}

function onFormSaved() {
  showForm.value = false
  editingItem.value = null
  loadItems()
}
</script>

<template>
  <section class="panel">
    <div class="panel__header">
      <div>
        <p class="eyebrow">测试项维护</p>
        <h2>体测项目管理</h2>
      </div>
      <span class="badge">{{ total }} 个项目</span>
    </div>

    <!-- Search bar -->
    <div class="search-bar">
      <input v-model="keyword" class="input" placeholder="搜索编码/名称..." @keyup.enter="handleSearch" />
      <select v-model="category" class="input" style="width:160px" @change="handleSearch">
        <option value="">全部分类</option>
        <option v-for="c in categories" :key="c" :value="c">{{ c }}</option>
      </select>
      <button class="button button--primary button--small" @click="handleSearch">搜索</button>
      <button class="button button--ghost button--small" @click="handleReset">重置</button>
      <button class="button button--primary button--small" style="margin-left:auto" @click="handleAdd">+ 新增项目</button>
    </div>

    <!-- Table -->
    <div v-if="loading" class="empty-state">加载中...</div>
    <div v-else-if="!items.length" class="empty-state">暂无数据</div>
    <div v-else class="table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>编码</th>
            <th>名称</th>
            <th>分类</th>
            <th>单位</th>
            <th>适用性别</th>
            <th>排序</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td>{{ item.itemCode }}</td>
            <td>{{ item.itemName }}</td>
            <td>{{ item.category }}</td>
            <td>{{ item.unit }}</td>
            <td>{{ item.gender }}</td>
            <td>{{ item.sortOrder }}</td>
            <td>
              <label class="switch" @click.prevent="handleToggle(item)">
                <span :class="['switch__track', item.status === 1 ? 'switch__track--on' : '']">
                  <span class="switch__thumb"></span>
                </span>
                <span class="switch__label">{{ item.status === 1 ? '启用' : '禁用' }}</span>
              </label>
            </td>
            <td class="actions">
              <button class="button button--small button--ghost" @click="handleStandards(item)">评分标准</button>
              <button class="button button--small button--ghost" @click="handleEdit(item)">编辑</button>
              <button class="button button--small button--danger" @click="handleDelete(item)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Pagination -->
    <div v-if="total > pageSize" class="pagination">
      <button class="button button--small button--ghost" :disabled="page <= 1" @click="goToPage(page - 1)">上一页</button>
      <span class="pagination__info">第 {{ page }} / {{ totalPages }} 页</span>
      <button class="button button--small button--ghost" :disabled="page >= totalPages" @click="goToPage(page + 1)">下一页</button>
    </div>
  </section>

  <!-- Form dialog -->
  <TestItemForm
    v-if="showForm"
    :item="editingItem"
    @close="showForm = false"
    @saved="onFormSaved"
  />

  <!-- Standards dialog -->
  <TestItemStandardDialog
    v-if="showStandards"
    :item-code="standardsItemCode"
    :item-name="standardsItemName"
    @close="showStandards = false"
  />
</template>

<style scoped>
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 16px 0 0;
}
.pagination__info {
  font-size: 0.85rem;
  color: #64748b;
}
.switch {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}
.switch__track {
  width: 36px;
  height: 20px;
  background: #cbd5e1;
  border-radius: 10px;
  position: relative;
  transition: background 0.2s;
}
.switch__track--on {
  background: #22c55e;
}
.switch__thumb {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 16px;
  height: 16px;
  background: #fff;
  border-radius: 50%;
  transition: left 0.2s;
}
.switch__track--on .switch__thumb {
  left: 18px;
}
.switch__label {
  font-size: 0.8rem;
  color: #64748b;
}
</style>
