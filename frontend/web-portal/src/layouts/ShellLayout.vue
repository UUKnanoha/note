<template>
  <main class="app-shell">
    <nav class="nav card">
      <router-link to="/">User</router-link>
      <router-link to="/admin">Admin</router-link>
      <router-link to="/ta">TA</router-link>
    </nav>
    <router-view />
  </main>
</template>
