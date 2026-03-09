<template>
  <div class="disaster-dashboard">
    <!-- 顶部标题栏 -->
    <div class="dashboard-header">
      <div class="header-left">
        <i class="el-icon-warning-outline header-icon"></i>
        <div>
          <div class="header-title">防灾演练管理平台</div>
          <div class="header-subtitle">Disaster Prevention Drill Management System</div>
        </div>
      </div>
      <div class="header-right">
        <div class="header-time">{{ currentTime }}</div>
        <div class="header-date">{{ currentDate }}</div>
      </div>
    </div>

    <!-- 统计数字栏 -->
    <div class="stat-bar">
      <div
        v-for="(item, index) in disasterStats"
        :key="index"
        class="stat-item"
        :class="'stat-item--' + item.theme"
      >
        <div class="stat-item__icon">
          <img v-if="item.icon" :src="item.icon" style="width: 28px; height: 28px; filter: brightness(0) invert(1)" />
        </div>
        <div class="stat-item__body">
          <div class="stat-item__num">{{ item.value }}</div>
          <div class="stat-item__label">{{ item.title }}</div>
        </div>
        <div class="stat-item__bg-icon">{{ item.bgText }}</div>
      </div>
    </div>

    <!-- 主内容区：左侧图表 + 右侧信息面板 -->
    <div class="main-content">
      <!-- 左侧：图表区域 -->
      <div class="chart-panel">
        <!-- 趋势折线图 -->
        <div class="panel-card">
          <div class="panel-card__header">
            <span class="panel-card__title">
              <i class="el-icon-data-line"></i> 演练趋势统计
            </span>
          </div>
          <div ref="drillTrendChart" class="chart-box" />
        </div>

        <!-- 下方两个小图 -->
        <div class="chart-row">
          <div class="panel-card panel-card--half">
            <div class="panel-card__header">
              <span class="panel-card__title">
                <i class="el-icon-pie-chart"></i> 演练类型分布
              </span>
            </div>
            <div ref="drillTypeChart" class="chart-box chart-box--sm" />
          </div>
          <div class="panel-card panel-card--half">
            <div class="panel-card__header">
              <span class="panel-card__title">
                <i class="el-icon-s-data"></i> 每周预警频次
              </span>
            </div>
            <div ref="alertChart" class="chart-box chart-box--sm" />
          </div>
        </div>
      </div>

      <!-- 右侧：信息面板 -->
      <div class="info-panel">
        <!-- 预警列表 -->
        <div class="panel-card">
          <div class="panel-card__header">
            <span class="panel-card__title">
              <i class="el-icon-bell"></i> 最新预警信息
            </span>
          </div>
          <div class="alert-list">
            <div
              v-for="alert in recentAlerts"
              :key="alert.id"
              class="alert-row"
              :class="'alert-row--' + getAlertClass(alert.status)"
            >
              <div class="alert-row__dot"></div>
              <div class="alert-row__info">
                <span class="alert-row__type">{{ alert.type }}</span>
                <span class="alert-row__loc">{{ alert.location }}</span>
              </div>
              <el-tag size="mini" :type="getAlertStatusType(alert.status)">{{ alert.status }}</el-tag>
            </div>
          </div>
        </div>

        <!-- 方案列表 -->
        <div class="panel-card">
          <div class="panel-card__header">
            <span class="panel-card__title">
              <i class="el-icon-document"></i> 最新演练方案
            </span>
          </div>
          <div v-if="recentSchemes.length > 0" class="scheme-list">
            <div
              v-for="(scheme, idx) in recentSchemes"
              :key="scheme.id"
              class="scheme-row"
            >
              <span class="scheme-row__index">{{ idx + 1 }}</span>
              <div class="scheme-row__info">
                <div class="scheme-row__title">{{ scheme.title }}</div>
                <div class="scheme-row__meta">{{ scheme.publishTime || '-' }}</div>
              </div>
              <el-tag size="mini" :type="scheme.status === 'Y' ? 'success' : scheme.status === 'N' ? 'danger' : 'warning'">
                {{ scheme.status === 'Y' ? '已发布' : scheme.status === 'N' ? '未发布' : '审核中' }}
              </el-tag>
            </div>
          </div>
          <el-empty v-else description="暂无方案数据" :image-size="60" />
        </div>

        <!-- 用户概览 -->
        <div class="panel-card">
          <div class="panel-card__header">
            <span class="panel-card__title">
              <i class="el-icon-user"></i> 用户概览
            </span>
          </div>
          <div v-if="users.length > 0" class="user-overview">
            <div
              v-for="user in users.slice(0, 4)"
              :key="user.userId"
              class="user-chip"
            >
              <div class="user-chip__avatar">{{ getUserInitial(user) }}</div>
              <div class="user-chip__name">{{ user.nickName || user.userName || '-' }}</div>
              <el-badge :value="user.status === '0' ? '正常' : '禁用'" :type="user.status === '0' ? 'success' : 'danger'" />
            </div>
          </div>
          <el-empty v-else description="暂无用户数据" :image-size="60" />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
