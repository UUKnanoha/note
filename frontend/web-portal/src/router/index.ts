import { createRouter, createWebHistory, RouteRecordRaw } from "vue-router";
import ShellLayout from "../layouts/ShellLayout.vue";
import UserHome from "../pages/user/UserHome.vue";
import AdminDashboard from "../pages/admin/AdminDashboard.vue";
import TaWorkbench from "../pages/ta/TaWorkbench.vue";
import NotFound from "../pages/shared/NotFound.vue";

const routes: RouteRecordRaw[] = [
  {
    path: "/",
    component: ShellLayout,
    children: [
      { path: "", name: "user-home", component: UserHome },
      { path: "admin", name: "admin-dashboard", component: AdminDashboard },
      { path: "ta", name: "ta-workbench", component: TaWorkbench }
    ]
  },
  { path: "/:pathMatch(.*)*", name: "not-found", component: NotFound }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;
