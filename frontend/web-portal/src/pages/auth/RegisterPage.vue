<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import FooterBar from "../../components/FooterBar.vue";
import OutHeaderBar from "../../components/OutHeaderBar.vue";
import { register } from "../../api/platform";

const router = useRouter();
const busy = ref(false);
const errorText = ref("");

const form = reactive({
  username: "",
  email: "",
  phone: "",
  password: "",
  confirmPassword: ""
});

async function onRegister() {
  errorText.value = "";
  if (form.password !== form.confirmPassword) {
    errorText.value = "两次输入密码不一致";
    return;
  }

  busy.value = true;
  try {
    await register({
      username: form.username,
      email: form.email,
      phone: form.phone || undefined,
      password: form.password
    });
    router.push("/login");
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
      <section class="auth-card auth-card-wide">
        <h2 class="auth-title">用户注册</h2>
        <p class="auth-subtitle">填写账号信息创建新用户</p>
        <input v-model.trim="form.username" class="auth-input" placeholder="用户名" />
        <input v-model.trim="form.email" class="auth-input" placeholder="邮箱" />
        <input v-model.trim="form.phone" class="auth-input" placeholder="手机号（可选）" />
        <input v-model="form.password" class="auth-input" type="password" placeholder="密码（至少8位）" />
        <input v-model="form.confirmPassword" class="auth-input" type="password" placeholder="确认密码" />
        <div class="auth-actions">
          <button class="auth-btn" :disabled="busy" @click="onRegister">
            {{ busy ? "提交中..." : "注册" }}
          </button>
          <router-link class="auth-link" to="/login">返回登录</router-link>
        </div>
        <p v-if="errorText" class="auth-error">{{ errorText }}</p>
      </section>
    </main>
    <FooterBar />
  </div>
</template>
