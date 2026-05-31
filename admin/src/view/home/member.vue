<template>
  <a-row>
    <a-col :span="4">
      <a-input v-model:value="param.mobile" placeholder="手机号" />
    </a-col>
    <a-col :span="4">
      <a-input v-model:value="param.name" placeholder="名称" />
    </a-col>
    <a-col :span="2">
      <a-button type="primary" @click="handleQuery({page: 1})">搜索</a-button>
    </a-col>
    <a-col :span="14"></a-col>
  </a-row>

  <br />

  <a-table
    :columns="columns"
    :data-source="filetranss"
    :pagination="pagination"
    @change="handleTableChange"
    :loading="loading"
  >
    <template #bodyCell="{ column, record }">
      <template v-if="column.key === 'action'">
        <a-button danger size="small" @click="handleDelete(record)">删除</a-button>
      </template>
    </template>
  </a-table>
</template>

<script setup>
import { ref } from 'vue';
import axios from "axios";
import { notification } from "ant-design-vue";

const columns = [
  {
    title: '手机号',
    dataIndex: 'mobile',
    key: 'mobile',
  },
  {
    title: '名称',
    dataIndex: 'name',
    key: 'name',
  },
  {
    title: '注册时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
  },
  {
    title: '操作',
    key: 'action',
  }
];

const loading = ref(false);
const filetranss = ref([]);
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
});

const param = ref({});
param.value = {};

const handleQuery = (params) => {
  if (params === undefined || params.page === undefined) {
    params = { page: 1 };
  }
  if (params.size === undefined) {
    params.size = pagination.value.pageSize;
  }

  loading.value = true;
  param.value.page = params.page;
  param.value.size = params.size;

  const data = Object.assign({}, param.value);

  axios.get('/nls/admin/member/query', { params: data }).then((resp) => {
    const data = resp.data;
    if (data.success) {
      filetranss.value = data.content.list;
      pagination.value.current = params.page;
      pagination.value.pageSize = params.size;
      pagination.value.total = data.content.total;
    } else {
      notification.error({ description: data.message });
    }
  }).finally(() => {
    loading.value = false;
  });
};

const handleTableChange = (pag) => {
  handleQuery({ page: pag.current, size: pag.pageSize });
};

const handleDelete = (record) => {
  axios.delete("/nls/admin/member/delete/" + record.id).then((response) => {
    const data = response.data;
    if (data.success) {
      notification.success({ description: "删除成功！" });
      handleQuery();
    } else {
      notification.error({ description: data.message });
    }
  });
}

handleQuery();
</script>
