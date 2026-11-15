// 대시보드. ★할 일 판단(법 위반 · 의무)은 서버 쪽 규칙이다★ — 화면은 받은 목록을 그리기만 한다.
//   규칙이 화면에 있으면 앱 · 웹 · 알림톡이 각자 다르게 판단하게 된다. (스프링 DashboardService)
import { http } from "../api/http";
import type { Dashboard } from "./types";

export function getDashboard(): Promise<Dashboard> {
  return http<Dashboard>("/api/owner/dashboard");
}
