<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="120px">
      <el-form-item label="主键ID" prop="recordId">
        <el-input
          v-model="queryParams.recordId"
          placeholder="请输入主键ID"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="记录人" prop="pr">
        <el-input
          v-model="queryParams.pr"
          placeholder="请输入记录人"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="记录时间" prop="createTime">
        <el-date-picker clearable
          v-model="queryParams.createTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择记录时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="食物主键" prop="foodId">
        <el-input
          v-model="queryParams.foodId"
          placeholder="请输入食物主键"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物名称" prop="foodName">
        <el-input
          v-model="queryParams.foodName"
          placeholder="请输入食物名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物能量" prop="foodNl">
        <el-input
          v-model="queryParams.foodNl"
          placeholder="请输入食物能量"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物重量" prop="foodZl">
        <el-input
          v-model="queryParams.foodZl"
          placeholder="请输入食物重量"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物图片" prop="foodPic">
        <el-input
          v-model="queryParams.foodPic"
          placeholder="请输入食物图片"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物名称" prop="foodName">
        <el-input
          v-model="queryParams.foodName"
          placeholder="请输入食物名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物能量" prop="foodNl">
        <el-input
          v-model="queryParams.foodNl"
          placeholder="请输入食物能量"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物重量" prop="foodZl">
        <el-input
          v-model="queryParams.foodZl"
          placeholder="请输入食物重量"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="蛋白质" prop="foodDbz">
        <el-input
          v-model="queryParams.foodDbz"
          placeholder="请输入蛋白质含量"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="脂肪" prop="foodZf">
        <el-input
          v-model="queryParams.foodZf"
          placeholder="请输入脂肪含量"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="碳水化合物" prop="foodTs">
        <el-input
          v-model="queryParams.foodTs"
          placeholder="请输入碳水化合物含量"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="食物分类" prop="foodType">
        <el-select v-model="queryParams.foodType" placeholder="请选择食物分类" clearable>
          <el-option
            v-for="dict in dict.type.food_type"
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
          v-hasPermi="['wxapi:record:add']"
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
          v-hasPermi="['wxapi:record:edit']"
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
          v-hasPermi="['wxapi:record:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['wxapi:record:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="recordList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="主键ID" align="center" prop="recordId" />
      <el-table-column label="记录人" align="center" prop="pr" />
      <el-table-column label="记录时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="食物主键" align="center" prop="foodId" />
      <el-table-column label="食物图片" align="center" prop="foodPic" width="100">
        <template slot-scope="scope">
          <image-preview :src="scope.row.foodPic" :width="50" :height="50"/>
        </template>
      </el-table-column>
      <el-table-column label="食物名称" align="center" prop="foodName" />
      <el-table-column label="食物能量" align="center" prop="foodNl" />
      <el-table-column label="食物重量" align="center" prop="foodZl" />
      <el-table-column label="蛋白质/每100g" align="center" prop="foodDbz" />
      <el-table-column label="脂肪/每100g" align="center" prop="foodZf" />
      <el-table-column label="碳水化合物/每100g" align="center" prop="foodTs" />
      <el-table-column label="膳食纤维/每100g" align="center" prop="foodQw" />
      <el-table-column label="GI/每100g" align="center" prop="foodGi" />
      <el-table-column label="GL/每100g" align="center" prop="foodGl" />
      <el-table-column label="食物分类" align="center" prop="foodType">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.food_type" :value="scope.row.foodType"/>
        </template>
      </el-table-column>
      <el-table-column label="食物分类" align="center" prop="foodSpType">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sp_type" :value="scope.row.foodSpType"/>
        </template>
      </el-table-column>
      <el-table-column label="推荐分类" align="center" prop="foodTjType">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.tj_type" :value="scope.row.foodTjType"/>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['wxapi:record:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['wxapi:record:remove']"
          >删除</el-button>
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

    <!-- 添加或修改饮食记录对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="记录人" prop="pr">
          <el-input v-model="form.pr" placeholder="请输入记录人" />
        </el-form-item>
        <el-form-item label="食物主键" prop="foodId">
          <el-input v-model="form.foodId" placeholder="请输入食物主键" />
        </el-form-item>
        <el-form-item label="食物图片" prop="foodPic">
          <image-upload v-model="form.foodPic"/>
        </el-form-item>
        <el-form-item label="食物名称" prop="foodName">
          <el-input v-model="form.foodName" placeholder="请输入食物名称" />
        </el-form-item>
        <el-form-item label="食物能量" prop="foodNl">
          <el-input v-model="form.foodNl" placeholder="请输入食物能量" />
        </el-form-item>
        <el-form-item label="食物重量" prop="foodZl">
          <el-input v-model="form.foodZl" placeholder="请输入食物重量" />
        </el-form-item>
        <el-form-item label="蛋白质" prop="foodDbz">
          <el-input v-model="form.foodDbz" placeholder="请输入蛋白质含量" />
        </el-form-item>
        <el-form-item label="脂肪" prop="foodZf">
          <el-input v-model="form.foodZf" placeholder="请输入脂肪含量" />
        </el-form-item>
        <el-form-item label="碳水化合物" prop="foodTs">
          <el-input v-model="form.foodTs" placeholder="请输入碳水化合物含量" />
        </el-form-item>
        <el-form-item label="膳食纤维" prop="foodQw">
          <el-input v-model="form.foodQw" placeholder="请输入膳食纤维含量" />
        </el-form-item>
        <el-form-item label="GI值" prop="foodGi">
          <el-input v-model="form.foodGi" placeholder="请输入GI值" />
        </el-form-item>
        <el-form-item label="GL值" prop="foodGl">
          <el-input v-model="form.foodGl" placeholder="请输入GL值" />
        </el-form-item>
        <el-form-item label="食物分类" prop="foodType">
          <el-select v-model="form.foodType" placeholder="请选择食物分类">
            <el-option
              v-for="dict in dict.type.food_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="食物分类" prop="foodSpType">
          <el-select v-model="form.foodSpType" placeholder="请选择食物分类">
            <el-option
              v-for="dict in dict.type.sp_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="推荐分类" prop="foodTjType">
          <el-select v-model="form.foodTjType" placeholder="请选择推荐分类">
            <el-option
              v-for="dict in dict.type.tj_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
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
import { listRecord, getRecord, delRecord, addRecord, updateRecord } from "@/api/wxapi/record";

