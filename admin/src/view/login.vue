<template>
  <div class="login">
    <a-row>
      <a-col class="main" :span="6" :offset="9">
        <div class="title">
          小语智能语音
        </div>
        <a-form
            :model="loginMember"
            name="basic"
            :wrapper-col="{ span: 24 }"
            @finish="login"
        >
          <a-form-item
              name="loginName"
              class="form-item"
              :rules="[{ required: true, message: '请输入用户名' }]"
          >
            <a-input v-model:value="loginMember.loginName" placeholder="登录用户名" size="large">
              <template #prefix>
                <UserOutlined style="margin-left: 15px" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item
              name="password"
              class="form-item"
              :rules="[{ required: true, message: '请输入密码' }]"
          >
            <a-input-password v-model:value="loginMember.password" placeholder="密码" size="large">
              <template #prefix>
                <LockOutlined style="margin-left: 15px" />
              </template>
            </a-input-password>
          </a-form-item>

          <a-form-item
              name="imageCode"
              class="form-item"
              :rules="[{ required: true, message: '请输入图片验证码', trigger: 'blur' }]"
          >
            <a-input v-model:value="loginMember.imageCode" placeholder="图片验证码">
              <template #prefix>
                <SafetyOutlined style="margin-left: 15px" />
              </template>
              <template #suffix>
                <img v-show="!!imageCodeSrc" :src="imageCodeSrc" alt="验证码" @click="loadImageCode()" />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item class="form-item">
            <a-button type="primary" block html-type="submit" class="login-btn" size="large">
              登 录
            </a-button>
          </a-form-item>
        </a-form>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { message } from "ant-design-vue";
import axios from "axios";
import { useRouter } from "vue-router";
import store from "../store/index.js"
import { LockOutlined, UserOutlined, SafetyOutlined } from "@ant-design/icons-vue";

let router = useRouter();

const loginMember = ref({
  loginName: "",
  password: "",
  imageCode: "",
});

const login = values => {
  console.log("开始登录：", values);
  // 明文密码
  let pwdRaw = loginMember.value.password;
  // 前端MD5加密后密码
  let pwdMd5 = hexMd5Key(pwdRaw);
  // 打印查看
  console.log("密码明文：", pwdRaw);
  console.log("前端MD5加密后：", pwdMd5);

  axios.post("/nls/admin/user/login", {
    loginName: loginMember.value.loginName,
    password: pwdMd5,
    imageCode: loginMember.value.imageCode,
    imageCodeToken: imageCodeToken.value,
  }).then(response => {
    let data = response.data;
    if (data.success) {
      message.success({ content: "登录成功!" });
      store.commit("setMember", data.content);
      router.push("/");
    } else {
      message.error(data.message);
    }
  });
};

const imageCodeToken = ref();
const imageCodeSrc = ref();

const loadImageCode = () => {
  loginMember.value.imageCode = "";
  imageCodeToken.value = Tool.uuid(8);
  imageCodeSrc.value = import.meta.env.VITE_SERVER + "/nls/admin/kaptcha/image-code/" + imageCodeToken.value;
};

loadImageCode();
</script>