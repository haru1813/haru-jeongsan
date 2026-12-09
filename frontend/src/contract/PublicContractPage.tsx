// 문자 링크(/c/토큰)로 들어온 직원이 보는 계약서 — 로그인 없이, 이 계약서 한 장만.
//   서명 전: 내용 + 서명 칸 / 서명 후: 이 화면 자체가 계약서 사본(교부)
import { useParams } from "react-router-dom";
import { dateTime } from "../common/date";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { openContractLink, signContractLink } from "./contractApi";
import { ContractSignForm } from "./ContractSignForm";
import { ContractView } from "./ContractView";

export function PublicContractPage() {
  const toast = useToast();
  const { token = "" } = useParams();
  const { data, error, reload } = useLoad(() => openContractLink(token), [token]);

  if (error) return <p className="screen muted">{error}</p>;
  if (!data) return <p className="screen muted">불러오는 중…</p>;
  if (!data.terms) return <p className="screen muted">내용이 없는 예전 계약서예요. 사장님께 다시 보내달라고 해주세요.</p>;

  const sign = async (signedName: string, agreed: boolean) => {
    try {
      await signContractLink(token, signedName, agreed);
      reload();
      toast("서명했어요. 이 화면이 계약서 사본이에요.");
    } catch (e) {
      toast((e as Error).message);
    }
  };

  return (
    <div className="screen">
      <div>
        <ContractView terms={data.terms} signature={data} />
        {data.status === "SENT"
          ? <ContractSignForm onSign={sign} />
          : <p className="status">✅ {dateTime(data.signedAt!)}에 서명한 계약서예요. 이 링크는 받은 날부터 30일 동안 열리고, 직원 화면(휴대폰 인증)에서는 기간 없이 볼 수 있어요.</p>}
      </div>
    </div>
  );
}