export default {
  name: "Record",
  dicts: ['food_type', 'sp_type', 'tj_type'],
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
      // 饮食记录表格数据
      recordList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        recordId: null,
        foodId: null,
        foodPic: null,
        foodName: null,
        foodNl: null,
        foodZl: null,
        foodDbz: null,
        foodZf: null,
        foodTs: null,
        foodQw: null,
        foodGi: null,
        foodGl: null,
        foodType: null,
        foodSpType: null,
        foodTjType: null,
        pr: null,
        createTime: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询饮食记录列表 */
    getList() {
      this.loading = true;
      listRecord(this.queryParams).then(response => {
        this.recordList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        recordId: null,
        foodId: null,
        foodPic: null,
        foodName: null,
        foodNl: null,
        foodZl: null,
        foodDbz: null,
        foodZf: null,
        foodTs: null,
        foodQw: null,
        foodGi: null,
        foodGl: null,
        foodType: null,
        foodSpType: null,
        foodTjType: null,
        pr: null,
        createTime: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.recordId)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加饮食记录";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const recordId = row.recordId || this.ids
      getRecord(recordId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改饮食记录";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.recordId != null) {
            updateRecord(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addRecord(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const recordIds = row.recordId || this.ids;
      this.$modal.confirm('是否确认删除饮食记录编号为"' + recordIds + '"的数据项？').then(function() {
        return delRecord(recordIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('wxapi/record/export', {
        ...this.queryParams
      }, `record_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
