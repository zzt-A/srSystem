<template>
  <a-modal v-model:open="open" title="" @ok="pay" okText="结算" cancelText="取消">
    <a-button type="primary" @click="selectFile" size="large">
      <span><UploadOutlined />选择音频</span>
    </a-button>
    <a-button type="primary" @click="selectDemoFile" :loading="uploadLoading">
      没有音频？使用示例音频
    </a-button>
    <input type="file"
           style="display: none"
           ref="fileUploadCom" accept=".mp3,.wav,.mp4"
           @change="uploadFile"/>
    <p>
      已选择文件: {{filetrans.name}}<span v-show="filetrans.amount!==0">,金额：<b style="color: red">{{filetrans.amount}}</b>元</span>
    </p>
    <p>
      <a-progress :percent="Number(filetrans.percent.toFixed(1))" />
    </p>
    <!-- 音频语言下拉选择框，遍历 FILETRANS_LANG_ARRAY 生成选项 -->
    <p>
      音频语言：
      <a-select v-model:value="filetrans.lang" style="width: 120px">
        <a-select-option v-for="o in FILETRANS_LANG_ARRAY" :key="o.code" :value="o.code">
          {{ o.desc }}
        </a-select-option>
      </a-select>
    </p>

    <p>
      支付方式：
      <a-radio-group name="radioGroup" v-model:value="filetrans.channel">
        <a-radio value="A">
          <img src="/image/alipay.jpg" alt="支付宝" style="height: 58px;"/>
        </a-radio>
        <!-- <a-radio value="W">
          <img src="/image/wechatpay.jpg" alt="微信支付" style="height: 58px;"/>
        </a-radio> -->
      </a-radio-group>
    </p>
  </a-modal>
  <the-alipay ref="theAlipayCom" @after-pay="handleAfterPay"> </the-alipay>
</template>

<script setup>
import { ref } from 'vue';
import { notification } from "ant-design-vue";
import axios from 'axios';
import TheAlipay  from "../../components/the-alipay.vue";
import { UploadOutlined } from '@ant-design/icons-vue';

let emit=defineEmits(["after-pay","afterPay"]);

const FILETRANS_LANG_ARRAY = ref(window.FILETRANS_LANG_ARRAY);
// -------------- 上传文件 ---------------
let uploadAuth;
let uploadAddress;
let videoId;
const uploadLoading = ref(false);
let filetrans = ref();
filetrans.value = {
  name: "",
  percent: 0,
  amount: 0,
  lang: "",
  audio: "",
  fileSign: "",
  vod: "",
  channel: "A"
};

const uploader = new AliyunUpload.Vod({
  userId: "122",
  partSize: 104858,
  parallel: 5,
  retryCount: 3,
  retryDuration: 2,
  enableUploadProgress: true,
  'onUploadstarted': function (uploadInfo) {
    console.log("文件上传开始:" + uploadInfo.file.name);
    uploader.setUploadAuthAndAddress(uploadInfo, uploadAuth, uploadAddress, videoId);
  },
  'onUploadSucceed': function (uploadInfo) {
    // 上传成功后，通过后端接口获取带签名的文件URL
    // 前端拼接的URL不带签名参数，阿里云NLS服务访问私有Bucket会403
    axios.get("/nls/web/vod/get-file-url/" + videoId).then(response => {
      let data = response.data;
      if (data.success) {
        filetrans.value.audio = data.content;
      } else {
        notification['error']({
          message: '系统提示',
          description: "获取文件地址失败",
        });
      }
    });
    calAmount();
  },
  'onUploadFailed': function (uploadInfo, code, message) {
    console.log("文件上传失败:" + message);
  },
  'onUploadProgress': function (uploadInfo, totalSize, loadedPercent) {
    filetrans.value.percent = loadedPercent * 100;
  },
  'onUploadTokenExpired': function (uploadInfo) {
    uploader.resumeUploadWithAuth(uploadAuth);
  },
  'onUploadEnd': function (uploadInfo) {
    fileUploadCom.value.value = "";
  }
});

const open = ref(false);
const fileUploadCom = ref();
const theAlipayCom = ref();
const payInfo = ref({});
const handleAfterPay = () => {
  open.value=false;
  emit("after-pay");
}

