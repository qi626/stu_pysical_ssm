<script setup>
const props = defineProps({
  students: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  page: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  total: { type: Number, default: 0 }
})

const emit = defineEmits(['edit', 'delete', 'detail', 'pageChange'])

const totalPages = Math.max(1, Math.ceil(props.total / props.pageSize))

function goToPage(p) {
  if (p < 1 || p > totalPages) return
  emit('pageChange', p)
}
</script>

<template>
  <section class="panel">
    <div class="panel__header">
      <div>
        <p class="eyebrow">数据列表</p>
        <h2>学生列表</h2>
      </div>
      <span class="badge">{{ props.total }} 条记录</span>
    </div>

    <div v-if="props.loading" class="empty-state">加载中...</div>
    <div v-else-if="!props.students.length" class="empty-state">暂无数据</div>
    <div v-else class="table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>学号</th>
            <th>姓名</th>
            <th>性别</th>
            <th>年龄</th>
            <th>班级</th>
            <th>院系</th>
            <th>联系方式</th>
            <th>入学时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="student in props.students" :key="student.stuNo">
            <td>{{ student.stuNo }}</td>
            <td>{{ student.stuName }}</td>
            <td>{{ student.gender }}</td>
            <td>{{ student.age }}</td>
            <td>{{ student.className }}</td>
            <td>{{ student.department }}</td>
            <td>{{ student.phone }}</td>
            <td>{{ student.enrollmentDate }}</td>
            <td class="actions">
              <button class="button button--small button--ghost" @click="emit('detail', student.stuNo)">详情</button>
              <button class="button button--small button--ghost" @click="emit('edit', student.stuNo)">编辑</button>
              <button class="button button--small button--danger" @click="emit('delete', student.stuNo)">删除</button>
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
</template>

<style scoped>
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
</style>
