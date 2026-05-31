<template>
  <div>
    <filetrans-upload ref="filetransUploadCom"></filetrans-upload>
    <filetrans-subtitle ref="filetransSubtitleCom"></filetrans-subtitle>
    <p>
      <a-space>
        <a-select v-model:value="param.status" placeholder="选择状态" allowClear style="width:150px">
          <a-select-option value="">全部</a-select-option>
          <a-select-option v-for="item in FILETRANS_STATUS" :key="item.code" :value="item.code">
            {{ item.desc }}
          </a-select-option>
        </a-select>
        <a-button type="primary" @click="handleQuery({page: 1})">搜索</a-button>
        <a-button type="primary" @click="handleQuery()">刷新列表</a-button>
      </a-space>
    </p>

    <a-table
        :columns="columns"
        :dataSource="filetranss"
        :pagination="pagination"
        @change="handleTableChange"
        :loading="loading"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'status'">
          <span v-for="item in FILETRANS_STATUS" :key="item.code">
            <span v-if="item.code === record.status">
              {{ item.desc }}
            </span>
          </span>
        </template>
        <template v-else-if="column.dataIndex === 'payStatus'">
          <span v-for="item in FILETRANS_PAY_STATUS" :key="item.code">
            <span v-if="item.code === record.payStatus">
              {{ item.desc }}
            </span>
          </span>
        </template>
        <template v-else-if="column.dataIndex === 'lang'">
          <span v-for="item in FILETRANS_LANG" :key="item.code">
            <span v-if="item.code === record.lang">
              {{ item.desc }}
            </span>
          </span>
        </template>
        <template v-else-if="column.dataIndex === 'second'">
          {{ formatSecond(record.second) }}
        </template>
        <template v-else-if="column.dataIndex === 'operation'">
          <a-space>
            <a-button v-if="record.status === FILETRANS_STATUS.SUBTITLE_SUCCESS.code"
                      type="primary" @click="showSubtitleModal(record)"
                      size="small">
              查看字幕
            </a-button>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup>
import FiletransUpload from "./filetrans-upload.vue";
import { ref } from "vue";
import axios from "axios";
import { notification } from "ant-design-vue";
import FiletransSubtitle from "./filetrans-subtitle.vue";

const filetransUploadCom = ref();
const filetransSubtitleCom = ref();
const showModal = () => {
  filetransUploadCom.value.showModal();
};
const showSubtitleModal = (filetrans) => {
  filetransSubtitleCom.value.showModal(filetrans);
};
// 列表查询
// 分页的三个属性名是固定的
const pagination = ref({
  current: 1,
  pageSize: 10,
  total: 0,
});
const loading = ref(false);
const filetranss = ref([]);

const param = ref({});
param.value = {};

const FILETRANS_STATUS = ref(window.FILETRANS_STATUS);
const FILETRANS_PAY_STATUS = ref(window.FILETRANS_PAY_STATUS);
const FILETRANS_LANG = ref(window.FILETRANS_LANG);

const columns = [
  {
    title: "名称",
    dataIndex: "name"
  },
  {
    title: "支付状态",
    dataIndex: "payStatus"
  },
  {
    title: "状态",
    dataIndex: "status"
  },
  {
    title: "语言",
    dataIndex: "lang"
  },
  {
    title: "时长",
    dataIndex: "second"
  },
  {
    title: "操作",
    dataIndex: "operation",
  }
];

/**
 * 时间格式化，将"秒"格式化成"时:分:秒"
 * @param second
 * @returns {string}
 */
const formatSecond = (second) => {
  return Tool.formatSecond(second);
};

const handleQuery = (params) => {
  if (!params) {
    params = {
      page: 1,
      size: pagination.value.pageSize
    };
  }
  if (params.size === undefined) {
    params.size = pagination.value.pageSize;
  }
  loading.value = true;
  filetranss.value = [];
  param.value.page = params.page;
  param.value.size = params.size;

  const data = Object.assign({}, param.value);

  axios.get("/nls/admin/filetrans/query", {
    params: data
  }).then((response) => {
    loading.value = false;
    let data = response.data;
    if (data.success) {
      filetranss.value = data.content.list;
      // 设置分页控件的值
      pagination.value.current = param.page;
      pagination.value.total = data.content.total;
    } else {
      notification.error({ description: data.message });
    }
  });
};

const handleTableChange = (pag) => {
  console.log("看看自带的分页参数都有啥：", pag);
  handleQuery({
    page: pag.current,
    size: pag.pageSize
  });
};

handleQuery();
</script>
