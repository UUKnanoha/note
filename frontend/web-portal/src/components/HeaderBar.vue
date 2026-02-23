<script setup lang="ts">
import { useRouter } from "vue-router";

const router = useRouter();

function logoutToLogin() {
  sessionStorage.removeItem("note_username");
  sessionStorage.removeItem("note_access_token");
  sessionStorage.removeItem("note_refresh_token");
  router.push("/login");
}
</script>

<template>
  <header class="topbar">
    <div class="topbar-left">
      <span class="topbar-icon">⌂</span>
      <span class="topbar-title">在线电子投票系统</span>
    </div>
    <div class="topbar-right">
      <img src="../assets/tou03.jpg" alt="avatar" class="topbar-avatar" />
      <button class="topbar-btn">语言设置</button>
      <button class="topbar-btn" @click="logoutToLogin">退出系统</button>
    </div>
  </header>
</template>