let echarts;
try {
  echarts = require('echarts');
} catch (e) {
  echarts = window.echarts;
}

import request from '@/utils/request';

export default {
  name: 'Index',
  data() {
    return {
      currentTime: '',
      currentDate: '',
      timer: null,
      drillTrendChart: null,
      drillTypeChart: null,
      alertChart: null,
      disasterStats: [
        { title: '演练方案总数', value: '0', icon: '/styles/img/class.png', theme: 'orange', bgText: '方案', api: '/system/news/newsCount' },
        { title: '物资资源数量', value: '0', icon: '/styles/img/tool.png', theme: 'blue', bgText: '设施', api: '/system/products/productsCount' },
        { title: '关联数量', value: '0', icon: '/styles/img/apply.png', theme: 'green', bgText: '报名', api: '/enroll/enroll/activityCount' },
        { title: '平台用户总数', value: '0', icon: '/styles/img/user.png', theme: 'red', bgText: '用户', api: '/system/sys/userCount' }
      ],
      schemes: [],
      recentSchemes: [],
      users: [],
      recentAlerts: [
        { id: 1, type: '暴雨预警', location: '东部地区', status: '进行中' },
        { id: 2, type: '地震预警', location: '西部山区', status: '已处理' },
        { id: 3, type: '火灾预警', location: '南部工业区', status: '处理中' },
        { id: 4, type: '台风预警', location: '沿海区域', status: '已解除' },
        { id: 5, type: '洪水预警', location: '沿江地区', status: '待处理' }
      ]
    };
  },
  methods: {
    updateTime() {
      const now = new Date();
      const pad = n => String(n).padStart(2, '0');
      this.currentTime = `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`;
      this.currentDate = `${now.getFullYear()}年${pad(now.getMonth() + 1)}月${pad(now.getDate())}日 星期${'日一二三四五六'[now.getDay()]}`;
    },
    getStatsData() {
      this.disasterStats.forEach(stat => {
        request({ url: stat.api, method: 'get' })
          .then(res => {
            if (typeof res === 'number') {
              stat.value = res.toString();
            } else if (res && res.code === 200 && res.data !== undefined) {
              stat.value = res.data.toString();
            }
          })
          .catch(() => {});
      });
    },
    getAlertStatusType(status) {
      const map = { '已处理': 'success', '进行中': 'primary', '处理中': 'warning', '已解除': 'info', '待处理': 'danger' };
      return map[status] || 'info';
    },
    getAlertClass(status) {
      const map = { '进行中': 'active', '待处理': 'danger', '处理中': 'warning', '已处理': 'done', '已解除': 'done' };
      return map[status] || 'done';
    },
    getUserList() {
      request({ url: '/system/sys/userListByPost', method: 'get' })
        .then(res => {
          if (Array.isArray(res)) this.users = res;
          else if (res && res.rows) this.users = res.rows;
          else if (res && res.data) this.users = res.data;
        })
        .catch(() => {});
    },
    getSchemeList() {
      request({ url: '/system/news/list', method: 'get' })
        .then(res => {
          if (Array.isArray(res)) {
            this.schemes = res; this.recentSchemes = res.slice(0, 5);
          } else if (res && res.rows) {
            this.schemes = res.rows; this.recentSchemes = res.rows.slice(0, 5);
          }
        })
        .catch(() => {});
    },
    getUserInitial(user) {
      const n = user.nickName || user.userName || user.phonenumber || 'U';
      return n.charAt(0).toUpperCase();
    },
    initCharts() {
      if (!echarts || typeof echarts.init !== 'function') return;

      if (this.$refs.drillTrendChart) {
        if (this.drillTrendChart) this.drillTrendChart.dispose();
        this.drillTrendChart = echarts.init(this.$refs.drillTrendChart);
        this.drillTrendChart.setOption({
          tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
          legend: { data: ['演练次数', '参与人数'], bottom: 0 },
          grid: { left: 40, right: 20, top: 20, bottom: 40 },
          xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'], axisLine: { lineStyle: { color: '#ddd' } } },
          yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#eee' } } },
          series: [
            {
              name: '演练次数', type: 'line', smooth: true, data: [12, 15, 18, 16, 22, 28],
              itemStyle: { color: '#e6722e' },
              areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(230,114,46,0.4)' }, { offset: 1, color: 'rgba(230,114,46,0.02)' }] } }
            },
            {
              name: '参与人数', type: 'bar', data: [120, 158, 186, 170, 220, 280],
              itemStyle: { color: 'rgba(64,158,255,0.6)', borderRadius: [3, 3, 0, 0] }
            }
          ]
        });
      }

      if (this.$refs.drillTypeChart) {
        if (this.drillTypeChart) this.drillTypeChart.dispose();
        this.drillTypeChart = echarts.init(this.$refs.drillTypeChart);
        this.drillTypeChart.setOption({
          tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
          legend: { orient: 'vertical', right: 0, top: 'center', textStyle: { fontSize: 11 } },
          series: [{
            type: 'pie', radius: ['40%', '68%'], center: ['38%', '50%'],
            data: [
              { value: 35, name: '地震演练', itemStyle: { color: '#e6722e' } },
              { value: 28, name: '消防演练', itemStyle: { color: '#f5c542' } },
              { value: 20, name: '洪水演练', itemStyle: { color: '#409eff' } },
              { value: 12, name: '台风演练', itemStyle: { color: '#67c23a' } },
              { value: 5, name: '其他', itemStyle: { color: '#909399' } }
            ],
            label: { show: false },
            emphasis: { itemStyle: { shadowBlur: 8, shadowColor: 'rgba(0,0,0,0.3)' } }
          }]
        });
      }

      if (this.$refs.alertChart) {
        if (this.alertChart) this.alertChart.dispose();
        this.alertChart = echarts.init(this.$refs.alertChart);
        this.alertChart.setOption({
          tooltip: { trigger: 'axis' },
          grid: { left: 35, right: 10, top: 10, bottom: 30 },
          xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'], axisLabel: { fontSize: 11 } },
          yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#eee' } } },
          series: [{
            name: '预警次数', type: 'bar', data: [8, 12, 5, 9, 15, 3, 6],
            itemStyle: {
              color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#f56c6c' }, { offset: 1, color: '#fbc4c4' }] },
              borderRadius: [3, 3, 0, 0]
            }
          }]
        });
      }

      window.addEventListener('resize', this.resizeCharts);
    },
    resizeCharts() {
      this.drillTrendChart && this.drillTrendChart.resize();
      this.drillTypeChart && this.drillTypeChart.resize();
      this.alertChart && this.alertChart.resize();
    }
  },
  mounted() {
    this.updateTime();
    this.timer = setInterval(this.updateTime, 1000);
    this.getStatsData();
    this.getUserList();
    this.getSchemeList();
    this.$nextTick(() => { this.initCharts(); });
  },
  beforeDestroy() {
    clearInterval(this.timer);
    window.removeEventListener('resize', this.resizeCharts);
  }
};
</script>

