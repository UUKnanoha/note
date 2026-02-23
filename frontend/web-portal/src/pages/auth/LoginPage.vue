<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import FooterBar from "../../components/FooterBar.vue";
import OutHeaderBar from "../../components/OutHeaderBar.vue";
import { login, type AuthTokens } from "../../api/platform";

const router = useRouter();
const busy = ref(false);
const errorText = ref("");

const form = reactive({
  username: "",
  password: ""
});

function storeTokens(data: AuthTokens) {
  sessionStorage.setItem("note_username", data.username);
  sessionStorage.setItem("note_access_token", data.accessToken);
  sessionStorage.setItem("note_refresh_token", data.refreshToken);
}

async function onLogin() {
  errorText.value = "";
  busy.value = true;
  try {
    const response = await login({
      username: form.username,
      password: form.password
    });
    storeTokens(response.data);
    router.push("/user/home");
  } catch (error) {
    errorText.value = String(error);
  } finally {
    busy.value = false;
  }
}
</script>

<template>
  <div class="auth-page">
    <OutHeaderBar />
    <main class="auth-main">
      <section class="auth-card">
        <h2 class="auth-title">用户登录</h2>
        <p class="auth-subtitle">请输入账号与密码</p>
        <input v-model.trim="form.username" class="auth-input" placeholder="用户名/邮箱/手机号" />
        <input v-model="form.password" class="auth-input" type="password" placeholder="密码" />
        <button class="auth-btn" :disabled="busy" @click="onLogin">
          {{ busy ? "登录中..." : "登录" }}
        </button>
        <router-link class="auth-link" to="/register">没有账号？去注册</router-link>
        <p v-if="errorText" class="auth-error">{{ errorText }}</p>
      </section>
    </main>
    <FooterBar />
  </div>
</template>
