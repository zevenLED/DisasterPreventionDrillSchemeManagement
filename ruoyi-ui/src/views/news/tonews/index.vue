<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="方案名称" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入方案名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <!-- 搜索表单中的分类搜索 -->
      <el-form-item label="所属分类" prop="categoryId">
        <el-select v-model="queryParams.categoryId" placeholder="请选择分类" clearable>
          <el-option
              v-for="item in categoryOptions"
              :key="item.categoryId"
              :label="item.name"
              :value="item.categoryId" />
        </el-select>
      </el-form-item>
      <!-- 隐藏负责人字段，不需要用户填写 -->
      <el-form-item label="负责人" prop="userName">
        <el-input
          v-model="queryParams.userName"
          placeholder="请输入负责人"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="发布时间" prop="publishTime">
        <el-date-picker clearable
          v-model="queryParams.publishTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择发布时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option
            v-for="dict in dict.type.sys_yes_no"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['system:news:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:news:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:news:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['system:news:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="newsList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
<!--      <el-table-column label="新闻ID" align="center" prop="id" />-->
<!--      <el-table-column label="所属分类ID" align="center" prop="categoryId" />-->
      <!-- 原分类ID列修改为分类名称 -->
      <el-table-column label="所属分类" align="center" prop="catId">
        <template slot-scope="scope">
          <!-- 通过find找到对应的分类名称 -->
          <span v-if="scope.row.categoryId">
          {{ getCategoryName(scope.row.categoryId) }}
         </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
<!--      <el-table-column label="方案名称" align="center" prop="title" />-->
      <el-table-column label="方案名称" align="center" width="200">
        <template slot-scope="scope">
          <div class="text-container" @click="toggleExpand(scope.row, 'title')">
            <div class="text-content" :class="{ expanded: isExpand(scope.row, 'title') }">
              {{ isExpand(scope.row, 'title') ? scope.row.title : truncateText(scope.row.title, 15) }}
            </div>
            <span class="toggle-indicator" v-if="scope.row.title && scope.row.title.length > 15">
        {{ isExpand(scope.row, 'title') ? '↑ 收起' : '↓ 展开' }}
      </span>
          </div>
        </template>
      </el-table-column>
<!--      <el-table-column label="使用物资" align="center" prop="summary" />-->
      <el-table-column label="使用物资" align="center" width="200">
        <template slot-scope="scope">
          <div class="text-container" @click="toggleExpand(scope.row, 'summary')">
            <div class="text-content" :class="{ expanded: isExpand(scope.row, 'summary') }">
              {{ isExpand(scope.row, 'summary') ? scope.row.summary : truncateText(scope.row.summary, 15) }}
            </div>
            <span class="toggle-indicator" v-if="scope.row.summary && scope.row.summary.length > 15">
        {{ isExpand(scope.row, 'summary') ? '↑ 收起' : '↓ 展开' }}
      </span>
          </div>
        </template>
      </el-table-column>
<!--      <el-table-column label="方案描述" align="center" prop="content" />-->
      <el-table-column label="方案描述" align="center" width="200">
        <template slot-scope="scope">
          <div class="text-container" @click="toggleExpand(scope.row, 'content')">
            <div class="text-content" :class="{ expanded: isExpand(scope.row, 'content') }">
              {{ isExpand(scope.row, 'content') ? scope.row.content : truncateText(scope.row.content, 15) }}
            </div>
            <span class="toggle-indicator" v-if="scope.row.content && scope.row.content.length > 15">
        {{ isExpand(scope.row, 'content') ? '↑ 收起' : '↓ 展开' }}
      </span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="方案图" align="center" prop="coverImageUrl" width="100">
        <template slot-scope="scope">
          <image-preview :src="scope.row.coverImageUrl" :width="50" :height="50"/>
        </template>
      </el-table-column>
      <el-table-column label="负责人" align="center" prop="userName" />
      <el-table-column label="发布时间" align="center" prop="publishTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.publishTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="修改时间" align="center" prop="updateTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="浏览次数" align="center" prop="viewCount" />
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sys_yes_no" :value="scope.row.status"/>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:news:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:news:remove']"
          >删除</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-s-promotion"
            @click="handleSubmitAudit(scope.row)"
            v-hasPermi="['system:news:submitAudit']"
            v-if="scope.row.status === 'N'"
          >提交审核</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改新闻文章对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="方案名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入方案名称" />
        </el-form-item>
        <!-- 添加/修改对话框中的分类选择 -->
        <el-form-item label="所属分类" prop="categoryId">
          <el-select
              v-model="form.categoryId"
              placeholder="请选择药品分类"
          >
            <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="使用物资" prop="summary">
          <el-input v-model="form.summary" placeholder="请输入使用物资" />
        </el-form-item>
        <el-form-item label="方案描述">
          <editor v-model="form.content" :min-height="192"/>
        </el-form-item>
        <el-form-item label="方案图" prop="coverImageUrl">
          <image-upload v-model="form.coverImageUrl"/>
        </el-form-item>
        <!-- 负责人字段显示但不可编辑 -->
        <el-form-item label="负责人" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入负责人" :disabled="true" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <!-- 新增时不允许选择状态，显示默认值 -->
          <span v-if="!form.id">否（默认值）</span>
          <!-- 编辑时可以选择状态 -->
          <el-select v-else v-model="form.status" placeholder="请选择状态">
            <el-option
              v-for="dict in dict.type.sys_yes_no"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listNews, getNews, delNews, addNews, updateNews } from "@/api/system/news"