const init = () => {
  filetrans.value = {
    name: "",
    percent: 0,
    amount: 0,
    lang: "",
    audio: "",
    fileSign: "",
    vod: "",
    channel: "A"
  };
  fileUploadCom.value.value = "";
};

const showModal = () => {
  open.value = true;
  init();
};

// 结算
const pay = () => {
  console.log("准备结算: ", JSON.stringify(filetrans.value));

  if (!filetrans.value.audio) {
    notification['error']({
      message: '系统提示',
      description: "请先上传音频文件",
    });
    return;
  }

  if (!filetrans.value.lang) {
    notification['error']({
      message: '系统提示',
      description: "请选择【音频语言】",
    });
    return;
  }

  if (filetrans.value.amount === 0) {
    notification['error']({
      message: '系统提示',
      description: "金额为0，不能转换",
    });
    return;
  }

  axios.post('/nls/web/filetrans/pay', filetrans.value).then((response) => {
    let resp = response.data;
    if (resp.success) {
      notification['success']({
        message: '系统提示',
        description: "下单成功，订单号：" + resp.content.orderNo,
      });

      // 旧支付方式已注释
      // let divForm = document.getElementsByTagName('divform');
      // if (divForm.length) {
      //   document.body.removeChild(divForm[0]);
      // }
      // const div = document.createElement('divform');
      // div.innerHTML = resp.content.channelResult;
      // document.body.appendChild(div);
      // document.forms[0].setAttribute('target', '_blank');
      // document.forms[0].submit();

      // 支付宝组件打开
      if (filetrans.value.channel === "A") {
        payInfo.value = {
          amount: filetrans.value.amount,
          desc: "语音识别结算",
          qrcode: resp.content.channelResult,
          orderNo: resp.content.orderNo
        };
        theAlipayCom.value.handleOpen(payInfo.value);
      }

    } else {
      notification['error']({
        message: '系统提示',
        description: "下单失败",
      });
    }
  });
};

const selectFile = () => {
  fileUploadCom.value.value = "";
  fileUploadCom.value.click();
};

// ------------- 选择示例文件 --------------
const selectDemoFile = () => {
  uploadLoading.value = true;
  axios.get('/nls/web/vod/upload-demo').then((response)=>{
    uploadLoading.value = false;
    let resp = response.data;
    if (resp.success) {
      let demo = resp.content;
      filetrans.value = {
        name: demo.name,
        percent: 100,
        amount: demo.amount,
        lang: demo.lang,
        fileSign: demo.key,
        audio: demo.audio,
        vod: demo.vid,
        channel: 'A'
      };
    } else {
      notification['error']({
        message: '系统提示',
        description: "示例文件上传失败",
      });
    }
  })
};

const uploadFile = () => {
  const file = fileUploadCom.value.files[0];
  let max = 500 * 1024 * 1024;
  if (file.size > max) {
    notification['warning']({
      message: '系统提示',
      description: '文件大小超过最大限制，最大500M',
    });
    return;
  }

  let key = b64_md5(file.name + file.type + file.size + file.lastModified);
  filetrans.value.fileSign = key;

  axios.post("/nls/web/vod/get-upload-auth", {
    name: file.name,
    key: key
  }).then(response => {
    let data = response.data;
    if (data.success) {
      let content = data.content;
      if (content.fileUrl) {
        filetrans.value.name = file.name;
        filetrans.value.percent = 100;
        videoId = content.videoId;
        filetrans.value.audio = content.fileUrl;
        calAmount();
      } else {
        filetrans.value.name = file.name;
        uploadAuth = content.uploadAuth;
        uploadAddress = content.uploadAddress;
        videoId = content.videoId;
        uploader.addFile(file, null, null, null, null);
        uploader.startUpload();
      }
      filetrans.value.vod = videoId;
      calAmount();
    } else {
      notification['error']({
        message: '系统提示',
        description: "上传文件失败",
      });
    }
  });
};

// 计算收费金额
const calAmount = () => {
  axios.get("/nls/web/vod/cal-amount/" + videoId).then(response => {
    let data = response.data;
    if (data.success) {
      filetrans.value.amount = data.content;
    } else {
      notification['error']({
        message: '系统提示',
        description: "计算收费金额异常",
      });
    }
  });
};

defineExpose({
  showModal,
});
</script>