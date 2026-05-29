<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import {
  fetchOrgTree,
  fetchDepartments, createDepartment, updateDepartment, deleteDepartment,
  fetchGrades, createGrade, updateGrade, deleteGrade,
  fetchClasses, createClass, updateClass, deleteClass, updateClassOrder,
  fetchClassStudents, assignStudents, fetchUnassignedStudents
} from '../api/organization.js'
import { fetchStudentsPage } from '../api/student.js'

const message = reactive({ type: '', text: '' })
function showMessage(type, text) {
  message.type = type; message.text = text
  setTimeout(() => { message.text = '' }, 3000)
}

// ── Sub-tab ──
const activeTab = ref('tree')

// ── Tree data ──
const treeData = ref([])
const expandedKeys = ref(new Set())
const selectedNode = ref(null)

async function loadTree() {
  try {
    const res = await fetchOrgTree()
    treeData.value = res.data || []
    // Auto-expand all
    treeData.value.forEach(n => expandedKeys.value.add(n.id))
  } catch (e) {
    showMessage('error', '加载组织树失败: ' + e.message)
  }
}

function toggleExpand(id) {
  if (expandedKeys.value.has(id)) expandedKeys.value.delete(id)
  else expandedKeys.value.add(id)
}

function selectNode(node) {
  selectedNode.value = node
}

// ── Departments ──
const departments = ref([])
const deptFormVisible = ref(false)
const deptForm = reactive({ id: null, name: '', sortOrder: 0 })

async function loadDepartments() {
  try {
    const res = await fetchDepartments()
    departments.value = res.data || []
  } catch (e) {
    showMessage('error', '加载院系列表失败')
  }
}

function openDeptForm(data) {
  if (data) {
    deptForm.id = data.id
    deptForm.name = data.name
    deptForm.sortOrder = data.sortOrder || 0
  } else {
    deptForm.id = null
    deptForm.name = ''
    deptForm.sortOrder = 0
  }
  deptFormVisible.value = true
}

