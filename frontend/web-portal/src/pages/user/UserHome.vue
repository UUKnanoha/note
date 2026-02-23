<script setup lang="ts">
import { reactive, ref } from "vue";
import HeaderBar from "../../components/HeaderBar.vue";
import FooterBar from "../../components/FooterBar.vue";
import { send2fa, submitTrace, verify2fa } from "../../api/platform";

const accessToken = ref(sessionStorage.getItem("note_access_token") || "");
const activeMenu = ref("home");
const otpCode = ref("");
const logText = ref("欢迎进入用户主页。");

const summaryCards = reactive([
  { title: "我创建的投票", value: 1 },
  { title: "进行中的投票", value: 3 },
  { title: "已结束的投票", value: 5 },
  { title: "大厅投票", value: 13 }
]);

const tableRows = reactive([
  { voteId: "VOTE-2026-001", theme: "系统满意度投票", author: "demo_user", status: "进行中", endTime: "2026-03-20 23:59" },
  { voteId: "VOTE-2026-002", theme: "课程改进建议", author: "demo_user", status: "进行中", endTime: "2026-03-18 20:00" },
  { voteId: "VOTE-2026-003", theme: "活动评优", author: "demo_user", status: "已结束", endTime: "2026-02-10 20:00" }
]);

function appendLog(title: string, payload: unknown) {
  const line = `[${new Date().toLocaleTimeString()}] ${title}\n${JSON.stringify(payload, null, 2)}`;
  logText.value = `${line}\n\n${logText.value}`;
}

async function onSend2fa() {
  if (!accessToken.value) {
    appendLog("send2fa", "accessToken 缺失，请重新登录");
    return;
  }
  try {
    const response = await send2fa(accessToken.value);
    if (response.data.devCode) {
      otpCode.value = response.data.devCode;
    }
    appendLog("send2fa success", response);
  } catch (error) {
    appendLog("send2fa failed", String(error));
  }
}

async function onVerify2fa() {
  if (!accessToken.value) {
    appendLog("verify2fa", "accessToken 缺失，请重新登录");
    return;
  }
  try {
    const response = await verify2fa(accessToken.value, { code: otpCode.value });
    accessToken.value = response.data.accessToken;
    sessionStorage.setItem("note_access_token", response.data.accessToken);
    sessionStorage.setItem("note_refresh_token", response.data.refreshToken);
    appendLog("verify2fa success", response);
  } catch (error) {
    appendLog("verify2fa failed", String(error));
  }
}

async function onSensitiveTest() {
  if (!accessToken.value) {
    appendLog("sensitive", "accessToken 缺失，请重新登录");
    return;
  }
  try {
    const response = await submitTrace({ reason: "ui-test" }, accessToken.value);
    appendLog("sensitive success", response);
  } catch (error) {
    appendLog("sensitive failed", String(error));
  }
}
</script>

<template>
  <div class="user-home-page">
    <HeaderBar />
    <div class="dashboard-shell">
      <aside class="left-nav">
        <button class="left-nav-item" :class="{ active: activeMenu === 'home' }" @click="activeMenu = 'home'">我的主页</button>
        <button class="left-nav-item" :class="{ active: activeMenu === 'vote' }" @click="activeMenu = 'vote'">投票信息</button>
        <button class="left-nav-item" :class="{ active: activeMenu === 'create' }" @click="activeMenu = 'create'">创建投票</button>
        <button class="left-nav-item" :class="{ active: activeMenu === 'setting' }" @click="activeMenu = 'setting'">用户设置</button>
      </aside>

      <main class="dashboard-main">
        <section class="summary-grid">
          <article v-for="card in summaryCards" :key="card.title" class="summary-card">
            <h3 class="summary-title">{{ card.title }}</h3>
            <p class="summary-value">{{ card.value }}</p>
          </article>
        </section>

        <section class="table-card">
          <h2 class="table-title">投票列表</h2>
          <table class="vote-table">
            <thead>
              <tr>
                <th>编号</th>
                <th>主题</th>
                <th>创建者</th>
                <th>状态</th>
                <th>截止日期</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in tableRows" :key="row.voteId">
                <td>{{ row.voteId }}</td>
                <td>{{ row.theme }}</td>
                <td>{{ row.author }}</td>
                <td>{{ row.status }}</td>
                <td>{{ row.endTime }}</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section class="table-card">
          <h2 class="table-title">M1 联调区</h2>
          <div class="m1-actions">
            <button class="auth-btn" @click="onSend2fa">发送 OTP 邮件</button>
            <input v-model.trim="otpCode" class="auth-input" placeholder="输入 OTP 验证码" />
            <button class="auth-btn" @click="onVerify2fa">验证 OTP</button>
            <button class="auth-btn auth-btn-dark" @click="onSensitiveTest">测试敏感接口</button>
          </div>
          <pre class="output">{{ logText }}</pre>
        </section>
      </main>
    </div>
    <FooterBar />
  </div>
</template>
