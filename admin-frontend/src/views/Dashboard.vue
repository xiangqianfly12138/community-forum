<template>
  <div class="dashboard">
    <!-- 数据卡片 -->
    <el-row :gutter="20" class="stats-grid">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #e6f7ff; color: #1890ff;">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">用户总数</div>
              <div class="stat-value">{{ stats.userStats?.totalUsers || 0 }}</div>
              <div class="stat-footer">
                今日新增 <span class="increase">+{{ stats.userStats?.todayNewUsers || 0 }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #f6ffed; color: #52c41a;">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">帖子总数</div>
              <div class="stat-value">{{ stats.postStats?.totalPosts || 0 }}</div>
              <div class="stat-footer">
                今日新增 <span class="increase">+{{ stats.postStats?.todayNewPosts || 0 }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #fff7e6; color: #fa8c16;">
              <el-icon :size="32"><View /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">总浏览量</div>
              <div class="stat-value">{{ stats.postStats?.totalViews || 0 }}</div>
              <div class="stat-footer">
                总评论 {{ stats.postStats?.totalComments || 0 }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #fff1f0; color: #f5222d;">
              <el-icon :size="32"><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">待审核</div>
              <div class="stat-value">{{ stats.postStats?.pendingPosts || 0 }}</div>
              <div class="stat-footer">
                需及时处理
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="14">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>📈 增长趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart :option="userTrendOption" autoresize />
          </div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>📊 板块分布</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart :option="sectionPieOption" autoresize />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新帖子表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>最新帖子</span>
          <el-button type="primary" size="small" @click="refreshPosts">刷新</el-button>
        </div>
      </template>
      
      <el-table :data="posts" v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="username" label="作者" width="120" />
        <el-table-column prop="sectionName" label="板块" width="120" />
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="commentCount" label="评论" width="80" />
        <el-table-column prop="likeCount" label="点赞" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">未通过</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              link type="success" size="small" 
              @click="handleAudit(row, 1)"
            >通过</el-button>
            <el-button 
              v-if="row.auditStatus === 0" 
              link type="warning" size="small" 
              @click="handleAudit(row, 2)"
            >拒绝</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 帖子详情弹窗 -->
    <el-dialog v-model="viewDialogVisible" title="帖子详情" width="700px">
      <div v-if="currentPost" class="post-detail">
        <h3>{{ currentPost.title }}</h3>
        <div class="meta">
          <span>作者: {{ currentPost.username || currentPost.nickname }}</span>
          <span>板块: {{ currentPost.sectionName }}</span>
          <span>时间: {{ currentPost.createTime }}</span>
        </div>
        <el-divider />
        <div class="content" v-html="currentPost.content"></div>
        <el-divider />
        <div class="stats">
          <span>浏览: {{ currentPost.viewCount }}</span>
          <span>评论: {{ currentPost.commentCount }}</span>
          <span>点赞: {{ currentPost.likeCount }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button v-if="currentPost?.auditStatus === 0" type="success" @click="handleAudit(currentPost, 1); viewDialogVisible = false">通过</el-button>
        <el-button v-if="currentPost?.auditStatus === 0" type="warning" @click="handleAudit(currentPost, 2); viewDialogVisible = false">拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { getOverviewStatistics, getUserTrend, getSectionStatistics, getPostTrend } from '../api/statistics'
import { getPostList, getPostDetail, auditPost, deletePost } from '../api/post'
import { ElMessage, ElMessageBox } from 'element-plus'

// 注册 ECharts 组件
use([CanvasRenderer, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

const stats = ref({})
const posts = ref([])
const loading = ref(false)
const statsLoading = ref(false)
const userTrendData = ref([])
const postTrendData = ref([])
const sectionData = ref([])
const viewDialogVisible = ref(false)
const currentPost = ref(null)

// 用户与帖子增长趋势图配置
const userTrendOption = computed(() => {
  // 合并日期
  const dates = [...new Set([
    ...userTrendData.value.map(item => item.date),
    ...postTrendData.value.map(item => item.date)
  ])].sort()
  
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['新增用户', '新增帖子'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '40px',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates.map(d => d?.substring(5) || ''),
      axisLabel: { color: '#666' }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#666' },
      splitLine: { lineStyle: { type: 'dashed' } }
    },
    series: [
      {
        name: '新增用户',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
              { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
            ]
          }
        },
        itemStyle: { color: '#1890ff' },
        lineStyle: { width: 2 },
        data: dates.map(d => {
          const item = userTrendData.value.find(u => u.date === d)
          return item?.count || 0
        })
      },
      {
        name: '新增帖子',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(82, 196, 26, 0.3)' },
              { offset: 1, color: 'rgba(82, 196, 26, 0.05)' }
            ]
          }
        },
        itemStyle: { color: '#52c41a' },
        lineStyle: { width: 2 },
        data: dates.map(d => {
          const item = postTrendData.value.find(p => p.date === d)
          return item?.count || 0
        })
      }
    ]
  }
})

