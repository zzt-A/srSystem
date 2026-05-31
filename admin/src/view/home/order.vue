<template>
  <a-row>
    <a-col :span="4">
      <a-select v-model:value="param.status" placeholder="订单状态" allowClear style="width:100%">
        <a-select-option value="">全部</a-select-option>
        <a-select-option value="I">未支付</a-select-option>
        <a-select-option value="S">已支付</a-select-option>
      </a-select>
    </a-col>
    <a-col :span="2">
      <a-button type="primary" @click="handleQuery({page: 1})">搜索</a-button>
    </a-col>
    <a-col :span="18"></a-col>
  </a-row>

  <br />

  <a-table
    :columns="columns"
    :data-source="orders"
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
    title: '订单号',
    dataIndex: 'orderNo',
    key: 'orderNo',
  },
  {
    title: '会员ID',
    dataIndex: 'memberId',
    key: 'memberId',
  },
  {
    title: '金额',
    dataIndex: 'amount',
    key: 'amount',
  },
  {
    title: '状态',
    dataIndex: 'status',
    key: 'status',
  },
  {
    title: '下单时间',
    dataIndex: 'orderAt',
    key: 'orderAt',
  },
  {
    title: '操作',
    key: 'action',
  }
];

const loading = ref(false);
const orders = ref([]);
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

  axios.get('/nls/admin/order/query', { params: data }).then((resp) => {
    const data = resp.data;
    if (data.success) {
      orders.value = data.content.list;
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
  axios.delete("/nls/admin/order/delete/" + record.id).then((response) => {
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
