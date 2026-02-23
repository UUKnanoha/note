import { createRouter, createWebHistory, RouteRecordRaw } from "vue-router";
import LoginPage from "../pages/auth/LoginPage.vue";
import RegisterPage from "../pages/auth/RegisterPage.vue";
import UserHome from "../pages/user/UserHome.vue";
import AdminDashboard from "../pages/admin/AdminDashboard.vue";
import TaWorkbench from "../pages/ta/TaWorkbench.vue";
import NotFound from "../pages/shared/NotFound.vue";

const routes: RouteRecordRaw[] = [
  { path: "/", redirect: "/login" },
  { path: "/login", name: "login", component: LoginPage },
  { path: "/register", name: "register", component: RegisterPage },
  { path: "/user/home", name: "user-home", component: UserHome },
  { path: "/admin", name: "admin-dashboard", component: AdminDashboard },
  { path: "/ta", name: "ta-workbench", component: TaWorkbench },
  { path: "/:pathMatch(.*)*", name: "not-found", component: NotFound }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, _from, next) => {
  const isAuthPage = to.path === "/login" || to.path === "/register";
  const accessToken = sessionStorage.getItem("note_access_token");
  if (!accessToken && !isAuthPage) {
    next("/login");
    return;
  }
  next();
});

export default router;
