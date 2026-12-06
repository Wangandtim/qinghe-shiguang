<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="菜品名称" prop="dishName">
        <el-input v-model="queryParams.dishName" placeholder="请输入菜品名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="餐次" prop="mealType">
        <el-select v-model="queryParams.mealType" placeholder="请选择餐次" clearable>
          <el-option v-for="item in mealOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="烹饪方式" prop="cookingMethod">
        <el-select v-model="queryParams.cookingMethod" placeholder="请选择烹饪方式" clearable>
          <el-option v-for="item in cookingOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['wxapi:dish:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['wxapi:dish:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['wxapi:dish:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['wxapi:dish:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="dishList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="菜品ID" align="center" prop="dishId" width="80" />
      <el-table-column label="图片" align="center" prop="dishPic" width="80">
        <template slot-scope="scope">
          <image-preview :src="scope.row.dishPic" :width="40" :height="40" />
        </template>
      </el-table-column>
      <el-table-column label="菜品名称" align="center" prop="dishName" width="130" />
      <el-table-column label="英文名" align="center" prop="dishEn" show-overflow-tooltip />
      <el-table-column label="餐次" align="center" prop="mealType" width="80" />
      <el-table-column label="烹饪" align="center" prop="cookingMethod" width="80" />
      <el-table-column label="热量" align="center" prop="dishNl" width="80" />
      <el-table-column label="蛋白质" align="center" prop="dishDbz" width="80" />
      <el-table-column label="脂肪" align="center" prop="dishZf" width="80" />
      <el-table-column label="碳水" align="center" prop="dishTs" width="80" />
      <el-table-column label="纤维" align="center" prop="dishQw" width="80" />
      <el-table-column label="健康标签" align="center" prop="dishTags" width="140" />
      <el-table-column label="配方" align="center" prop="dishIngredients" show-overflow-tooltip />
      <el-table-column label="整份热量" align="center" prop="dishTotalKcal" width="100" />
      <el-table-column label="成品重量" align="center" prop="dishWeight" width="100" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="140">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['wxapi:dish:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['wxapi:dish:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="760px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="菜品名称" prop="dishName">
              <el-input v-model="form.dishName" placeholder="请输入菜品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="英文名" prop="dishEn">
              <el-input v-model="form.dishEn" placeholder="请输入英文名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="餐次" prop="mealType">
              <el-select v-model="form.mealType" placeholder="请选择餐次" style="width: 100%">
                <el-option v-for="item in mealOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="烹饪方式" prop="cookingMethod">
              <el-select v-model="form.cookingMethod" placeholder="请选择烹饪方式" style="width: 100%">
                <el-option v-for="item in cookingOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="菜品图片" prop="dishPic">
          <image-upload v-model="form.dishPic" :limit="1" />
        </el-form-item>
        <el-row>
          <el-col :span="8">
            <el-form-item label="热量" prop="dishNl">
              <el-input-number v-model="form.dishNl" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="蛋白质" prop="dishDbz">
              <el-input-number v-model="form.dishDbz" :min="0" :precision="1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="脂肪" prop="dishZf">
              <el-input-number v-model="form.dishZf" :min="0" :precision="1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="碳水" prop="dishTs">
              <el-input-number v-model="form.dishTs" :min="0" :precision="1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="纤维" prop="dishQw">
              <el-input-number v-model="form.dishQw" :min="0" :precision="1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="健康标签" prop="dishTags">
              <el-input v-model="form.dishTags" placeholder="低脂,高蛋白" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="示例配方" prop="dishIngredients">
          <el-input v-model="form.dishIngredients" type="textarea" :rows="3" placeholder="如：番茄200g、鸡蛋100g、花生油10g" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="整份热量" prop="dishTotalKcal">
              <el-input-number v-model="form.dishTotalKcal" :min="0" :precision="1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成品重量" prop="dishWeight">
              <el-input-number v-model="form.dishWeight" :min="0" :precision="1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listDish, getDish, addDish, updateDish, delDish } from "@/api/wxapi/dish";

export default {
  name: "Dish",
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      dishList: [],
      title: "",
      open: false,
      mealOptions: [
        { label: "早餐", value: "早餐" },
        { label: "午餐", value: "午餐" },
        { label: "晚餐", value: "晚餐" },
        { label: "加餐", value: "加餐" }
      ],
      cookingOptions: [
        { label: "蒸", value: "蒸" },
        { label: "炒", value: "炒" },
        { label: "炖", value: "炖" },
        { label: "煎", value: "煎" },
        { label: "烤", value: "烤" },
        { label: "凉拌", value: "凉拌" }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        dishName: null,
        mealType: null,
        cookingMethod: null
      },
      form: {},
      rules: {
        dishName: [{ required: true, message: "菜品名称不能为空", trigger: "blur" }],
        mealType: [{ required: true, message: "餐次不能为空", trigger: "change" }]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    getList() {
      this.loading = true;
      listDish(this.queryParams).then(response => {
        this.dishList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    cancel() {
      this.open = false;
      this.reset();
    },
    reset() {
      this.form = {
        dishId: null,
        dishName: null,
        dishEn: null,
        mealType: null,
        cookingMethod: null,
        dishPic: null,
        dishNl: null,
        dishDbz: null,
        dishZf: null,
        dishTs: null,
        dishQw: null,
        dishTags: null,
        dishIngredients: null,
        dishTotalKcal: null,
        dishWeight: null
      };
      this.resetForm("form");
    },
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.dishId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "新增菜品";
    },
    handleUpdate(row) {
      this.reset();
      const dishId = row.dishId || this.ids[0];
      getDish(dishId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改菜品";
      });
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (!valid) {
          return;
        }
        if (this.form.dishId != null) {
          updateDish(this.form).then(() => {
            this.$modal.msgSuccess("修改成功");
            this.open = false;
            this.getList();
          });
        } else {
          addDish(this.form).then(() => {
            this.$modal.msgSuccess("新增成功");
            this.open = false;
            this.getList();
          });
        }
      });
    },
    handleDelete(row) {
      const dishIds = row.dishId ? [row.dishId] : this.ids;
      this.$modal.confirm("是否确认删除选中的菜品？").then(() => {
        return delDish(dishIds.join(","));
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    handleExport() {
      this.download("wxapi/dish/export", {
        ...this.queryParams
      }, `dish_${new Date().getTime()}.xlsx`);
    }
  }
};
</script>
