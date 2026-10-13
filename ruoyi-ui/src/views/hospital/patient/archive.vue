<template>
  <div class="app-container">
    <el-alert
      title="归档管理仅超级管理员可见，用于统一查看归档患者和归档诊疗记录。"
      type="info"
      show-icon
      :closable="false"
      class="mb8"
    />

    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <el-tab-pane label="归档患者" name="patient">
        <el-form :model="patientQueryParams" ref="patientQueryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
          <el-form-item label="患者关键词" prop="patientKeyword">
            <el-input
              v-model="patientQueryParams.patientKeyword"
              placeholder="姓名/编码/手机号/身份证号"
              clearable
              style="width: 260px"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-select v-model="patientQueryParams.gender" placeholder="患者性别" clearable style="width: 120px">
              <el-option label="男" value="0" />
              <el-option label="女" value="1" />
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
              type="success"
              plain
              icon="el-icon-refresh-left"
              size="mini"
              :disabled="multiple"
              @click="handleRestore"
              v-hasRole="['admin']"
            >恢复</el-button>
          </el-col>
          <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="patientList" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="患者ID" align="center" prop="patientId" width="90" />
          <el-table-column label="患者编码" align="center" prop="patientCode" :show-overflow-tooltip="true" />
          <el-table-column label="患者姓名" align="center" prop="patientName" :show-overflow-tooltip="true" />
          <el-table-column label="性别" align="center" prop="gender" width="80">
            <template slot-scope="scope">
              <span v-if="scope.row.gender === '0'">男</span>
              <span v-else-if="scope.row.gender === '1'">女</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="出生日期" align="center" prop="birthDate" width="120">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.birthDate, '{y}-{m}-{d}') }}</span>
            </template>
          </el-table-column>
          <el-table-column label="手机号" align="center" prop="phone" :show-overflow-tooltip="true" />
          <el-table-column label="身份证号" align="center" prop="idCard" :show-overflow-tooltip="true" />
          <el-table-column label="状态" align="center" prop="status" width="90">
            <template slot-scope="scope">
              <dict-tag :options="dict.type.sys_normal_disable" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column label="归档时间" align="center" prop="updateTime" width="180">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.updateTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="120">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-refresh-left"
                @click="handleRestore(scope.row)"
                v-hasRole="['admin']"
              >恢复</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="patientTotal > 0"
          :total="patientTotal"
          :page.sync="patientQueryParams.pageNum"
          :limit.sync="patientQueryParams.pageSize"
          @pagination="getPatientList"
        />
      </el-tab-pane>

      <el-tab-pane label="归档诊疗记录" name="visit">
        <el-form :model="visitQueryParams" ref="visitQueryForm" size="small" :inline="true" v-show="showSearch" label-width="76px">
          <el-form-item label="挂号单号" prop="registrationNo">
            <el-input
              v-model="visitQueryParams.registrationNo"
              placeholder="请输入挂号单号"
              clearable
              style="width: 200px"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="患者关键词" prop="patientKeyword">
            <el-input
              v-model="visitQueryParams.patientKeyword"
              placeholder="姓名/编码/手机号/身份证号"
              clearable
              style="width: 260px"
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="visitList">
          <el-table-column label="就诊ID" align="center" prop="visitId" width="90" />
          <el-table-column label="挂号单号" align="center" prop="registrationNo" width="160" :show-overflow-tooltip="true" />
          <el-table-column label="患者" align="center" prop="patientName" width="100" :show-overflow-tooltip="true" />
          <el-table-column label="科室" align="center" prop="departmentName" width="120" :show-overflow-tooltip="true" />
          <el-table-column label="医生" align="center" prop="doctorName" width="100" :show-overflow-tooltip="true" />
          <el-table-column label="主诉" align="center" prop="chiefComplaint" min-width="160" :show-overflow-tooltip="true" />
          <el-table-column label="初步诊断" align="center" prop="diagnosis" min-width="160" :show-overflow-tooltip="true" />
          <el-table-column label="处理意见" align="center" prop="treatmentAdvice" min-width="180" :show-overflow-tooltip="true" />
          <el-table-column label="就诊时间" align="center" prop="visitTime" width="180">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.visitTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="归档时间" align="center" prop="updateTime" width="180">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.updateTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" align="center" width="90">
            <template>
              <el-tag size="mini" type="info">已归档</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="visitTotal > 0"
          :total="visitTotal"
          :page.sync="visitQueryParams.pageNum"
          :limit.sync="visitQueryParams.pageSize"
          @pagination="getVisitList"
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { listArchivedPatient, restorePatient } from "@/api/hospital/patient"
import { listArchivedVisit } from "@/api/hospital/visit"

export default {
  name: "HospitalPatientArchive",
  dicts: ['sys_normal_disable'],
  data() {
    return {
      loading: true,
      activeTab: "patient",
      ids: [],
      multiple: true,
      showSearch: true,
      patientTotal: 0,
      visitTotal: 0,
      patientList: [],
      visitList: [],
      patientQueryParams: {
        pageNum: 1,
        pageSize: 10,
        patientKeyword: undefined,
        gender: undefined
      },
      visitQueryParams: {
        pageNum: 1,
        pageSize: 10,
        registrationNo: undefined,
        patientKeyword: undefined
      }
    }
  },
  created() {
    this.getPatientList()
  },
  methods: {
    getList() {
      if (this.activeTab === "visit") {
        this.getVisitList()
      } else {
        this.getPatientList()
      }
    },
    getPatientList() {
      this.loading = true
      listArchivedPatient(this.patientQueryParams).then(response => {
        this.patientList = response.rows
        this.patientTotal = response.total
      }).finally(() => {
        this.loading = false
      })
    },
    getVisitList() {
      this.loading = true
      listArchivedVisit(this.visitQueryParams).then(response => {
        this.visitList = response.rows
        this.visitTotal = response.total
      }).finally(() => {
        this.loading = false
      })
    },
    handleTabClick() {
      this.getList()
    },
    handleQuery() {
      if (this.activeTab === "visit") {
        this.visitQueryParams.pageNum = 1
      } else {
        this.patientQueryParams.pageNum = 1
      }
      this.getList()
    },
    resetQuery() {
      if (this.activeTab === "visit") {
        this.resetForm("visitQueryForm")
      } else {
        this.resetForm("patientQueryForm")
      }
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.patientId)
      this.multiple = !selection.length
    },
    handleRestore(row) {
      const patientIds = row.patientId || this.ids
      this.$modal.confirm('是否确认恢复患者编号为"' + patientIds + '"的数据项？恢复后患者会回到停用状态。').then(function() {
        return restorePatient(patientIds)
      }).then(() => {
        this.getPatientList()
        this.$modal.msgSuccess("恢复成功")
      }).catch(() => {})
    }
  }
}
</script>
