// 문자 링크(/p/토큰)로 들어온 직원이 보는 명세서 — 로그인 없이, 이 명세서 한 장만.
//   열람 시각은 서버가 남긴다 (사장님 화면에 "열람" 으로 보임 = 교부 증빙)
import { useParams } from "react-router-dom";
import { useLoad } from "../common/useLoad";
import { openPayslipLink } from "./payrollApi";
import { PayslipView } from "./PayslipView";

export function PublicPayslipPage() {
  const { token = "" } = useParams();
  const { data, error } = useLoad(() => openPayslipLink(token), [token]);

  if (error) return <p className="screen muted">{error}</p>;
  if (!data) return <p className="screen muted">불러오는 중…</p>;

  return (
    <div className="screen">
      <div>
        <p className="muted">{data.businessName}</p>
        <PayslipView row={data.row} month={data.month} payday={data.payday} size={data.size} />
      </div>
    </div>
  );
}