async function saveDept() {
  if (!deptForm.name.trim()) { showMessage('error', '院系名称不能为空'); return }
  try {
    if (deptForm.id) {
      await updateDepartment(deptForm.id, { name: deptForm.name, sortOrder: deptForm.sortOrder || 0 })
      showMessage('success', '院系更新成功')
    } else {
      await createDepartment({ name: deptForm.name, sortOrder: deptForm.sortOrder || 0 })
      showMessage('success', '院系添加成功')
    }
    deptFormVisible.value = false
    await loadDepartments()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

async function removeDept(id) {
  if (!confirm('确认删除该院系？其下的班级也将被删除。')) return
  try {
    await deleteDepartment(id)
    showMessage('success', '院系已删除')
    await loadDepartments()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

// ── Grades ──
const grades = ref([])
const gradeFormVisible = ref(false)
const gradeForm = reactive({ id: null, name: '', sortOrder: 0 })

async function loadGrades() {
  try {
    const res = await fetchGrades()
    grades.value = res.data || []
  } catch (e) { showMessage('error', '加载年级列表失败') }
}

function openGradeForm(data) {
  if (data) {
    gradeForm.id = data.id
    gradeForm.name = data.name
    gradeForm.sortOrder = data.sortOrder || 0
  } else {
    gradeForm.id = null
    gradeForm.name = ''
    gradeForm.sortOrder = 0
  }
  gradeFormVisible.value = true
}

async function saveGrade() {
  if (!gradeForm.name.trim()) { showMessage('error', '年级名称不能为空'); return }
  try {
    if (gradeForm.id) {
      await updateGrade(gradeForm.id, { name: gradeForm.name, sortOrder: gradeForm.sortOrder || 0 })
      showMessage('success', '年级更新成功')
    } else {
      await createGrade({ name: gradeForm.name, sortOrder: gradeForm.sortOrder || 0 })
      showMessage('success', '年级添加成功')
    }
    gradeFormVisible.value = false
    await loadGrades()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

async function removeGrade(id) {
  if (!confirm('确认删除该年级？其下的班级也将被删除。')) return
  try {
    await deleteGrade(id)
    showMessage('success', '年级已删除')
    await loadGrades()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

// ── Classes ──
const allClasses = ref([])
const classFormVisible = ref(false)
const classForm = reactive({
  id: null, name: '', departmentName: '', gradeName: '', classOrder: 0
})

async function loadClasses() {
  try {
    const res = await fetchClasses()
    allClasses.value = res.data || []
  } catch (e) { showMessage('error', '加载班级列表失败') }
}

function openClassForm(data) {
  if (data) {
    classForm.id = data.id
    classForm.name = data.name
    classForm.departmentName = data.departmentName
    classForm.gradeName = data.gradeName
    classForm.classOrder = data.classOrder || 0
  } else {
    classForm.id = null
    classForm.name = ''
    classForm.departmentName = departments.value.length ? departments.value[0].name : ''
    classForm.gradeName = grades.value.length ? grades.value[0].name : ''
    classForm.classOrder = 0
  }
  classFormVisible.value = true
}

async function saveClass() {
  if (!classForm.name.trim()) { showMessage('error', '班级名称不能为空'); return }
  if (!classForm.departmentName) { showMessage('error', '请选择所属院系'); return }
  if (!classForm.gradeName) { showMessage('error', '请选择所属年级'); return }
  try {
    if (classForm.id) {
      await updateClass(classForm.id, { ...classForm })
      showMessage('success', '班级更新成功')
    } else {
      await createClass({ ...classForm })
      showMessage('success', '班级添加成功')
    }
    classFormVisible.value = false
    await loadClasses()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

async function removeClass(id) {
  if (!confirm('确认删除该班级？')) return
  try {
    await deleteClass(id)
    showMessage('success', '班级已删除')
    await loadClasses()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

async function handleOrderChange(item, newOrder) {
  if (newOrder < 0) return
  try {
    await updateClassOrder(item.id, newOrder)
    item.classOrder = newOrder
    showMessage('success', '排序已更新')
    await loadClasses()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

// ── Assignment ──
const selectedClassName = ref('')
const classStudents = ref([])
const unassignedList = ref([])
const searchStuNo = ref('')
const searchName = ref('')
const assignPage = ref(1)
const assignTotal = ref(0)
const assignLoading = ref(false)

async function loadClassStudents(className) {
  if (!className) return
  selectedClassName.value = className
  try {
    const res = await fetchClassStudents(className)
    classStudents.value = res.data || []
  } catch (e) { showMessage('error', '加载学生列表失败') }
}

async function loadUnassigned() {
  try {
    const res = await fetchUnassignedStudents('')
    unassignedList.value = res.data || []
  } catch (e) { /* ignore */ }
}

const selectedUnassigned = ref([])

async function handleAssign() {
  if (!selectedUnassigned.value.length) {
    showMessage('error', '请选择要分配的学生')
    return
  }
  try {
    const res = await assignStudents(selectedClassName.value, selectedUnassigned.value)
    showMessage('success', `成功分配 ${res.data} 名学生`)
    selectedUnassigned.value = []
    await loadClassStudents(selectedClassName.value)
    await loadUnassigned()
    await loadTree()
  } catch (e) { showMessage('error', e.message) }
}

// Search unassigned students for assignment
const assignSearchKeyword = ref('')
const filteredUnassigned = ref([])
const showAssignDialog = ref(false)

async function searchUnassigned() {
  try {
    const res = await fetchUnassignedStudents(assignSearchKeyword.value)
    filteredUnassigned.value = res.data || []
  } catch (e) { /* ignore */ }
}

function openAssignDialog() {
  showAssignDialog.value = true
  assignSearchKeyword.value = ''
  filteredUnassigned.value = []
  selectedUnassigned.value = []
  searchUnassigned()
}

// ── Student management within class ──
const stuPage = ref(1)
const stuPageSize = ref(10)
const stuTotal = ref(0)

// ── Initial load ──
onMounted(async () => {
  await Promise.all([
    loadTree(),
    loadDepartments(),
    loadGrades(),
    loadClasses(),
    loadUnassigned()
  ])
})
</script>

<template>
  <div class="org-manage">
    <p v-if="message.text" :class="['message', `message--${message.type}`]">{{ message.text }}</p>

    <!-- Sub-tabs -->
    <div class="sub-tabs">
      <button :class="['sub-tabs__btn', activeTab === 'tree' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'tree'">组织架构</button>
      <button :class="['sub-tabs__btn', activeTab === 'departments' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'departments'">院系管理</button>
      <button :class="['sub-tabs__btn', activeTab === 'grades' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'grades'">年级管理</button>
      <button :class="['sub-tabs__btn', activeTab === 'classes' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'classes'">班级管理</button>
      <button :class="['sub-tabs__btn', activeTab === 'assign' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'assign'">人员分配</button>
    </div>

    <!-- ══════════════ Tree View ══════════════ -->
    <div v-if="activeTab === 'tree'" class="tab-content">
      <div class="tree-layout">
        <!-- Tree panel -->
        <div class="tree-panel">
          <div class="panel-header">
            <h3>组织架构树</h3>
            <div class="panel-actions">
              <button class="button button--xs button--ghost" @click="loadTree">刷新</button>
            </div>
          </div>
          <div v-if="!treeData.length" class="empty-state">暂无数据，请先添加院系和年级</div>
          <ul v-else class="tree-list">
            <li v-for="dept in treeData" :key="dept.id" class="tree-item">
              <div :class="['tree-node', selectedNode?.id === dept.id ? 'tree-node--selected' : '']"
                   @click="selectNode(dept)">
                <span class="tree-arrow" @click.stop="toggleExpand(dept.id)">
                  {{ expandedKeys.has(dept.id) ? '▼' : '▶' }}
                </span>
                <span class="tree-icon">🏢</span>
                <span class="tree-label">{{ dept.label }}</span>
              </div>
              <ul v-if="expandedKeys.has(dept.id) && dept.children?.length" class="tree-children">
                <li v-for="grade in dept.children" :key="grade.id" class="tree-item">
                  <div :class="['tree-node', selectedNode?.id === grade.id ? 'tree-node--selected' : '']"
                       @click="selectNode(grade)">
                    <span class="tree-arrow" @click.stop="toggleExpand(grade.id)">
                      {{ expandedKeys.has(grade.id) ? '▼' : '▶' }}
                    </span>
                    <span class="tree-icon">📚</span>
                    <span class="tree-label">{{ grade.label }}</span>
                  </div>
                  <ul v-if="expandedKeys.has(grade.id) && grade.children?.length" class="tree-children">
                    <li v-for="cls in grade.children" :key="cls.id" class="tree-item">
                      <div :class="['tree-node', selectedNode?.id === cls.id ? 'tree-node--selected' : '']"
                           @click="selectNode(cls)">
                        <span class="tree-icon">📖</span>
                        <span class="tree-label">{{ cls.label }}</span>
                      </div>
                    </li>
                  </ul>
                </li>
              </ul>
            </li>
          </ul>
        </div>

        <!-- Detail panel -->
        <div class="detail-panel">
          <div v-if="!selectedNode" class="empty-state">
            <h3>组织架构总览</h3>
            <div class="overview-cards">
              <div class="overview-card">
                <span class="overview-num">{{ departments.length }}</span>
                <span class="overview-label">院系</span>
              </div>
              <div class="overview-card">
                <span class="overview-num">{{ grades.length }}</span>
                <span class="overview-label">年级</span>
              </div>
              <div class="overview-card">
                <span class="overview-num">{{ allClasses.length }}</span>
                <span class="overview-label">班级</span>
              </div>
            </div>
            <p class="overview-hint">点击左侧节点查看详情</p>
          </div>

          <!-- Department detail -->
          <div v-else-if="selectedNode.type === 'department'" class="detail-content">
            <h3>院系详情：{{ selectedNode.raw.name }}</h3>
            <div class="detail-actions">
              <button class="button button--small button--primary" @click="activeTab='departments'">管理院系</button>
            </div>
            <div class="detail-section">
              <h4>所属班级（{{ selectedNode.children?.reduce((s, g) => s + (g.children?.length || 0), 0) || 0 }} 个）</h4>
              <div v-for="grade in selectedNode.children" :key="grade.id" class="grade-group">
                <strong>{{ grade.label }}</strong>
                <div class="class-tags">
                  <span v-for="cls in grade.children" :key="cls.id" class="class-tag"
                        @click="loadClassStudents(cls.raw.name); activeTab='assign'">
                    {{ cls.raw.name }}
                  </span>
                </div>
                <div v-if="!grade.children?.length" class="text-muted">暂无班级</div>
              </div>
            </div>
          </div>

          <!-- Grade detail -->
          <div v-else-if="selectedNode.type === 'grade'" class="detail-content">
            <h3>年级详情：{{ selectedNode.raw.name }}</h3>
            <div class="detail-actions">
              <button class="button button--small button--primary" @click="activeTab='grades'">管理年级</button>
            </div>
            <div class="detail-section">
              <h4>所属班级（{{ selectedNode.children?.length || 0 }} 个）</h4>
              <div class="class-tags">
                <span v-for="cls in selectedNode.children" :key="cls.id" class="class-tag"
                      @click="loadClassStudents(cls.raw.name); activeTab='assign'">
                  {{ cls.raw.name }}
                </span>
              </div>
              <div v-if="!selectedNode.children?.length" class="text-muted">暂无班级</div>
            </div>
          </div>

          <!-- Class detail -->
          <div v-else-if="selectedNode.type === 'class'" class="detail-content">
            <h3>班级详情：{{ selectedNode.raw.name }}</h3>
            <div class="detail-actions">
              <button class="button button--small button--primary"
                      @click="loadClassStudents(selectedNode.raw.name); activeTab='assign'">
                管理学生
              </button>
            </div>
            <div class="detail-section">
              <h4>班级信息</h4>
              <table class="info-table">
                <tr><td>班级名称</td><td>{{ selectedNode.raw.name }}</td></tr>
                <tr><td>所属院系</td><td>{{ selectedNode.raw.departmentName }}</td></tr>
                <tr><td>所属年级</td><td>{{ selectedNode.raw.gradeName }}</td></tr>
                <tr><td>排序</td><td>{{ selectedNode.raw.classOrder }}</td></tr>
                <tr><td>学生人数</td><td>{{ selectedNode.raw.studentCount || 0 }}</td></tr>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ══════════════ Department Management ══════════════ -->
    <div v-if="activeTab === 'departments'" class="tab-content">
      <div class="section-header">
        <h3>院系管理</h3>
        <button class="button button--primary button--small" @click="openDeptForm(null)">+ 添加院系</button>
      </div>
      <table class="data-table" v-if="departments.length">
        <thead>
          <tr><th>ID</th><th>院系名称</th><th>排序</th><th>创建时间</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="d in departments" :key="d.id">
            <td>{{ d.id }}</td>
            <td><strong>{{ d.name }}</strong></td>
            <td>{{ d.sortOrder }}</td>
            <td>{{ d.createTime }}</td>
            <td>
              <button class="button button--xs button--ghost" @click="openDeptForm(d)">编辑</button>
              <button class="button button--xs button--danger-ghost" @click="removeDept(d.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state">暂无院系数据</div>

      <!-- Dept form dialog -->
      <div v-if="deptFormVisible" class="modal-overlay" @click.self="deptFormVisible = false">
        <div class="modal">
          <h3>{{ deptForm.id ? '编辑院系' : '添加院系' }}</h3>
          <div class="form-row">
            <label>院系名称</label>
            <input v-model="deptForm.name" class="input" placeholder="如：计算机学院" />
          </div>
          <div class="form-row">
            <label>排序</label>
            <input v-model.number="deptForm.sortOrder" class="input" type="number" style="width:100px" />
          </div>
          <div class="modal-actions">
            <button class="button button--primary" @click="saveDept">保存</button>
            <button class="button button--ghost" @click="deptFormVisible = false">取消</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ══════════════ Grade Management ══════════════ -->
    <div v-if="activeTab === 'grades'" class="tab-content">
      <div class="section-header">
        <h3>年级管理</h3>
        <button class="button button--primary button--small" @click="openGradeForm(null)">+ 添加年级</button>
      </div>
      <table class="data-table" v-if="grades.length">
        <thead>
          <tr><th>ID</th><th>年级名称</th><th>排序</th><th>创建时间</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="g in grades" :key="g.id">
            <td>{{ g.id }}</td>
            <td><strong>{{ g.name }}</strong></td>
            <td>{{ g.sortOrder }}</td>
            <td>{{ g.createTime }}</td>
            <td>
              <button class="button button--xs button--ghost" @click="openGradeForm(g)">编辑</button>
              <button class="button button--xs button--danger-ghost" @click="removeGrade(g.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state">暂无年级数据</div>

      <!-- Grade form dialog -->
      <div v-if="gradeFormVisible" class="modal-overlay" @click.self="gradeFormVisible = false">
        <div class="modal">
          <h3>{{ gradeForm.id ? '编辑年级' : '添加年级' }}</h3>
          <div class="form-row">
            <label>年级名称</label>
            <input v-model="gradeForm.name" class="input" placeholder="如：2024级" />
          </div>
          <div class="form-row">
            <label>排序</label>
            <input v-model.number="gradeForm.sortOrder" class="input" type="number" style="width:100px" />
          </div>
          <div class="modal-actions">
            <button class="button button--primary" @click="saveGrade">保存</button>
            <button class="button button--ghost" @click="gradeFormVisible = false">取消</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ══════════════ Class Management ══════════════ -->
    <div v-if="activeTab === 'classes'" class="tab-content">
      <div class="section-header">
        <h3>班级管理</h3>
        <button class="button button--primary button--small" @click="openClassForm(null)">+ 添加班级</button>
      </div>
      <table class="data-table" v-if="allClasses.length">
        <thead>
          <tr>
            <th>ID</th>
            <th>班级名称</th>
            <th>所属院系</th>
            <th>所属年级</th>
            <th>排序</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in allClasses" :key="c.id">
            <td>{{ c.id }}</td>
            <td><strong>{{ c.name }}</strong></td>
            <td>{{ c.departmentName }}</td>
            <td>{{ c.gradeName }}</td>
            <td>
              <div class="order-control">
                <input v-model.number="c.classOrder" class="input order-input" type="number" min="0" />
                <button class="button button--xs button--ghost" @click="handleOrderChange(c, c.classOrder)">更新</button>
              </div>
            </td>
            <td>{{ c.createTime }}</td>
            <td>
              <button class="button button--xs button--ghost" @click="openClassForm(c)">编辑</button>
              <button class="button button--xs button--danger-ghost" @click="removeClass(c.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state">暂无班级数据</div>

      <!-- Class form dialog -->
      <div v-if="classFormVisible" class="modal-overlay" @click.self="classFormVisible = false">
        <div class="modal">
          <h3>{{ classForm.id ? '编辑班级' : '添加班级' }}</h3>
          <div class="form-row">
            <label>班级名称</label>
            <input v-model="classForm.name" class="input" placeholder="如：计算机科学与技术1班" />
          </div>
          <div class="form-row">
            <label>所属院系</label>
            <select v-model="classForm.departmentName" class="input">
              <option v-for="d in departments" :key="d.id" :value="d.name">{{ d.name }}</option>
            </select>
          </div>
          <div class="form-row">
            <label>所属年级</label>
            <select v-model="classForm.gradeName" class="input">
              <option v-for="g in grades" :key="g.id" :value="g.name">{{ g.name }}</option>
            </select>
          </div>
          <div class="form-row">
            <label>排序</label>
            <input v-model.number="classForm.classOrder" class="input" type="number" style="width:100px" />
          </div>
          <div class="modal-actions">
            <button class="button button--primary" @click="saveClass">保存</button>
            <button class="button button--ghost" @click="classFormVisible = false">取消</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ══════════════ Student Assignment ══════════════ -->
    <div v-if="activeTab === 'assign'" class="tab-content">
      <div class="section-header">
        <h3>班级人员分配</h3>
        <div class="header-actions">
          <select v-model="selectedClassName" class="input" style="width:auto;min-width:200px"
                  @change="loadClassStudents(selectedClassName)">
            <option value="">-- 选择班级 --</option>
            <option v-for="c in allClasses" :key="c.id" :value="c.name">{{ c.name }}</option>
          </select>
        </div>
      </div>

      <div v-if="!selectedClassName" class="empty-state">请先选择一个班级</div>

      <div v-else class="assign-layout">
        <!-- Current students -->
        <div class="assign-panel">
          <div class="panel-header">
            <h4>当前班级学生（{{ classStudents.length }}人）</h4>
          </div>
          <table class="data-table" v-if="classStudents.length">
            <thead><tr><th>学号</th><th>姓名</th><th>性别</th></tr></thead>
            <tbody>
              <tr v-for="s in classStudents" :key="s.stuNo">
                <td>{{ s.stuNo }}</td>
                <td>{{ s.stuName }}</td>
                <td>{{ s.gender }}</td>
              </tr>
            </tbody>
          </table>
          <div v-else class="empty-state">该班级暂无学生</div>
        </div>

        <!-- Assignment controls -->
        <div class="assign-actions">
          <button class="button button--primary" @click="openAssignDialog">+ 添加学生到本班</button>
        </div>
      </div>

      <!-- Assign dialog -->
      <div v-if="showAssignDialog" class="modal-overlay" @click.self="showAssignDialog = false">
        <div class="modal modal--wide">
          <h3>分配学生到「{{ selectedClassName }}」</h3>
          <div class="form-row">
            <label>搜索</label>
            <div class="search-row">
              <input v-model="assignSearchKeyword" class="input" placeholder="学号 / 姓名" @input="searchUnassigned" />
            </div>
          </div>
          <div class="assign-list">
            <label class="assign-all">
              <input type="checkbox" :checked="filteredUnassigned.length && selectedUnassigned.length === filteredUnassigned.length"
                     @change="selectedUnassigned = $event.target.checked ? filteredUnassigned.map(s => s.stuNo) : []" />
              全选
            </label>
            <div v-for="s in filteredUnassigned" :key="s.stuNo" class="assign-item">
              <label class="assign-item-label">
                <input type="checkbox" :value="s.stuNo"
                       :checked="selectedUnassigned.includes(s.stuNo)"
                       @change="selectedUnassigned.includes(s.stuNo)
                         ? selectedUnassigned = selectedUnassigned.filter(v => v !== s.stuNo)
                         : selectedUnassigned.push(s.stuNo)" />
                <span>{{ s.stuNo }}</span>
                <span>{{ s.stuName }}</span>
              </label>
            </div>
            <div v-if="!filteredUnassigned.length" class="text-muted" style="padding:16px">没有未分配的学生</div>
          </div>
          <div class="modal-actions">
            <span class="text-muted">已选 {{ selectedUnassigned.length }} 人</span>
            <button class="button button--primary" @click="handleAssign">确认分配</button>
            <button class="button button--ghost" @click="showAssignDialog = false">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.org-manage {
  padding: 0;
}

/* ── Sub-tabs ── */
.sub-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  padding: 4px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}
.sub-tabs__btn {
  flex: 1;
  padding: 10px 16px;
  border: none;
  border-radius: 10px;
  background: transparent;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  color: #64748b;
  transition: all 0.2s;
}
.sub-tabs__btn--active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
.tab-content { min-height: 400px; }

/* ── Tree Layout ── */
.tree-layout {
  display: flex;
  gap: 20px;
  min-height: 500px;
}
.tree-panel {
  width: 320px;
  min-width: 320px;
  background: rgba(255,255,255,0.7);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.08);
  padding: 16px;
  max-height: 600px;
  overflow-y: auto;
}
.detail-panel {
  flex: 1;
  background: rgba(255,255,255,0.7);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.08);
  padding: 20px;
  min-height: 500px;
}
.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.panel-header h3, .panel-header h4 { margin: 0; }

/* ── Tree ── */
.tree-list { list-style: none; padding: 0; margin: 0; }
.tree-children { list-style: none; padding-left: 24px; margin: 0; }
.tree-item { margin: 2px 0; }
.tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;
  font-size: 0.95rem;
}
.tree-node:hover { background: rgba(59,130,246,0.08); }
.tree-node--selected {
  background: rgba(59,130,246,0.15);
  font-weight: 600;
  color: #2563eb;
}
.tree-arrow {
  font-size: 0.7rem;
  width: 16px;
  text-align: center;
  color: #94a3b8;
}
.tree-icon { font-size: 1rem; }
.tree-label { flex: 1; color: #334155; }
.tree-node--selected .tree-label { color: #2563eb; }

/* ── Overview ── */
.overview-cards {
  display: flex;
  gap: 16px;
  margin: 20px 0;
}
.overview-card {
  flex: 1;
  text-align: center;
  padding: 24px;
  background: #f8fafc;
  border-radius: 12px;
}
.overview-num {
  display: block;
  font-size: 2.2rem;
  font-weight: 700;
  color: #2563eb;
}
.overview-label { font-size: 0.9rem; color: #64748b; margin-top: 4px; }
.overview-hint { text-align: center; color: #94a3b8; margin-top: 20px; }

/* ── Detail ── */
.detail-content h3 { margin: 0 0 12px; }
.detail-actions { margin-bottom: 16px; }
.detail-section { margin-top: 16px; }
.detail-section h4 { margin: 0 0 10px; color: #334155; }
.grade-group { margin-bottom: 16px; }
.grade-group strong { display: block; margin-bottom: 8px; color: #475569; }
.class-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.class-tag {
  display: inline-block;
  padding: 6px 16px;
  background: #eef2ff;
  color: #4f46e5;
  border-radius: 8px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.15s;
}
.class-tag:hover { background: #4f46e5; color: #fff; }
.text-muted { color: #94a3b8; font-size: 0.9rem; }

/* ── Info table ── */
.info-table { width: 100%; border-collapse: collapse; }
.info-table td {
  padding: 8px 12px;
  border-bottom: 1px solid #f1f5f9;
  font-size: 0.95rem;
}
.info-table td:first-child {
  width: 120px;
  color: #64748b;
  font-weight: 500;
}

/* ── Section header ── */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-header h3 { margin: 0; }
.header-actions { display: flex; gap: 10px; align-items: center; }

/* ── Order control ── */
.order-control {
  display: flex;
  align-items: center;
  gap: 6px;
}
.order-input {
  width: 60px !important;
  text-align: center;
}

/* ── Assignment ── */
.assign-layout {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}
.assign-panel {
  flex: 1;
  background: rgba(255,255,255,0.5);
  border-radius: 12px;
  padding: 16px;
}
.assign-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 40px;
  min-width: 160px;
  align-items: center;
}
.assign-list {
  max-height: 300px;
  overflow-y: auto;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  margin-bottom: 12px;
}
.assign-all {
  display: block;
  padding: 10px 16px;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 600;
  font-size: 0.9rem;
}
.assign-item-label {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  cursor: pointer;
  transition: background 0.1s;
  font-size: 0.95rem;
}
.assign-item-label:hover { background: #f8fafc; }
.assign-item-label span:first-of-type { color: #2563eb; font-weight: 500; width: 120px; }

/* ── Modal ── */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.3);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}
.modal {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  min-width: 400px;
  max-width: 560px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}
.modal--wide { min-width: 500px; max-width: 700px; }
.modal h3 { margin: 0 0 16px; }
.form-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.form-row label {
  width: 80px;
  font-weight: 500;
  color: #475569;
  flex-shrink: 0;
}
.modal-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 16px;
  align-items: center;
}
.search-row { flex: 1; }

/* ── Table ── */
.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.95rem;
}
.data-table th {
  padding: 10px 12px;
  text-align: left;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #e2e8f0;
  font-size: 0.85rem;
  text-transform: uppercase;
  letter-spacing: 0.03em;
}
.data-table td {
  padding: 10px 12px;
  border-bottom: 1px solid #f1f5f9;
}
.data-table tbody tr:hover { background: #f8fafc; }

/* ── Buttons ── */
.button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 20px;
  border: 1px solid transparent;
  border-radius: 8px;
  font-size: 0.95rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s;
  text-decoration: none;
  gap: 6px;
}
.button--primary { background: #2563eb; color: #fff; border-color: #2563eb; }
.button--primary:hover { background: #1d4ed8; }
.button--ghost { background: transparent; color: #64748b; border-color: #e2e8f0; }
.button--ghost:hover { background: #f1f5f9; }
.button--danger-ghost { background: transparent; color: #ef4444; border-color: #e2e8f0; }
.button--danger-ghost:hover { background: #fef2f2; border-color: #fecaca; }
.button--small { padding: 6px 14px; font-size: 0.85rem; }
.button--xs { padding: 4px 10px; font-size: 0.8rem; border-radius: 6px; }
.button--danger { background: #ef4444; color: #fff; border-color: #ef4444; }
.button--danger:hover { background: #dc2626; }
.button:disabled { opacity: 0.6; cursor: not-allowed; }

/* ── Message ── */
.message {
  padding: 10px 16px;
  border-radius: 8px;
  margin-bottom: 12px;
  font-size: 0.9rem;
}
.message--success { background: #f0fdf4; color: #16a34a; border: 1px solid #bbf7d0; }
.message--error { background: #fef2f2; color: #dc2626; border: 1px solid #fecaca; }

/* ── Empty state ── */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #94a3b8;
  font-size: 1rem;
}
.empty-state h3 { margin: 0 0 16px; color: #475569; }

/* ── Input ── */
.input {
  padding: 8px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.95rem;
  outline: none;
  transition: border-color 0.15s;
  background: #fff;
}
.input:focus { border-color: #2563eb; box-shadow: 0 0 0 2px rgba(37,99,235,0.1); }
select.input { cursor: pointer; }
</style>
