import type { ContractStatus } from "./types";

export function ContractPill({ status }: { status: ContractStatus }) {
  if (status === "SIGNED") return <span className="pill ok">서명 완료</span>;
  if (status === "SENT") return <span className="pill info">서명 대기</span>;
  return <span className="pill warn">미작성</span>;
}
