// 날짜는 전부 "YYYY-MM-DD" 문자열로 다룬다.
//   ★toISOString() 을 쓰지 않는 이유★ — UTC 로 바뀌어서 한국 시간 오전 9시 전에는 "어제" 가 나온다.
//   그래서 Date 의 지역 시간 값(getFullYear · getMonth · getDate)으로 직접 만든다.

const pad = (n: number) => String(n).padStart(2, "0");

export const toDateStr = (d: Date) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;

export const parseDate = (s: string) => {
  const [y, m, d] = s.split("-").map(Number);
  return new Date(y, m - 1, d);
};

export const today = () => toDateStr(new Date());
export const thisMonth = () => today().slice(0, 7);

export const nowTime = () => {
  const d = new Date();
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`;
};

export const addDays = (s: string, days: number) => {
  const d = parseDate(s);
  d.setDate(d.getDate() + days);
  return toDateStr(d);
};

/** 그 주의 월요일 (주휴수당 · 주간 근무시간을 주 단위로 묶을 때 쓴다) */
export const mondayOf = (s: string) => addDays(s, -((parseDate(s).getDay() + 6) % 7));

export const DOW = ["월", "화", "수", "목", "금", "토", "일"] as const;
export const dowOf = (s: string) => DOW[(parseDate(s).getDay() + 6) % 7];

/** "11/04" 처럼 짧게 */
export const shortDate = (s: string) => `${s.slice(5, 7)}/${s.slice(8, 10)}`;

/** 서버 시각 "2026-12-09T14:15:30" → "2026-12-09 14:15" */
export const dateTime = (iso: string) => `${iso.slice(0, 10)} ${iso.slice(11, 16)}`;