// 板块分布饼图配置
const sectionPieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    right: '5%',
    top: 'center'
  },
  series: [{
    name: '板块分布',
    type: 'pie',
    radius: ['40%', '70%'],
    center: ['40%', '50%'],
    avoidLabelOverlap: false,
    itemStyle: {
      borderRadius: 8,
      borderColor: '#fff',
      borderWidth: 2
    },
    label: {
      show: false,
      position: 'center'
    },
    emphasis: {
      label: {
        show: true,
        fontSize: 16,
        fontWeight: 'bold'
      }
    },
    labelLine: { show: false },
    data: sectionData.value.map(item => ({
      name: item.sectionName,
      value: item.postCount || 0
    }))
  }]
}))

const loadStatistics = async () => {
  statsLoading.value = true
  try {
    const { data } = await getOverviewStatistics()
    stats.value = data || {}
  } catch (error) {
    console.error('加载统计数据失败', error)
  } finally {
    statsLoading.value = false
  }
}

const loadUserTrend = async () => {
  try {
    const [userRes, postRes] = await Promise.all([
      getUserTrend(30),
      getPostTrend(30)
    ])
    userTrendData.value = userRes.data || []
    postTrendData.value = postRes.data || []
  } catch (error) {
    console.error('加载趋势数据失败', error)
    userTrendData.value = []
    postTrendData.value = []
  }
}

const loadSectionData = async () => {
  try {
    const { data } = await getSectionStatistics()
    sectionData.value = data || []
  } catch (error) {
    console.error('加载板块统计失败', error)
    sectionData.value = []
  }
}

const loadPosts = async () => {
  loading.value = true
  try {
    const { data } = await getPostList({ pageNum: 1, pageSize: 10 })
    posts.value = data.list || []
  } finally {
    loading.value = false
  }
}

const refreshPosts = () => {
  loadPosts()
}

const handleView = async (row) => {
  try {
    const { data } = await getPostDetail(row.id)
    currentPost.value = data
    viewDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取帖子详情失败')
  }
}

const handleAudit = async (row, status) => {
  const statusText = status === 1 ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定${statusText}此帖子吗？`, '审核确认', { type: 'warning' })
    await auditPost(row.id, { auditStatus: status, auditRemark: statusText })
    ElMessage.success(`已${statusText}`)
    loadPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除此帖子吗？', '删除确认', { type: 'warning' })
    await deletePost(row.id)
    ElMessage.success('删除成功')
    loadPosts()
    loadStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadStatistics()
  loadUserTrend()
  loadSectionData()
  loadPosts()
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-content {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.stat-footer {
  font-size: 12px;
  color: #999;
}

.increase {
  color: #52c41a;
}

.charts-row {
  margin-top: 20px;
}

.chart-container {
  height: 300px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-card {
  margin-top: 20px;
}

.post-detail h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.post-detail .meta {
  color: #909399;
  font-size: 14px;
}

.post-detail .meta span {
  margin-right: 20px;
}

.post-detail .content {
  line-height: 1.8;
  color: #606266;
  max-height: 400px;
  overflow-y: auto;
}

.post-detail .stats {
  color: #909399;
  font-size: 14px;
}

.post-detail .stats span {
  margin-right: 20px;
}
</style>