import { listCategories } from '@/api/system/categories'
import { addEnroll } from '@/api/enroll/enroll'
export default {
  name: "News",
  dicts: ['sys_yes_no'],
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 新闻文章表格数据
      newsList: [],
      expandMap: {},
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      categoryOptions: [],
      categories: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        categoryId: null,   // ← 只存 ID
        title: null,
        userName: null, // 前端显示用
        user_name: null, // 后端查询用
        publishTime: null,
        status: null,
        name: null
      },
      // 表单参数（只存 id）
      form: {
        id: null,
        categoryId: null,   // ← 只存 ID
        title: null,
        summary: null,
        content: null,
        coverImageUrl: null,
        userName: null,
        publishTime: null,
        updateTime: null,
        viewCount: null,
        isTop: null,
        status: null,
        name: null
      },
      // 表单校验
      rules: {
        categoryId: [
          { required: true, message: "所属分类ID不能为空", trigger: "change" }
        ],
        title: [
          { required: true, message: "方案名称不能为空", trigger: "blur" }
        ],
        summary: [
          { required: true, message: "使用物资不能为空", trigger: "blur" }
        ],
        content: [
          { required: true, message: "方案描述不能为空", trigger: "blur" }
        ],
        userName: [
          { required: true, message: "负责人不能为空", trigger: "blur" }
        ],
      }
    }
  },
  created() {
    this.getList()
    this.getCategories()
    this.getCategoryName(categoryId)
  },
  methods: {
    /** 查询新闻文章列表 */
    getList() {
      this.loading = true
      // 将前端字段映射到后端字段
      const queryParams = {
        ...this.queryParams,
        user_name: this.queryParams.userName // 将前端的userName映射到后端的user_name
      }
      delete queryParams.userName // 删除前端字段，避免混淆
      
      listNews(queryParams).then(response => {
        // 处理数据，确保userName字段有值
        this.newsList = response.rows.map(item => {
          // 确保userName字段有值，优先使用user_name，其次使用userName，最后使用author
          if (!item.userName && item.user_name) {
            item.userName = item.user_name
          } else if (!item.userName && item.author) {
            item.userName = item.author
          }
          return item
        })
        this.total = response.total
        this.loading = false
      })
    },
    getCategories() {
      // 设置足够大的pageSize获取所有分类
      listCategories({ pageNum: 1, pageSize: 9999 }).then(response => {
        this.categories = response.rows || []
        // 同步更新搜索表单的分类选项
        this.categoryOptions = this.categories.map(item => ({
          categoryId: item.id,
          name: item.name
        }))
      })
    },
    getCategoryName(categoryId) {
      const category = this.categories.find(item => item.id === categoryId)
      return category ? category.name : '未分类'
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        categoryId: null,
        title: null,
        summary: null,
        content: null,
        coverImageUrl: null,
        userName: null,
        publishTime: null,
        updateTime: null,
        viewCount: null,
        isTop: null,
        status: null
      }
      this.resetForm("form")
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      // 确保搜索参数映射正确
      if (this.queryParams.userName) {
        this.queryParams.user_name = this.queryParams.userName
      }
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm")
      // 重置时同时清空userName和user_name
      this.queryParams.userName = null
      this.queryParams.user_name = null
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      // 新增时设置默认状态为"否"（N）
      this.form.status = 'N'
      this.open = true
      this.title = "添加新闻文章"
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getNews(id).then(response => {
        // 处理数据，确保userName字段有值
        const data = response.data
        if (!data.userName && data.user_name) {
          data.userName = data.user_name
        } else if (!data.userName && data.author) {
          data.userName = data.author
        }
        this.form = data
        this.open = true
        this.title = "修改新闻文章"
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          // 确保后端需要的author字段有值
          const formData = {...this.form}
          if (!formData.author && formData.userName) {
            formData.author = formData.userName
          }
          
          if (this.form.id != null) {
            updateNews(formData).then(response => {
              this.$modal.msgSuccess("修改成功")
              this.open = false
              this.getList()
            })
          } else {
            addNews(formData).then(response => {
              this.$modal.msgSuccess("新增成功")
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('是否确认删除新闻文章编号为"' + ids + '"的数据项？').then(function() {
        return delNews(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/news/export', {
        ...this.queryParams
      }, `news_${new Date().getTime()}.xlsx`)
    },
    /** 提交审核按钮操作 */
    handleSubmitAudit(row) {
      // 使用确认框让用户确认提交
      this.$modal.confirm('是否确认提交该方案进行审核？').then(() => {
        // 显示加载提示
        this.loading = true
        
        // 直接更新新闻状态为已提交审核，避免调用有问题的报名接口
        return updateNews({
          id: row.id,
          status: 'P' // P表示提交中状态
        })
      }).then(() => {
        this.$modal.msgSuccess("方案提交审核成功")
        // 刷新列表
        this.getList()
      }).catch(error => {
        console.error('提交审核失败:', error)
        this.$modal.msgError("提交审核失败，请稍后重试")
      }).finally(() => {
        // 无论成功失败都关闭加载状态
        this.loading = false
      })
    },
    /* ===== 展开/收起功能 ===== */
// 文本截断
    truncateText(text, len) {
      if (!text) return ''
      return text.length > len ? text.substring(0, len) + '...' : text
    },
// 切换展开状态
    toggleExpand(row, field) {
      const id = row.id
      if (!this.expandMap[id]) this.$set(this.expandMap, id, {})
      const expandField = `expand${field.charAt(0).toUpperCase() + field.slice(1)}`
      this.$set(this.expandMap[id], expandField, !this.expandMap[id][expandField])
    },
// 获取展开状态
    isExpand(row, field) {
      const id = row.id
      const expandField = `expand${field.charAt(0).toUpperCase() + field.slice(1)}`
      return this.expandMap[id] && this.expandMap[id][expandField]
    }
  }
}
</script>

<style scoped>
/* 文本容器样式 */
.text-container {
  cursor: pointer;
  position: relative;
  padding: 4px 0;
  transition: all 0.2s ease;
}

/* 文本内容样式 */
.text-content {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2; /* 默认显示2行 */
  -webkit-box-orient: vertical;
  line-height: 1.5;
  transition: all 0.3s ease;
}

/* 展开状态样式 */
.text-content.expanded {
  -webkit-line-clamp: unset; /* 展开时显示所有行 */
  white-space: normal;
}

/* 展开/收起指示器样式 */
.toggle-indicator {
  display: inline-block;
  color: #409eff;
  font-size: 12px;
  margin-top: 4px;
  transition: all 0.2s ease;
}

/* 鼠标悬停效果 */
.text-container:hover {
  background-color: #f5f7fa;
}
</style>