<style lang="scss" scoped>
.disaster-dashboard {
  background: #f5f6fa;
  min-height: 100vh;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;

  /* ---- 顶部标题栏 ---- */
  .dashboard-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: linear-gradient(135deg, #c0392b 0%, #e74c3c 50%, #e67e22 100%);
    border-radius: 10px;
    padding: 18px 24px;
    margin-bottom: 16px;
    color: #fff;

    .header-left {
      display: flex;
      align-items: center;
      gap: 14px;

      .header-icon {
        font-size: 36px;
        opacity: 0.9;
      }

      .header-title {
        font-size: 20px;
        font-weight: 700;
        letter-spacing: 2px;
      }

      .header-subtitle {
        font-size: 12px;
        opacity: 0.75;
        margin-top: 3px;
      }
    }

    .header-right {
      text-align: right;

      .header-time {
        font-size: 28px;
        font-weight: 700;
        font-variant-numeric: tabular-nums;
      }

      .header-date {
        font-size: 12px;
        opacity: 0.8;
        margin-top: 2px;
      }
    }
  }

  /* ---- 统计数字栏 ---- */
  .stat-bar {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 14px;
    margin-bottom: 16px;

    .stat-item {
      position: relative;
      overflow: hidden;
      border-radius: 10px;
      padding: 18px 20px;
      display: flex;
      align-items: center;
      gap: 14px;
      color: #fff;

      &--orange { background: linear-gradient(135deg, #e67e22, #f39c12); }
      &--blue   { background: linear-gradient(135deg, #2980b9, #3498db); }
      &--green  { background: linear-gradient(135deg, #27ae60, #2ecc71); }
      &--red    { background: linear-gradient(135deg, #c0392b, #e74c3c); }

      &__icon {
        width: 48px;
        height: 48px;
        background: rgba(255,255,255,0.2);
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      &__num {
        font-size: 30px;
        font-weight: 700;
        line-height: 1;
      }

      &__label {
        font-size: 13px;
        opacity: 0.88;
        margin-top: 4px;
      }

      &__bg-icon {
        position: absolute;
        right: -6px;
        bottom: -8px;
        font-size: 56px;
        font-weight: 900;
        opacity: 0.12;
        pointer-events: none;
        line-height: 1;
      }
    }
  }

  /* ---- 主内容区 ---- */
  .main-content {
    display: grid;
    grid-template-columns: 1fr 380px;
    gap: 14px;
    align-items: start;
  }

  /* ---- 图表面板 ---- */
  .chart-panel {
    display: flex;
    flex-direction: column;
    gap: 14px;
  }

  .chart-row {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 14px;
  }

  /* ---- 通用卡片 ---- */
  .panel-card {
    background: #fff;
    border-radius: 10px;
    padding: 16px;
    box-shadow: 0 1px 6px rgba(0,0,0,0.07);

    &--half { min-width: 0; }

    &__header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 12px;
      padding-bottom: 10px;
      border-bottom: 2px solid #f0f0f0;
    }

    &__title {
      font-size: 14px;
      font-weight: 600;
      color: #2c3e50;

      i { color: #e74c3c; margin-right: 5px; }
    }
  }

  /* ---- 图表容器 ---- */
  .chart-box {
    height: 260px;
    width: 100%;

    &--sm { height: 200px; }
  }

  /* ---- 预警列表 ---- */
  .alert-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .alert-row {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 9px 12px;
    border-radius: 7px;
    border-left: 3px solid transparent;
    background: #fafafa;
    transition: background 0.2s;

    &:hover { background: #f5f5f5; }

    &--active  { border-left-color: #409eff; }
    &--danger  { border-left-color: #f56c6c; }
    &--warning { border-left-color: #e6a23c; }
    &--done    { border-left-color: #c0c4cc; }

    &__dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: currentColor;
      flex-shrink: 0;
    }

    &--active  .alert-row__dot { color: #409eff; background: #409eff; }
    &--danger  .alert-row__dot { color: #f56c6c; background: #f56c6c; }
    &--warning .alert-row__dot { color: #e6a23c; background: #e6a23c; }
    &--done    .alert-row__dot { color: #c0c4cc; background: #c0c4cc; }

    &__info {
      flex: 1;
      min-width: 0;
      display: flex;
      gap: 8px;
      align-items: center;
    }

    &__type {
      font-size: 13px;
      font-weight: 500;
      color: #333;
      white-space: nowrap;
    }

    &__loc {
      font-size: 12px;
      color: #999;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  /* ---- 方案列表 ---- */
  .scheme-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .scheme-row {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 8px 10px;
    background: #fafafa;
    border-radius: 7px;
    transition: background 0.2s;

    &:hover { background: #f0f0f0; }

    &__index {
      width: 20px;
      height: 20px;
      border-radius: 4px;
      background: #e74c3c;
      color: #fff;
      font-size: 12px;
      font-weight: 700;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;

      .scheme-row:nth-child(2) & { background: #e67e22; }
      .scheme-row:nth-child(3) & { background: #f39c12; }
      .scheme-row:nth-child(n+4) & { background: #bdc3c7; }
    }

    &__info {
      flex: 1;
      min-width: 0;
    }

    &__title {
      font-size: 13px;
      color: #333;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    &__meta {
      font-size: 11px;
      color: #aaa;
      margin-top: 2px;
    }
  }

  /* ---- 用户概览 ---- */
  .user-overview {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
  }

  .user-chip {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 10px;
    background: #fafafa;
    border-radius: 8px;
    transition: background 0.2s;

    &:hover { background: #f0f0f0; }

    &__avatar {
      width: 32px;
      height: 32px;
      border-radius: 8px;
      background: linear-gradient(135deg, #e74c3c, #e67e22);
      color: #fff;
      font-size: 14px;
      font-weight: 700;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }

    &__name {
      font-size: 13px;
      color: #333;
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  /* ---- 右侧信息面板 ---- */
  .info-panel {
    display: flex;
    flex-direction: column;
    gap: 14px;
  }

  /* ---- 响应式 ---- */
  @media (max-width: 1100px) {
    .main-content {
      grid-template-columns: 1fr;
    }
    .stat-bar {
      grid-template-columns: repeat(2, 1fr);
    }
  }

  @media (max-width: 600px) {
    padding: 12px;
    .stat-bar {
      grid-template-columns: 1fr 1fr;
    }
    .chart-row {
      grid-template-columns: 1fr;
    }
    .dashboard-header {
      flex-direction: column;
      gap: 10px;
      text-align: center;
      .header-right { text-align: center; }
    }
  }
}
</style>
