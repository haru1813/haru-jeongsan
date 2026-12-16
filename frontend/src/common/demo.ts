// 공개 시연 사이트(VITE_DEMO=true 로 빌드)에서만 값이 있다.
//   모두에게 공개하는 계정이라 코드에 그대로 적는다 (backend DemoDataService 와 같은 값)
export const DEMO_ACCOUNT =
  import.meta.env.VITE_DEMO === "true" ? { loginId: "demo_owner", password: "demo1234" } : null;
